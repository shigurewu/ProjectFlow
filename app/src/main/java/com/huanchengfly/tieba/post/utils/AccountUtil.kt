package com.huanchengfly.tieba.post.utils

import android.content.Context
import android.content.Intent
import android.webkit.CookieManager
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.models.LoginBean
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.models.database.Account
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.zip
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.UUID

@Stable
object AccountUtil {
    const val TAG = "AccountUtil"
    const val ACTION_SWITCH_ACCOUNT = "com.huanchengfly.tieba.post.action.SWITCH_ACCOUNT"

    val LocalAccount = staticCompositionLocalOf<Account?> { null }
    val AllAccounts = staticCompositionLocalOf<List<Account>> { emptyList() }

    @Composable
    fun LocalAccountProvider(content: @Composable () -> Unit) {
        val account by mutableCurrentAccountState
        val allAccounts by mutableAllAccountsState
        CompositionLocalProvider(
            LocalAccount provides account,
            AllAccounts provides allAccounts
        ) {
            content()
        }
    }

    @set:Synchronized
    private var mutableCurrentAccountState: MutableState<Account?> = mutableStateOf(null)

    private var mutableAllAccountsState: MutableState<List<Account>> = mutableStateOf(emptyList())

    /**
     * 账号数据是否已完成首轮加载。
     *
     * 登录态冷启动改为后台读 Room（消除主线程 runBlocking 阻塞），
     * 依赖账号的启动就绪信号（启动屏退场）必须等此值为 true，避免闪现「未登录」。
     */
    val accountsLoaded = MutableStateFlow(false)

    /** 供非 Compose 场景挂起等待账号首轮加载完成 */
    suspend fun awaitAccountsLoaded() {
        accountsLoaded.first { it }
    }

    val currentAccount
        get() = mutableCurrentAccountState.value

    val allAccounts: List<Account>
        get() = mutableAllAccountsState.value

    fun init(context: Context) {
        val loginUser = runCatching {
            context.getSharedPreferences("accountData", Context.MODE_PRIVATE).getInt("now", -1)
        }.getOrDefault(-1)
        sessionScope.launch {
            try {
                val all = DatabaseUtil.getAllAccounts()
                mutableCurrentAccountState.value = all.firstOrNull { it.id == loginUser }
                mutableAllAccountsState.value = all
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                android.util.Log.e(TAG, "Account initialization failed", error)
            } finally {
                accountsLoaded.value = true
            }
        }
    }

    @JvmStatic
    fun getLoginInfo(): Account? {
        return currentAccount
    }

    @JvmStatic
    fun <T> getAccountInfo(getter: Account.() -> T): T? {
        return currentAccount?.getter()
    }

    // Menu disposal must not interrupt a session change.
    private val sessionScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sessionLock = Mutex()

