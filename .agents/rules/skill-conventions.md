# DevUtils 技能编写与维护

创建、重命名、拆分或评审 `.agents/skills/` 下的技能时，使用 [Agent Skills 规范](https://agentskills.io/specification) 和本仓库的命名、路径约定。

## 名称与元数据

- 每个技能使用 `<name>/SKILL.md`。YAML frontmatter 仅包含 `name` 和 `description`。
- `name` 与目录名完全一致，使用不超过 64 个字符的小写 kebab-case，格式为 `^[a-z0-9]+(-[a-z0-9]+)*$`。避免与已安装技能重名。
- 流程类名称优先使用动名词短语，能力或工具类可用名词短语。名称应能辨认任务，避免仅用 `utils`、`helper` 或 `common`。
- `description` 在 1024 个字符内说明能做什么及何时使用。若仅在用户明确要求相应任务时使用，在描述和正文中写出适用范围。
- 可复用技能用一个领域前缀。绑定 DevUtils 私有目录、基类、依赖配置或组件契约时用 `project-`，必要时加领域，例如 `project-gradle-dependencies`。项目功能模块用 `project-feature-*`。已有技能沿用其稳定名称。

| 类型 | 命名示例 |
| --- | --- |
| Android、UI、绑定和页面 | `android-*`、`ui-*`、`binding-*`、`screen-*` |
| 构建、发布、代码规范 | `gradle-*`、`release-*`、`code-*` |
| 架构、数据、导航、依赖注入 | `arch-*`、`data-*`、`nav-*`、`di-*` |
| 平台、质量、运行时、协作 | `platform-*`、`quality-*`、`infra-*`、`workflow-*` |

发版记录属于 `release-*`，运行时日志属于 `infra-*`。项目 UI 封装和项目 Android 资源约定可用 `project-ui-*`、`project-android-*`。

## 文件与路径

| 位置 | 用途 |
| --- | --- |
| `SKILL.md` | 写适用场景、执行顺序、核心约束及必要示例。让正文可完成常见任务，控制在 500 行以内。 |
| `references/` | 放大表、属性清单、项目路径和易变化的快照。按主题拆分并从正文链接，给快照附复核方法。 |
| `scripts/` | 放可重复执行的脚本并说明依赖。 |
| `assets/` | 放构建产出需要的模板或素材。 |

- 按实际需要创建资源目录。参考文件较多时，注明每份文件的读取场景。
- 正文仅列核心仓库相对路径，例如 `DEPS_ROOT=file/gradle` 和 `DEVSIMPLE_ROOT=lib/DevSimple`。进一步读取的文件使用相对链接。

## 索引与链接

新增、删除或重命名规则、技能或参考文件时，同步更新 [规则与技能索引](../README.md) 和相关链接。

- 索引按文件名或技能目录名字典序列出同级条目。每项链接到对应规则或 `SKILL.md`，并用一句话说明适用场景。
- 可组合 Skill 按该技能的 `SKILL.md` 正文及 `references/` 中实际引用的其他 Skill 列出。有搭配时才补上对应的 `SKILL.md` 链接，并注明适用场景。
- 在规则或技能正文中说明具体做法，并链接到相关参考文件。
- 检查技能之间、技能与参考文件之间的相对链接。文件或目录更名后，同步替换旧路径。
