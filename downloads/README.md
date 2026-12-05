# 片刻下载

- **片刻.apk**：电视安装文件，版本 0.38.6-design13，构建 76。
- **[对应源码 ZIP](https://github.com/kinbooliu-ui/pianke-tv/archive/077cf0a49e654abdae3d948c2bcf873c0c736c27.zip)**：构建该版本使用的完整源码、资源、依赖说明与许可证。
- **SHA256SUMS**：文件校验值。
- **release.json**：版本、源码提交和文件信息。

[点击下载片刻.apk](https://github.com/kinbooliu-ui/pianke-tv/raw/refs/heads/main/downloads/片刻.apk)

[安装说明](../docs/安装说明.txt) · [电脑安装补充](../docs/电脑安装补充.txt) · [构建方法](../BUILDING.md)

## 安装前

适用于允许安装第三方应用的 Android 电视或盒子，最低 Android 5.0。不是所有电视系统均支持安装 APK，也没有完成所有品牌、型号的实机验证。

本版沿用现有签名，可用于升级同签名的片刻 design13 本地版本。上游红果客户端与其他人自行构建的版本不保证可直接覆盖；不要在未备份数据时随意卸载。

本版应用内更新入口仍关联上游，片刻更新请以本目录发布文件为准。

## 构建与检查

对应源码提交：`077cf0a49e654abdae3d948c2bcf873c0c736c27`。

构建参数：`HONGGUOTV_VERSION_CODE=76 HONGGUOTV_VERSION_NAME=0.38.6`，Gradle 使用 `-PdesignTest :app:assembleDebug`。APK 保留代码混淆，公开源码仍可正常修改、构建和按 GPL 再分发。

本版增加矢量路径数字格式与 FrameLayout 焦点前景的旧系统兼容修正，其余功能沿用之前版本。检查结果见 release.json；本次不包含新增品牌电视的实机验收。