    private fun changeSession(
        context: Context,
        onFailure: (() -> Unit)? = null,
        action: suspend (Context) -> Unit
    ) {
        val app = context.applicationContext
        sessionScope.launch {
            try {
                awaitAccountsLoaded()
                sessionLock.withLock { action(app) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                android.util.Log.e(TAG, "Account operation failed", error)
                if (onFailure != null) onFailure()
                else Toast.makeText(app, R.string.text_database_failed_default, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun login(context: Context, account: Account, callback: (Boolean) -> Unit) {
        changeSession(context, { callback(false) }) { app ->
            val id = DatabaseUtil.upsertAccountByUid(account)
            activate(app, id.toInt())
            callback(true)
        }
    }

    @JvmStatic
    fun getAccountInfoByUid(uid: String): Account? {
        return runBlocking(Dispatchers.IO) { DatabaseUtil.getAccountByUid(uid) }
    }

    @JvmStatic
    fun getAccountInfoByBduss(bduss: String): Account {
        return runBlocking(Dispatchers.IO) { DatabaseUtil.getAccountByBduss(bduss) } ?: Account()
    }

    @JvmStatic
    fun isLoggedIn(): Boolean {
        return getLoginInfo() != null
    }

    @JvmStatic
    fun switchAccount(context: Context, id: Int) {
        changeSession(context) { app -> activate(app, id) }
    }

    private suspend fun activate(app: Context, id: Int) {
        val accounts = DatabaseUtil.getAllAccounts()
        val selected = checkNotNull(accounts.firstOrNull { it.id == id })
        publishSession(app, accounts, selected)
    }

    private fun publishSession(app: Context, accounts: List<Account>, selected: Account?) {
        val editor = app.getSharedPreferences("accountData", Context.MODE_PRIVATE).edit()
        if (selected == null) editor.remove("now") else editor.putInt("now", selected.id)
        editor.apply()
        mutableAllAccountsState.value = accounts
        mutableCurrentAccountState.value = selected
        if (selected != null) app.sendBroadcast(Intent().setAction(ACTION_SWITCH_ACCOUNT))
        sessionScope.emitGlobalEvent(GlobalEvent.AccountSwitched)
    }

    private fun updateAccount(
        account: Account,
        loginBean: LoginBean,
    ) {
        account.apply {
            uid = loginBean.user.id
            name = loginBean.user.name
            portrait = loginBean.user.portrait
            tbs = loginBean.anti.tbs
            if (uuid.isNullOrBlank()) uuid = UUID.randomUUID().toString()
        }
    }

    fun fetchAccountFlow(account: Account = getLoginInfo()!!): Flow<Account> {
        return fetchAccountFlow(account.bduss, account.sToken, account.cookie)
            .onEach { refreshed ->
                sessionLock.withLock {
                    // A late refresh must never insert a signed-out account.
                    if (refreshed.uid == account.uid && refreshed.id == account.id) {
                        DatabaseUtil.updateAccount(refreshed)
                        mutableAllAccountsState.value = DatabaseUtil.getAllAccounts()
                    }
                }
            }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun fetchAccountFlow(
        bduss: String,
        sToken: String,
        cookie: String? = null
    ): Flow<Account> {
        return TiebaApi.getInstance()
            .loginFlow(bduss, sToken)
            .zip(TiebaApi.getInstance().initNickNameFlow(bduss, sToken)) { loginBean, _ ->
                DatabaseUtil.getAccountByUid(loginBean.user.id)?.apply {
                    this.bduss = bduss
                    this.sToken = sToken
                    this.cookie = cookie ?: getBdussCookie(bduss)
                    updateAccount(this, loginBean)
                } ?: Account(
                    uid = loginBean.user.id,
                    name = loginBean.user.name,
                    bduss = bduss,
                    tbs = loginBean.anti.tbs,
                    portrait = loginBean.user.portrait,
                    sToken = sToken,
                    cookie = cookie ?: getBdussCookie(bduss),
                )
            }
            .zip(SofireUtils.fetchZid()) { account, zid ->
                account.apply { this.zid = zid }
            }
            .flatMapConcat { account ->
                TiebaApi.getInstance()
                    .getUserInfoFlow(account.uid.toLong(), account.bduss, account.sToken)
                    .map { checkNotNull(it.data_?.user) }
                    .map { user ->
                        account.apply {
                            nameShow = user.nameShow
                            portrait = user.portrait
                        }
                    }
                    .catch {
                        emit(account)
                    }
            }

            .flowOn(Dispatchers.IO)
    }

    fun parseCookie(cookie: String): Map<String, String> {
        return cookie
            .split(";")
            .map { it.trim().split("=") }
            .filter { it.size > 1 }
            .associate { it.first() to it.drop(1).joinToString("=") }
    }

    @JvmStatic
    fun updateLoginInfo(cookie: String): Boolean {
        val cookies = parseCookie(cookie).mapKeys { it.key.uppercase() }
        val bduss = cookies["BDUSS"]
        val sToken = cookies["STOKEN"]
        if (bduss != null && sToken != null) {
            val account = getAccountInfoByBduss(bduss)
            runBlocking(Dispatchers.IO) {
                DatabaseUtil.updateAccount(
                    account.apply {
                        this.sToken = sToken
                        this.cookie = cookie
                    }
                )
            }
            return true
        }
        return false
    }

    fun exit(context: Context) {
        val leaving = getLoginInfo() ?: return
        changeSession(context) { app ->
            // Ignore a queued second tap after the first logout switched accounts.
            if (currentAccount?.id != leaving.id) return@changeSession
            val remaining = DatabaseUtil.deleteAccountAndListRemaining(leaving)
            val next = remaining.firstOrNull()
            publishSession(app, remaining, next)
            CookieManager.getInstance().removeAllCookies(null)
            val message = if (next == null) app.getString(R.string.toast_exit_account_success)
                else "退出登录成功，已切换至账号 " + (next.nameShow ?: next.name)
            Toast.makeText(app, message, Toast.LENGTH_SHORT).show()
        }
    }

    fun getSToken(): String? {
        val account = getLoginInfo()
        return account?.sToken
    }

    fun getCookie(): String? {
        val account = getLoginInfo()
        return account?.cookie
    }

    fun getUid(): String? {
        val account = getLoginInfo()
        return account?.uid
    }

    fun getBduss(): String? {
        val account = getLoginInfo()
        return account?.bduss
    }

    @JvmStatic
    fun getBdussCookie(): String? {
        val bduss = getBduss()
        return if (bduss != null) {
            getBdussCookie(bduss)
        } else null
    }

    fun getBdussCookie(bduss: String): String {
        return "BDUSS=$bduss; Path=/; Max-Age=315360000; Domain=.baidu.com; Httponly"
    }
}
