# DevEngine 实现参考

按 [SKILL.md](../SKILL.md) 执行。以下用 JSON 领域对照接口、实现和调用路径。

## 源码入口

| 位置 | JSON 参考 |
|---|---|
| DevAssist 接口与门面 | [IJSONEngine.java](../../../../lib/DevAssist/src/main/java/dev/engine/json/IJSONEngine.java)、[DevJSONEngine.java](../../../../lib/DevAssist/src/main/java/dev/engine/json/DevJSONEngine.java) |
| DevEngine 第三方实现 | [engine_gson.kt](../../../../lib/DevEngine/src/main/java/dev/engine/core/json/engine_gson.kt)、[engine_fastjson.kt](../../../../lib/DevEngine/src/main/java/dev/engine/core/json/engine_fastjson.kt) |
| DevEngine Kotlin 扩展 | [json.kt](../../../../lib/DevEngine/src/main/java/dev/engine/extensions/json/json.kt) 中的 `getJSONEngine`、`toJson` 与 `fromJson` |
| DevEngine 入口 | [DevEngine.kt](../../../../lib/DevEngine/src/main/java/dev/engine/DevEngine.kt) |
| 实现文档 | [DevEngine README](../../../../lib/DevEngine/README.md) 的「JSON 映射」及可选实现方案 |

## 创建、注册与初始化

- `newGsonEngineImpl()` 创建实现，`defaultGsonEngineImpl()` 调用创建方法并通过 `DevJSONEngine.setEngine(this)` 注册。某些领域在注册后还需传入配置并调用 `initialize`，以同领域实现为准。
- `completeInitialize` 准备共用依赖并委托 `initializeDefaultEngines`。JSON 当前初始化选择 Gson，Fastjson2 为可选实现。增加现有领域的可选实现时保留默认选择。
- 新增领域时补齐同类 `setXxxEngine`、`getXxx`、`getXxxAssist` 入口。已有按键选引擎的行为时保留，JSON 扩展在键未命中时回退到默认引擎。
