# 原生版第三方声明

`core` 中内容请求签名、Spade URL / key 处理、MP4 CENC 处理是以下 GPL-3.0 源码的 Kotlin 移植：

- drpys, `spider/js/红果果[短].js`
- https://github.com/woshishiq1/drpys/tree/22261adfa31435e3b3ef5a730b8a2a75bcaf1715
- 本仓库对照源：`../server/vendor/hongguo.cjs`，取回于 2026-09-21。
- 本版改动：完整 Kotlin 实现；签名只选择已验证的 hash branch 0；加密媒体通过 Media3 DataSource 直接读取；增加样本边界检查、子样本处理和 AVC 原始编码恢复。

`kotlin-tv/` 原生应用源码和派生实现以 GPL-3.0-only 发布，许可证全文见 `LICENSE`。发布 APK 时同时提供本分支对应源码、Gradle 包装器和构建说明。APK 不包含 Node、React Native、JavaScript 引擎或该 JavaScript 源文件。`tools/signing-oracle.cjs` 仅为开发期生成对照测试数据的工具，不参与应用构建或运行。

其他依赖：

- ZXing core（本机生成手机输入与更新二维码）：https://github.com/zxing/zxing — Apache-2.0
- Kotlin 标准库：https://github.com/JetBrains/kotlin — Apache-2.0
- AndroidX Media3：https://github.com/androidx/media — Apache-2.0
- OkHttp / Okio：https://github.com/square/okhttp / https://github.com/square/okio — Apache-2.0
- Bouncy Castle SM3：https://github.com/bcgit/bc-java — MIT
- jsoup（仅解析官网 HTML，不执行网页脚本）：https://jsoup.org/ — MIT
- Android desugar_jdk_libs：https://github.com/google/desugar_jdk_libs — GPL-2.0 with Classpath Exception
- org.json（仅 JVM 工具，APK 使用 Android 内置实现）：https://github.com/stleary/JSON-java — 公有领域声明
- JUnit（仅测试）：https://github.com/junit-team/junit4 — EPL-1.0

原始应用图标、TV banner 及其他沿用素材保留上游来源；片刻分支另有品牌与界面素材调整。这里的应用不是内容平台官方客户端。


## 片刻分支补充（2026-12-06）

本分支基于 jycao2/hongguoTV 本地 0.37.1 基线修改，包含片刻品牌、界面、焦点、播放状态和兼容性调整。原始版权及上述来源链继续保留；未声称上游作者认可本分支。

- `app/src/main/assets/design-regular.otf` 的内部字体名称为 Noto Sans CJK SC Regular，版权记录为 Adobe（2014–2021），按 SIL Open Font License 1.1 分发。许可见 `licenses/NotoSansCJK-OFL.txt`，项目：https://github.com/notofonts/noto-cjk 。字体仍按其自身许可证提供。
- 功能图标采用 Heroicons solid（Tailwind Labs），MIT；见 ACTION_ICONS_LICENSE.md 与 HEROICONS_LICENSE.txt。
- `core/libs/html-parser-1.23.2-isolated.jar` 为 jsoup 1.23.2 的包名重定位构建，不是自研解析器；MIT，许可见 licenses/jsoup-MIT.txt，重定位脚本见 tools/relocate_jsoup.py。
- 原协议测试夹具生成脚本仍引用上游 vendor 路径，仅用于可选再生成；常规构建使用随源码提供的测试夹具。

本源码发行不包含发布者的签名私钥、账号凭据、个人备份或私人测试日志。代码开源不是第三方内容或接口授权。
