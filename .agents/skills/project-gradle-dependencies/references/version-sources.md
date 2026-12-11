# Gradle 构件与版本查证来源

通过 [Gradle 配置](../SKILL.md#定位坐标与引用) 确定构件实际使用的仓库，再选对应的查询渠道。

| 来源 | 何时查阅 |
| --- | --- |
| [Maven Central](https://central.sonatype.com/) | 查询 Maven Central 构件和版本 |
| [Google Maven](https://maven.google.com/) 与 [AndroidX 发布说明](https://developer.android.com/jetpack/androidx/releases) | 核对 AndroidX、Compose 及 Google SDK 的发布渠道和版本 |
| [AndroidX 版本总览](https://developer.android.com/jetpack/androidx/versions) 与 [旧 Support 构件映射](https://developer.android.com/jetpack/androidx/migrate/artifact-mappings) | 确认稳定版和 AndroidX 迁移坐标 |
| [Compose BOM 映射](https://developer.android.com/develop/ui/compose/bom/bom-mapping) | 确认 BOM 对应的组件版本 |
| [Gradle Plugin Portal](https://plugins.gradle.org/) | 查插件 ID、版本及使用方式 |
| [JitPack 构建查询](https://docs.jitpack.io/api/) | 核对 `com.github.OWNER:Repo:Tag` 或多模块坐标及对应 tag 的构建状态 |
| 库的 Releases、Tags 和 README | 核对官方推荐版本、坐标迁移及破坏性变更 |

可用的查询模板：

- Maven Central 搜索 API：`https://search.maven.org/solrsearch/select?q=g:"GROUP"+AND+a:"ARTIFACT"&core=gav&rows=50&wt=json`。候选版本在 `response.docs[].v`。
- Maven 元数据：`https://repo.maven.apache.org/maven2/GROUP_PATH/ARTIFACT/maven-metadata.xml`，Google Maven 可使用 `https://dl.google.com/dl/android/maven2/GROUP_PATH/ARTIFACT/maven-metadata.xml`。将 group 的点号替换为斜线。
- GitHub 发布：`https://api.github.com/repos/OWNER/REPO/releases` 或 `https://github.com/OWNER/REPO/releases`。没有 Release 时对照 README 与 Tags。

MVNRepository 等聚合站可用于定位构件。
