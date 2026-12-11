---
name: android-xml-resource
description: >-
  维护 DevUtils 的 Android XML 资源命名、状态资源和尺寸引用。用于新增或重命名布局、图标、
  drawable、颜色和 values，整理布局 ID、selector、ColorStateList、shape、ripple 或 layer-list，
  或将 XML、Java、Kotlin 中的 dp/sp 替换为现有尺寸资源。
---

# Android XML 资源与尺寸引用

## 先定位和复用

- 从目标模块的构建配置确认生效的资源目录及依赖。DevUtilsApp 的 `src/main/res` 和 `src/main/res-features` 属于同一资源集合，新增时检查同类型、同限定符下的重名。
- 新建背景前检查[背景与边缘效果](../project-ui-background-effects/SKILL.md)中的现有组件。文本或控件状态色优先复用 [ViewStateList BindingAdapter](../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/view/ViewStateList.kt) 或已有 ColorStateList，DevSimple 控件样式查 [ViewTheme 样式匹配](../ui-devsimple-viewtheme/SKILL.md)。

## 命名和状态资源

- 文件资源使用小写字母、数字和下划线，放入 `layout/`、`drawable/`、`mipmap/`、`color/`、`values/` 等 Android 预定义类型目录。限定符以连字符追加，按 Android 要求排序，目录保持平级。
- 文件名和普通 `values` 条目用 `snake_case`，按用途加前缀。布局 ID 保持目标文件的命名方式并体现用途。Style 和 theme 沿用 `AppTheme.Launcher`、`ViewTheme.TextView` 等 PascalCase 分层。具体前缀和实例见[资源命名参考](references/reference.md)。
- 通用背景、描边和状态色按真实色值等参数编码，图标选择器按功能命名。细节见 [drawable 命名](references/reference.md#drawable-命名两族)。
- 新建或重写状态资源时，将全部状态集中在同一个 selector 或 ColorStateList，具体状态在前，无状态的默认项在最后。背景 selector 在各 `<item>` 内联 `<shape>`，图标项使用现有 `@drawable` 或 `@mipmap`。范例见[状态资源示例](references/reference.md#状态资源示例)。

## 尺寸资源

1. 核对目标模块及其依赖中的 `<dimen>` 定义，确认值和单位完全一致。DevUtilsApp 的常用尺寸见 [unified.xml](../../../application/DevUtilsApp/src/main/res/values/unified.xml)。
2. 沿用 `dp_`、`sp_` 命名，整数省略小数位，非整数用下划线表示小数点。现有 `12.5dp` 和 `12.5sp` 分别对应 `dp_12_5` 和 `sp_12_5`。
3. XML 只替换属性值，例如 `android:padding="@dimen/dp_12_5"`。保留原有命名空间，资源名后省略单位。
4. Java/Kotlin 按参数语义取值。资源 ID 用 `R.dimen.dp_12_5`，像素值按现有代码选择 `getDimension` 或对应的像素读取方法，保留原有取整语义。
5. 负值、表达式或找不到合适命名时，先核对已有等值资源。找不到精确匹配则保留原值，或按任务需求新增定义。
