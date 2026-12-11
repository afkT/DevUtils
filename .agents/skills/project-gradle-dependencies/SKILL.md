---
name: project-gradle-dependencies
description: >-
  在 DevUtils 的集中 Gradle 配置中新增或复用依赖坐标、接入模块，并按需核对或升级版本。
  涵盖 AndroidX、Kotlin、Compose、第三方库与 Gradle 插件。仅在用户明确要求查证或升级
  已有依赖版本时进入对应流程。
---

# DevUtils Gradle 依赖管理

## 定位坐标与引用

1. 从 [file/gradle/config.gradle](../../../file/gradle/config.gradle) 确认实际加载的配置。按依赖的 group、artifact 和配置键查找已有声明，再查 [file/deps](../../../file/deps/) 和目标模块的 `build.gradle`。构建插件同时检查根 [build.gradle](../../../build.gradle) 和 [settings.gradle](../../../settings.gradle)。
2. 版本来自 `${versions.xxx}` 时，跟到 [file/gradle/versions.gradle](../../../file/gradle/versions.gradle)。Compose 无版本条目先检查 BOM。

| 配置文件（相对 `file/gradle/`） | 依赖映射 |
| --- | --- |
| `config.gradle` | `deps.build` 为构建插件，`deps.afkt` 为 Dev 系列依赖 |
| `config_kotlin.gradle` | `deps_kotlin` 为 Kotlin、JetBrains 生态及同类 KTX 依赖 |
| `config_androidx.gradle` | `deps_androidx` 为 AndroidX、CameraX、Material 等库 |
| `config_compose.gradle` | `deps_compose` 为 Compose BOM、BOM 管理的组件及有独立版本的官方集成 |
| `config_compose_libs.gradle` | `deps_compose_lib` 为第三方 Compose 库 |
| `config_libs.gradle` | `deps_lib` 为其他第三方库，按现有用途分组 |

库依赖的解析来源以 [模块仓库配置](../../../file/gradle/build/build_repositories.gradle) 为准，先检查 DevUtils、JitPack 和旧依赖的来源限制，再核对官方仓库与镜像的优先级。构建脚本的仓库见根 `build.gradle`。

## 新增或引用依赖

1. 复用已有键。新坐标按上表和相邻条目落位，键名用小写和下划线，同库多模块保持相同前缀。沿用当前注释风格，说明用途并附已核实的官方文档或仓库链接。
2. 根据目标模块在 `file/deps/` 的共享清单或模块 `build.gradle` 引用，避免重复硬编码坐标。官方 Android 依赖与示例项目第三方聚合清单分别参考 `deps_android.gradle` 和 `deps_project.gradle`。沿用模块的 `api`、`implementation`、`ksp` 或 `kapt` 等配置。
3. 使用 BOM 管理的 Compose 组件时，按项目配置引入 `implementation platform(deps_compose.bom)` 并引用无版本坐标。独立版本的集成库沿用各自的声明。添加陌生坐标或确定指定版本时，按 [版本查证来源](references/version-sources.md) 核对。

## 查证或升级依赖版本

仅在用户明确要求核对或升级已有依赖时执行。只查证时说明当前版本、可采用的版本和依据。收到升级请求后，再按下列流程修改配置。

1. 根据实际解析仓库确认构件已发布并可解析，再用项目发布说明核对推荐版本、渠道和迁移要求。默认采用稳定版。已使用预览渠道时先核对该渠道，用户指定版本时以指定版本为目标。JitPack 依赖同时核对构建结果。查询入口见 [版本查证来源](references/version-sources.md)。
2. 核对同库配套模块、BOM 和 [统一版本配置](../../../file/gradle/build/unified/unified_library_config.gradle) 中的 `resolutionStrategy.force`，避免只改声明版本。联合核对 Kotlin、AGP、编译器和插件的兼容性。跨主版本时说明迁移影响。
3. 字面量版本在坐标声明中修改。共享版本变量在 `versions.gradle` 更新并检查所有消费者。BOM 管理的组件通过 BOM 升级。同库配套坐标需要同步时一起更新，官方迁移坐标后同步受影响的引用及注释。
4. 在受影响的模块验证依赖解析或对应 Gradle 任务，例如 `./gradlew :模块:dependencies`。汇总旧版、新版及依据，说明未能确认的版本或兼容性问题。
