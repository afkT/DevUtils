# DevUtils 协作指南

- 以当前仓库的实现、测试和文档为准，沿用相关模块的现有约定，按任务范围验证。
- DevUtils 是多模块 Android 工程。根据 [settings.gradle](settings.gradle) 确认模块，库位于 `lib/`，演示和使用示例位于 `application/`。构建使用仓库的 Gradle Wrapper，依赖与版本以 `file/gradle/` 和 `file/deps/` 为准。
- 按 [技能索引](.agents/README.md#技能) 选择适用技能及所需搭配。若客户端未自动发现技能，直接打开对应的 `.agents/skills/<name>/SKILL.md`，再按需读取其参考文件。
- 仅在用户明确要求时执行 Android 平台适配（含平台行为排查、SDK 升级或新 API 封装）、已有第三方依赖版本的查证或升级，以及发版记录整理。
- 创建、重构技能，或增删、重命名规则、技能和参考文件时，查阅 [DevUtils 技能编写与维护](.agents/rules/skill-conventions.md)，同步更新索引和相关链接。
