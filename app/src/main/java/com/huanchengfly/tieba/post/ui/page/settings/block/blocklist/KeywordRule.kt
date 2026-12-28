package com.huanchengfly.tieba.post.ui.page.settings.block.blocklist

internal fun parseKeywordRule(input: String, regex: Boolean): List<String> {
    if (input.isBlank()) return emptyList()
    if (!regex) return input.split(' ').filter { it.isNotBlank() }
    return try {
        java.util.regex.Pattern.compile(input)
        listOf(input)
    } catch (_: java.util.regex.PatternSyntaxException) {
        emptyList()
    }
}
