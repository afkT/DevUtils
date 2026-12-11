---
name: ui-devsimple-viewtheme
description: >-
  为 DevUtils 布局 XML 选择 DevSimple 的 ViewTheme 样式，适用于新增控件、整理布局或迁移旧样式。
  按本地资源确认类名、默认样式与变体，保留现有布局和主题行为。
---

# DevSimple ViewTheme

确认目标模块可引用 DevSimple，再从 [本地 values](../../../lib/DevSimple/src/main/res/values) 查样式定义。已有 `style` 或 `android:theme` 的控件按现有配置处理，用户明确要求时再替换。

1. `ImageView` 和 `AppCompatImageView` 默认用 `@style/ViewTheme.ImageView.FIT_XY`，`ViewPager2` 用 `@style/ViewTheme.ViewPager`。
2. 其他控件先查 `ViewTheme.<简单类名>`，没有时取有样式定义的语义父类。例如 `AppCompatEditText` 用 `ViewTheme.EditText`，`MaterialButton` 用 `ViewTheme.Button`。
3. 开关、复选框、单选框等 `CompoundButton` 控件无专用样式时用 `ViewTheme.View`。其他控件找不到合适的样式族时也用此样式。

将 `style` 放在标签属性前列。补样式后核对宽高、对齐和图片缩放，尤其是原布局依赖的显式属性与样式默认值。查资源名、变体和实际布局示例时读 [参考](references/reference.md)。
