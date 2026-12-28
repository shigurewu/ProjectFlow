package com.huanchengfly.tieba.post.ui.page.chat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.im.ImManager
import com.huanchengfly.tieba.post.im.ImStatus
import com.huanchengfly.tieba.post.utils.AccountUtil
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

/** 私信作为消息中心的第四个分类，独立进入，返回回到原消息列表。 */
@Destination
@Composable
fun ConversationsPage(navigator: DestinationsNavigator, folded: Boolean = false) {
    ProvideNavigator(navigator) {
        MyScaffold(backgroundColor = androidx.compose.material3.MaterialTheme.colorScheme.surface, topBar = {
            TitleCentredToolbar(
                title = { Text(if (folded) "折叠消息" else stringResource(R.string.title_chat)) },
                navigationIcon = { BackNavigationIcon { navigator.navigateUp() } }
            )
        }) { padding ->
            if (!com.huanchengfly.tieba.post.im.PrivateMessaging.enabled) {
                com.huanchengfly.tieba.post.ui.widgets.compose.EmptyState(
                    title = "\u79c1\u4fe1\u529f\u80fd\u6682\u672a\u5f00\u653e",
                    modifier = Modifier.fillMaxSize().padding(padding),
                    illustration = com.huanchengfly.tieba.post.ui.widgets.compose.EmptyIllustration.Messages,
                )
                return@MyScaffold
            }
            val uid = AccountUtil.LocalAccount.current?.uid.orEmpty()
            val status by ImManager.imStatus.collectAsState()
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (uid.isNotBlank() && status != ImStatus.Ready) {
                    ChatNotice(when {
                        status is ImStatus.Connecting -> "正在连接私信…"
                        status is ImStatus.Error -> "私信连接暂不可用，正在重连"
                        else -> "等待网络连接…"
                    }, busy = status is ImStatus.Connecting)
                }
                Box(Modifier.weight(1f)) { ChatListPage(folded = folded) }
            }
        }
    }
}
