package com.huanchengfly.tieba.post.services

import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobParameters
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.Intent.ACTION_VIEW
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import com.huanchengfly.tieba.post.utils.AccountUtil
import androidx.core.app.NotificationCompat
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.models.MsgBean
import com.huanchengfly.tieba.post.pendingIntentFlagImmutable
import com.huanchengfly.tieba.post.ui.common.theme.utils.ThemeUtils
import com.huanchengfly.tieba.post.utils.LauncherIcons
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

internal data class UnreadCounts(val replies: Int, val mentions: Int) {
    val total: Int get() = (replies.toLong() + mentions).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

    companion object {
        fun parse(reply: String?, at: String?): UnreadCounts? {
            fun count(value: String?) = value?.trim()?.toIntOrNull()?.takeIf { it >= 0 }
            val replies = count(reply)
            val mentions = count(at)
            if (replies == null && mentions == null) return null
            return UnreadCounts(replies ?: 0, mentions ?: 0)
        }
    }
}

class NotifyJobService : JobService() {
    private val notificationManager by lazy { getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager }
    private var activeCall: Call<MsgBean>? = null

    private fun createChannel(id: String, name: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                id,
                name, NotificationManager.IMPORTANCE_DEFAULT
            )
            channel.group = CHANNEL_GROUP
            channel.setShowBadge(true)
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onStartJob(params: JobParameters): Boolean {
        val uid = AccountUtil.currentAccount?.uid?.takeIf { it.isNotBlank() } ?: return false
        val request = TiebaApi.getInstance().msg()
        activeCall = request
        request.enqueue(object : Callback<MsgBean> {
            override fun onFailure(call: Call<MsgBean>, t: Throwable) {
                if (activeCall !== call) return
                activeCall = null
                jobFinished(params, uid == AccountUtil.currentAccount?.uid)
            }

            override fun onResponse(call: Call<MsgBean>, response: Response<MsgBean>) {
                if (activeCall !== call) return
                activeCall = null
                try {
                    if (uid != AccountUtil.currentAccount?.uid || !response.isSuccessful) return
                    val body = response.body() ?: return
                    if (!body.errorCode.isNullOrBlank() && body.errorCode != "0") return
                    val message = body.message ?: return
                    val counts = UnreadCounts.parse(message.replyMe, message.atMe) ?: return
                    broadcastCount(uid, CHANNEL_TOTAL, counts.total)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val group = NotificationChannelGroup(CHANNEL_GROUP, CHANNEL_GROUP_NAME)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) group.description = "贴吧的各种消息通知"
                        notificationManager.createNotificationChannelGroup(group)
                        createChannel(CHANNEL_REPLY, CHANNEL_REPLY_NAME)
                        createChannel(CHANNEL_AT, CHANNEL_AT_NAME)
                    }
                    publish(uid, counts.replies, ID_REPLY, CHANNEL_REPLY, CHANNEL_REPLY_NAME, R.string.tips_message_reply, 0)
                    publish(uid, counts.mentions, ID_AT, CHANNEL_AT, CHANNEL_AT_NAME, R.string.tips_message_at, 1)
                } catch (e: SecurityException) {
                    Log.w(TAG, "Notifications unavailable", e)
                } finally {
                    jobFinished(params, response.code() >= 500)
                }
            }
        })
        return true
    }

    private fun broadcastCount(uid: String, channel: String, count: Int) {
        sendBroadcast(Intent(ACTION_NEW_MESSAGE).setPackage(packageName)
            .putExtra("uid", uid).putExtra("channel", channel).putExtra("count", count))
    }

    private fun publish(uid: String, count: Int, id: Int, channel: String, name: String, text: Int, tab: Int) {
        if (count == 0) {
            notificationManager.cancel(id)
            return
        }
        broadcastCount(uid, channel, count)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        updateNotification(getString(text, count.toString()), id, channel, name,
            Intent(ACTION_VIEW, Uri.parse("tblite://notifications/$tab")))
    }

    override fun onStopJob(params: JobParameters): Boolean {
        val request = activeCall
        activeCall = null
        request?.cancel()
        return request != null
    }

    /**
     * 把通知的 ACTION_VIEW 意图改成显式组件。
     *
     * 本包的 tblite scheme 同时被主 Activity 与各图标别名声明，隐式 intent 的落点由系统挑，
     * 可能挑到与当前任务根不同的组件，任务无法复用 → 点通知看起来像「App 重启」。显式指向
     * 当前启用的启动组件（用户桌面图标对应的那个）才能命中 singleTask 复用并走 onNewIntent。
     */
    private fun resolveLaunchIntent(intent: Intent): Intent {
        val probe = Intent(ACTION_VIEW, Uri.parse("tblite://notifications/0"))
        val candidates = packageManager.queryIntentActivities(probe, PackageManager.MATCH_DEFAULT_ONLY)
            .map { it.activityInfo }
            .filter { it.packageName == packageName }
            .map { it.name }
        // 图标切换后启用的是别名，优先它；否则回落到主 Activity
        val target = candidates.firstOrNull {
            it != LauncherIcons.NEW_ICON && LauncherIcons.ICONS.contains(it)
        } ?: candidates.firstOrNull() ?: LauncherIcons.NEW_ICON
        return Intent(intent).apply {
            component = ComponentName(this@NotifyJobService, target)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
    }

    private fun updateNotification(
        text: String,
        id: Int,
        channel: String,
        channelName: String,
        intent: Intent
    ) {
        val notification = NotificationCompat.Builder(this, channel)
            .setSubText(channelName)
            .setContentText(getString(R.string.tip_touch_to_view))
            .setContentTitle(text)
            .setSmallIcon(R.drawable.flow_notification)
            .setWhen(System.currentTimeMillis())
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(
                PendingIntent.getActivity(
                    this,
                    0,
                    resolveLaunchIntent(intent),
                    pendingIntentFlagImmutable() or PendingIntent.FLAG_UPDATE_CURRENT
                )
            )
            .setColor(ThemeUtils.getColorByAttr(this, R.attr.colorPrimary))
            .build()
        notificationManager.notify(id, notification)
    }

    companion object {
        val TAG = NotifyJobService::class.java.simpleName
        const val ACTION_NEW_MESSAGE = "com.huanchengfly.tieba.post.action.NEW_MESSAGE"
        const val CHANNEL_GROUP = "20"
        const val CHANNEL_AT = "3"
        const val CHANNEL_AT_NAME = "提到我的"
        const val CHANNEL_TOTAL = "total"
        const val ID_REPLY = 20
        const val ID_AT = 21
        private const val CHANNEL_GROUP_NAME = "消息通知"
        private const val CHANNEL_REPLY = "2"
        private const val CHANNEL_REPLY_NAME = "回复我的"
    }
}