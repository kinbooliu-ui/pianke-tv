package com.hongguotv.nativeapp
import org.junit.Assert.*
import org.junit.Test

class DiagnosticRedactorTest {
    @Test fun hidesWholeAuthorizationAndCookies(){
        val out=DiagnosticRedactor.redact("Authorization: Bearer example-secret\nCookie: session=example-cookie; uid=123\njava.io.IOException")
        assertFalse(out.contains("example-secret"));assertFalse(out.contains("example-cookie"));assertFalse(out.contains("uid=123"))
        assertTrue(out.contains("java.io.IOException"))
    }
    @Test fun hidesQuotedAndUnquotedSecrets(){
        val out=DiagnosticRedactor.redact("{\"access_token\":\"sample-access\",\"password\":\"example pass\"}\nrefresh_token=sample-refresh&api_key=sample-api")
        listOf("sample-access","example pass","sample-refresh","sample-api").forEach{assertFalse(out.contains(it))}
    }
    @Test fun removesPrivateAddressesAndRemoteTokensFromLinks(){
        val out=DiagnosticRedactor.redact("failed http://192.168.1.100:12345/0123456789abcdef?token=example\nhttps://example.org/video?id=123")
        assertFalse(out.contains("192.168"));assertFalse(out.contains("0123456789abcdef"));assertFalse(out.contains("example.org"))
    }
    @Test fun keepsUsefulStackFrames(){
        val stack="java.io.IOException\n    at com.example.Player.start(Player.kt:42)\nCaused by: java.lang.IllegalStateException"
        assertEquals(stack,DiagnosticRedactor.redact(stack))
    }
    @Test fun redactionCanBeAppliedAgainForOldExports(){
        val first=DiagnosticRedactor.redact("token=example-secret\nhttps://example.org/private")
        assertEquals(first,DiagnosticRedactor.redact(first))
    }
}
