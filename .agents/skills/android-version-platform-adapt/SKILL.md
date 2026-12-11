---
name: android-version-platform-adapt
description: >-
  仅在用户明确要求 Android 版本适配、平台行为排查、SDK 版本升级或新 API 封装时使用。
  对照官方文档核对行为变更、权限和 Manifest 要求，判断 DevUtils 模块的影响并完成适配。
---

# Android 版本平台适配

## 确认范围

- 确认目标 Android 版本、模块和任务范围，区分运行兼容、`targetSdk`/`compileSdk` 升级与新 API 封装。
- 从 [versions.gradle](../../../file/gradle/versions.gradle) 和目标模块构建配置读取现有 SDK 版本。API level 和 `Build.VERSION_CODES` 常量以该版本的 SDK 设置页及 [API Reference](https://developer.android.com/reference/android/os/Build.VERSION_CODES) 为准。升级 SDK 时核对 AGP 兼容性。

## 核对平台变更

1. 从 [Android 版本页](https://developer.android.com/about/versions) 进入目标版本。分别确认运行于该版本即生效的变更，以及达到指定 `targetSdk` 才生效的变更，记录实际触发条件。
2. 查功能总览、迁移指南、SDK 设置和相关发行说明，再沿官方链接查阅专题页。全量适配检查目标版本可发现的 `changes/`、`features/` 等深度页，专项排查只查相关条目。查找方法见[官方页面与深页扫描](references/reference.md#官方页面与深页扫描)。
3. 封装新 API 前，在 [Android API Reference](https://developer.android.com/reference) 核对签名、版本门槛、权限和 Manifest 要求。遇到访问失败，搜索对应官方页面并重试。

## 落地与验证

- 先定位受影响的模块和调用路径。[DevApp](../../../lib/DevApp/) 已有版本判断与同领域工具类，检索方式见[仓库落点](references/reference.md#仓库落点)。
- 使用已有版本判断或 `@RequiresApi` 明确新 API 门槛，保留旧系统的安全行为。改动方法时查 [Java/Kotlin 方法规范](../code-method-normalize/SKILL.md)，在相关类或方法文档中链接官方依据。涉及依赖坐标或版本时查 [Gradle 依赖维护](../project-gradle-dependencies/SKILL.md)。
- 在目标系统的模拟器或真机验证受影响流程。升级 `targetSdk` 时复查目标平台专属行为和适用的 Google Play 要求。
- 汇总受影响模块、已处理或待验证项及官方依据，分别归入所有应用行为、目标 SDK 行为和可选新 API。
