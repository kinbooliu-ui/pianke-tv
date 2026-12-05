package com.hongguotv.core
import com.hongguotv.internal.html.Jsoup
import org.junit.Assert.*
import org.junit.Test
class OemParserIsolationTest {
 @Test fun isolatedParserRetainsSelectorsAndResources() {
  val doc=Jsoup.parse("<article><p class='metrics-x'>123万热度 &amp; 更多</p><img src='poster.jpg'></article>")
  assertEquals("123万热度 & 更多",doc.selectFirst("article")!!.selectFirst("p[class*=metrics-]")!!.text())
  assertEquals("poster.jpg",doc.selectFirst("img[src]")!!.attr("src"))
  assertTrue(Jsoup::class.java.name.startsWith("com.hongguotv.internal.html."))
 }
}
