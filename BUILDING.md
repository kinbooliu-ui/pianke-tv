# 构建片刻

## 工具与依赖

- JDK 17、Android SDK Platform 36、Build Tools 36.0.0。
- Gradle 8.14.3（工程内含 Wrapper）、Android Gradle Plugin 8.11.0、Kotlin 2.1.20。
- 构建需能访问 Google Maven、Maven Central 和 Gradle 下载服务；依赖版本以构建脚本为准。
- `core/libs/html-parser-1.23.2-isolated.jar` 是随工程提供的 jsoup 重定位版本。许可证见 `licenses/jsoup-MIT.txt`。需要重建时，从 jsoup 官方 Maven 发行获取 1.23.2，再运行 `python3 tools/relocate_jsoup.py input.jar core/libs/html-parser-1.23.2-isolated.jar`。

## 本机构建

1. 安装上述工具。在 Android Studio 打开工程，或设置 ANDROID_HOME 指向自己的 SDK。不要提交 local.properties。
2. 创建你自己的开发签名。以下示例采用公开的 Android 调试密钥默认口令，仅限个人开发，不要将其作为生产签名：

```sh
mkdir -p .local-signing
keytool -genkeypair -keystore .local-signing/debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=Android Debug,O=Android,C=US'
```

3. macOS / Linux 运行：

```sh
export HONGGUOTV_DEBUG_KEYSTORE="$PWD/.local-signing/debug.keystore"
export HONGGUOTV_VERSION_CODE=76
export HONGGUOTV_VERSION_NAME=0.38.6
./gradlew -PdesignTest :core:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

`designTest` 保留现有 `com.hongguotv.nativeapp.design13` 包名后缀，关闭调试标志并启用 R8 与资源压缩。输出：`app/build/outputs/apk/debug/app-debug.apk`，显示版本为 `0.38.6-design13`。

Windows 可设置同名环境变量后使用 `gradlew.bat`。原构建脚本的默认 debug 签名路径是旧工作目录；设置 HONGGUOTV_DEBUG_KEYSTORE 后不依赖该目录。

自行构建的签名与发布包不同，通常不能直接覆盖发布包。不要索取或公开发布者的签名私钥。

## Release 构建

自行配置 HONGGUOTV_KEYSTORE、HONGGUOTV_STORE_PASSWORD、HONGGUOTV_KEY_ALIAS、HONGGUOTV_KEY_PASSWORD，再执行 `./gradlew :app:assembleRelease`。私钥和密码只保存在自己的安全环境中。

`tools/signing-oracle.cjs` 是上游测试夹具再生成工具，依赖上游 vendor 文件；普通编译和现有单元测试不需要重新生成夹具。未附带私有可选解码器；不要使用 -Pvc2test。

## 验证边界

已有本地记录显示构建 76 的核心及应用单元测试无失败，并做过 Android 电视和窗口尺寸检查；这不是所有品牌实机认证。本次公开副本的重新构建结果在发布记录单独记载，不能仅用旧记录代替。
