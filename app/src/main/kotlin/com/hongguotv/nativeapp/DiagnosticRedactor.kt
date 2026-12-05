// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp

/** Best-effort redaction for user-requested diagnostic exports, never account storage. */
internal object DiagnosticRedactor {
    private val headers=Regex("""(?im)(\b(?:authorization|cookie|set-cookie)\s*[:=]\s*)[^\r\n]+""")
    private val fields=Regex("""(?i)(["']?\b(?:access_token|refresh_token|token|password|passwd|secret|private_key|api_key|apikey)\b["']?\s*[:=]\s*)(?:"[^"]*"|'[^']*'|[^\s,;&}]+)""")
    private val urls=Regex("""(?i)https?://[^\s<>"']+""")
    fun redact(value:String):String {
        val noHeaders=headers.replace(value){it.groupValues[1]+"[已隐藏]"}
        val noFields=fields.replace(noHeaders){it.groupValues[1]+"[已隐藏]"}
        return urls.replace(noFields,"[链接已隐藏]")
    }
}
