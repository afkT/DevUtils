# DevUtils 规则与技能索引

从仓库根目录打开 DevUtils 时，协作入口是 [AGENTS.md](../AGENTS.md)。下表链接到各任务的执行说明。

## 使用共用规则和技能

规则使用 Markdown，技能按 [Agent Skills 规范](https://agentskills.io/specification) 存放在 `.agents/skills/`。

客户端未自动加载项目指南时，指定读取仓库根目录的 `AGENTS.md`。技能未出现在客户端列表时，按下表打开对应的 `SKILL.md`。

## 规则

| 规则 | 何时查阅 |
| --- | --- |
| [DevUtils 技能编写与维护](rules/skill-conventions.md) | 编写和评审技能，维护规则与技能索引及相关链接。 |

## 技能

| 技能 | 作用与适用场景 |
| --- | --- |
| [android-version-platform-adapt](skills/android-version-platform-adapt/SKILL.md) | 按明确请求排查平台行为、升级 Android SDK 或封装新 API，核对生效门槛、权限和 Manifest。<br>改写方法时查 [Java/Kotlin 方法规范](skills/code-method-normalize/SKILL.md)，涉及依赖时查 [Gradle 依赖管理](skills/project-gradle-dependencies/SKILL.md)。 |
| [android-xml-resource](skills/android-xml-resource/SKILL.md) | 维护 Android XML 资源命名和状态资源，在 XML 与 Java/Kotlin 中复用 dp/sp 尺寸资源。<br>选用背景组件时查 [布局背景与圆角](skills/project-ui-background-effects/SKILL.md)，匹配控件样式时查 [DevSimple ViewTheme](skills/ui-devsimple-viewtheme/SKILL.md)。 |
| [code-method-normalize](skills/code-method-normalize/SKILL.md) | 实现或整理 Java/Kotlin 工具方法，统一形参、JavaDoc/KDoc、布尔返回值和异常处理。 |
| [project-binding-adapter-from-source](skills/project-binding-adapter-from-source/SKILL.md) | 从 Java/Kotlin 工具方法或 View API 编写和维护 DevSimple 的 BindingAdapter，处理属性命名、重复触发、可空状态和成组参数。<br>编写方法与 KDoc 时查 [Java/Kotlin 方法规范](skills/code-method-normalize/SKILL.md)。 |
| [project-devengine-implementation](skills/project-devengine-implementation/SKILL.md) | 维护 DevAssist Engine 契约及 DevEngine 第三方实现，包括初始化、扩展和文档。<br>新增依赖时查 [Gradle 依赖管理](skills/project-gradle-dependencies/SKILL.md)，改写方法时查 [Java/Kotlin 方法规范](skills/code-method-normalize/SKILL.md)。 |
| [project-gradle-dependencies](skills/project-gradle-dependencies/SKILL.md) | 在集中配置中新增或复用依赖并接入模块，按明确请求查证或升级已有依赖版本。 |
| [project-ui-background-effects](skills/project-ui-background-effects/SKILL.md) | 按圆角、描边、阴影、渐变、状态背景和裁剪等需求选用 DevWidget Round 或 ShadowLayout。<br>采用通用状态资源时查 [Android XML 资源](skills/android-xml-resource/SKILL.md)，引入依赖时查 [Gradle 依赖管理](skills/project-gradle-dependencies/SKILL.md)，匹配 ShadowLayout 样式时查 [DevSimple ViewTheme](skills/ui-devsimple-viewtheme/SKILL.md)。 |
| [release-changelog-update](skills/release-changelog-update/SKILL.md) | 按明确请求，依据 Git 提交和当前发版配置更新各库的 CHANGELOG 或整理发版说明。 |
| [ui-devsimple-viewtheme](skills/ui-devsimple-viewtheme/SKILL.md) | 新增控件、整理布局或迁移旧样式时，按 DevSimple 的 XML 资源选择 ViewTheme 默认样式和变体。 |
| [ui-dialogx-dialog](skills/ui-dialogx-dialog/SKILL.md) | 维护 DialogX 的对话框、菜单、等待提示和自定义弹层，轻提示与应用内通知优先复用 DevEngine。<br>新增主题包或升级依赖时查 [Gradle 依赖管理](skills/project-gradle-dependencies/SKILL.md)，改动引擎接口、默认实现或初始化时查 [DevEngine 实现](skills/project-devengine-implementation/SKILL.md)。 |
