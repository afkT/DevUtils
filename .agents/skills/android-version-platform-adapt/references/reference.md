# Android 版本平台适配参考

配合 [Android 版本平台适配](../SKILL.md) 使用。

## 官方页面与深页扫描

从 [Android 版本页](https://developer.android.com/about/versions) 进入目标版本。下列是常见子路径，具体页面按目标版本首页及正文中的链接确认。

| 子路径 | 查阅内容 |
|---|---|
| `behavior-changes-all`、`behavior-changes-<版本>` | 所有应用、达到目标 SDK 的应用 |
| `changes/<专题>`、`features`、`features/<专题>` | 行为变更细节、新功能与 API |
| `changes/non-sdk-<版本>`、`reference/compat-framework-changes` | 非 SDK 接口限制、兼容性变更与测试开关 |
| `migration`、`setup-sdk`、`release-notes` | 迁移与测试、SDK 设置、发行说明 |

从版本首页、行为变更、功能和迁移页收集目标版本专题链接。将相对链接展开，去掉语言参数与页内锚点后按路径去重。若新功能页提供 API 差异报告，可用于补查。涉及指定的季度平台版本（QPR）时，使用对应 QPR 文档。

## 仓库落点

先在 [DevApp](../../../../lib/DevApp/) 搜索 API 名、权限名或行为变更关键词，再沿调用方确认是否需要调整其他模块。按现有包结构优先复用或扩展已有工具类。

- [VersionUtils.java](../../../../lib/DevApp/src/main/java/dev/utils/app/VersionUtils.java) 提供设备版本和应用目标 SDK 的判断方法。
- [ScreenUtils.java](../../../../lib/DevApp/src/main/java/dev/utils/app/ScreenUtils.java) 的 `isActivityPortraitLandscapeIgnoredOnLargeScreen` 同时检查设备版本、目标 SDK 和最小屏幕宽度。
- [ContactPickerUtils.java](../../../../lib/DevApp/src/main/java/dev/utils/app/ContactPickerUtils.java) 展示新平台 API 的可用性判断与调用方式。
