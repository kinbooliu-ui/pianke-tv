plugins { kotlin("jvm"); application }
kotlin { jvmToolchain(17) }
dependencies {
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.bouncycastle:bcprov-jdk18on:1.79")
    implementation("org.json:json:20240303")
    // OEM systems may bundle obsolete org.jsoup classes on the boot classpath.
    implementation(files("libs/html-parser-1.23.2-isolated.jar"))
    testImplementation("junit:junit:4.13.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
}
application { mainClass.set("com.hongguotv.core.ProbeKt") }
