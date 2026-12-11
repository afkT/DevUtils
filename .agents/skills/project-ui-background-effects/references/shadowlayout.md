# ShadowLayout 参考

先在 [集中坐标](../../../../file/gradle/config_libs.gradle) 查 `deps_lib.common_widget.shadowLayout` 的版本，再确认目标模块是否通过 [deps_project.gradle](../../../../file/deps/deps_project.gradle) 或自身声明引入。需要修改依赖时按 [Gradle 依赖管理](../../project-gradle-dependencies/SKILL.md)。

在 [上游仓库](https://github.com/lihangleo2/ShadowLayout) 切到与 `com.github.lihangleo2:ShadowLayout:<version>` 匹配的发布标签。API 和属性分别查看该标签下的 `shadowLibrary/src/main/java/com/lihang/ShadowLayout.java` 与 `shadowLibrary/src/main/res/values/attrs.xml`。

## 常见用法

| 效果 | 属性或 API |
| --- | --- |
| 阴影 | `hl_shadowColor`、`hl_shadowLimit`、`hl_shadowOffsetX/Y`、各边隐藏属性。仅需其他背景效果时用 `hl_shadowHidden` 关闭阴影。 |
| 圆角或子 View 裁剪 | `hl_cornerRadius` 或四个 `hl_cornerRadius_*`。仅裁剪时可用透明的 `hl_layoutBackground`。 |
| 按压、选中或水波纹 | 选用 `hl_shapeMode` 的 `pressed`、`selected` 或 `ripple`。交互态背景或描边用对应 `*_true` 属性，保留常态值。两种背景须同为颜色或同为 drawable，水波纹要求两种背景都提供颜色值。 |
| 渐变 | `hl_startColor`、`hl_endColor`、可选 `hl_centerColor` 和 `hl_angle`。启用渐变时由渐变色决定填充。`hl_angle` 和 `setGradientColor` 的角度均须为 45 度的倍数。 |
| 虚线 | 独立使用 `hl_shapeMode="dashLine"`，配齐 `hl_strokeColor`、`hl_stroke_dashWidth` 和 `hl_stroke_dashGap`。宽大于高为横向，其他情况为纵向。 |

XML 描边宽度的属性名是 `hl_strokeWith`，Java setter 是 `setStrokeWidth`。`setLayoutBackground` 在库内的 `isClickable` 为 `false` 时直接返回。仅用作裁剪容器时，核对 `app:clickable` 是否影响子 View 或列表项接收点击。

## 项目示例

- [标题栏](../../../../application/DevUtilsApp/src/main/res-features/layout/base_title_bar.xml) 包裹现有 TitleBar，使用起止色与角度定义渐变。
- [ViewTheme 样式](../../../../lib/DevSimple/src/main/res/values/shadow_layout_styles.xml) 包含 ShadowLayout 样式族。需要匹配控件默认样式时查阅 [DevSimple ViewTheme](../../ui-devsimple-viewtheme/SKILL.md)。
