package com.huanchengfly.tieba.post.ui.widgets.compose

import org.junit.Assert.assertEquals
import org.junit.Test

class ChangelogTest {
    @Test fun githubAttachmentsAreNotRenderedAsText() {
        val raw = """
            ## 本次更新
            - **楼中楼**支持配图
            ![截图](https://example.org/preview.png)
            <details open>
            <summary>SHA-256</summary>
            ```text
            ${"a".repeat(64)}  app.apk
            ```
            </details>
            [查看详情](https://example.org)
        """.trimIndent()
        assertEquals("本次更新\n· 楼中楼支持配图\n\n查看详情", renderChangelog(raw))
    }

    @Test fun standaloneHashIsHiddenButNormalCodeIsPreserved() {
        assertEquals("修复 v2", renderChangelog("修复 `v2`\nSHA-256 ${"0".repeat(64)}"))
    }
}
