# ViewTheme 资源查找

XML 定义以 [DevSimple values](../../../../lib/DevSimple/src/main/res/values) 为准。工作区缺少该模块时，从目标模块的 Gradle 依赖版本定位对应发布源码。以下命令在仓库根目录运行。

```sh
values=lib/DevSimple/src/main/res/values
rg -n -g '*.xml' -- '<style name="ViewTheme\.[^."]+"' "$values"
rg -n -F -g '*.xml' -- 'name="ViewTheme.ImageView.FIT_XY"' "$values"
```

第一条列出各样式族的根定义，第二条定位一个准确的资源名。选中样式后，读对应的 `<item>` 和父样式，确认会应用哪些属性。

| 用途 | 源码示例 |
| --- | --- |
| 宽高与对齐变体 | [TextView 样式](../../../../lib/DevSimple/src/main/res/values/text_view_styles.xml) 中的 `.Match`、`.Match.Width`、`.Match.Height` 和 `.Gravity.Layout.CENTER`。同一后缀在各样式族中按实际声明使用。 |
| 图片缩放 | [ImageView 样式](../../../../lib/DevSimple/src/main/res/values/image_view_styles.xml) 定义 `.FIT_XY`、`.CENTER_CROP` 等模式。[图片页面布局](../../../../application/DevUtilsApp/src/main/res-features/layout/fragment_dev_engine_image.xml) 使用 `.FIT_XY` 并显式指定尺寸。 |
| 分隔线和内外边距 | [Divider 样式](../../../../lib/DevSimple/src/main/res/values/divider_styles.xml) 和[内外边距样式](../../../../lib/DevSimple/src/main/res/values/padding_margin_styles.xml)。按对应的方向和所需尺寸选取实际资源。 |
| 通用尺寸 | [ViewTheme.View](../../../../lib/DevSimple/src/main/res/values/styles.xml) 默认宽 `match_parent`、高 `wrap_content`。按父容器要求保留或补齐显式尺寸。 |
