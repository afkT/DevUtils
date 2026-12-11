---
name: project-devengine-implementation
description: 维护 DevUtils 的 DevAssist Engine 契约和 DevEngine 第三方实现，包括新增或替换 JSON、Log、Image 等提供方，处理初始化、扩展入口和相关文档。
---

# DevEngine 实现

1. 在 [DevAssist Engine](../../../lib/DevAssist/src/main/java/dev/engine) 中阅读目标领域的门面、接口、配置、返回值和回调。在 [DevEngine 对应领域](references/reference.md#源码入口) 对照已有实现，使第三方库继续通过现有接口对外提供能力。
2. 需要第三方依赖时，按 [Gradle 依赖管理](../project-gradle-dependencies/SKILL.md)在集中配置声明并由目标模块引用。
3. 在 `core/<domain>` 实现第三方适配，沿用 `engine_<lib>.kt`、`<Lib>EngineImpl` 和同领域的配置、错误处理方式。新增或改写方法按 [Java/Kotlin 方法规范](../code-method-normalize/SKILL.md)整理。
4. 在 `DevEngine.kt` 按同领域写法补足创建和注册入口。只在目标提供方需要成为默认实现时改默认初始化。对外能力变化时再同步门面、Kotlin 扩展及调用方。
5. 在 [DevEngine README](../../../lib/DevEngine/README.md) 更新目标领域的实现条目和链接。新增领域时同步目录结构和依赖实现清单。
