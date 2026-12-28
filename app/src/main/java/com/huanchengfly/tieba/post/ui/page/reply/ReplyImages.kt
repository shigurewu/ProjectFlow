package com.huanchengfly.tieba.post.ui.page.reply

internal const val ReplyImageLimit = 9

internal fun appendReplyImages(images: List<String>, added: List<String>): List<String> =
    images + added.take((ReplyImageLimit - images.size).coerceAtLeast(0))

internal fun removeReplyImage(images: List<String>, index: Int): List<String> =
    if (index in images.indices) images.filterIndexed { i, _ -> i != index } else images
