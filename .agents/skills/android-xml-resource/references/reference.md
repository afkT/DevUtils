# Android XML 资源命名参考

配合[资源与尺寸引用](../SKILL.md)使用。资源前缀遵循目标模块的现行命名。

## 布局与 ID

| 用途 | 常见前缀 |
|---|---|
| Activity、Fragment、Dialog | `activity_`、`fragment_`、`dialog_` |
| 列表项、自定义 View、复用局部布局 | `item_` 或 `adapter_item_`、`view_`、`include_` 或 `partial_` |

DevUtilsApp 的 [fragment_ui_effect_flexbox.xml](../../../../application/DevUtilsApp/src/main/res-features/layout/fragment_ui_effect_flexbox.xml)、[adapter_item_shop_cart_anim.xml](../../../../application/DevUtilsApp/src/main/res-features/layout/adapter_item_shop_cart_anim.xml) 和 [include_shop_cart_red_dot_view.xml](../../../../application/DevUtilsApp/src/main/res-features/layout/include_shop_cart_red_dot_view.xml) 分别体现页面、列表项与局部布局的命名。功能较多时加上业务域以区分同类资源。每个布局的 ID 应当唯一且语义清楚，沿用所在文件的 `vid_` 或 `tv_`、`btn_` 等前缀。

## drawable 命名两族

**图标与模块状态**按用途命名。使用现有的 `icon_`、`ic_`、`btn_`、`divider_` 等前缀，状态选择器沿用目标功能下的 `selector` 命名，例如 [sku_selector_reduce_icon.xml](../../../../application/DevUtilsApp/src/main/res-features/drawable/sku_selector_reduce_icon.xml)。

**通用背景、描边与文本色**可把颜色、圆角和描边放入名称。

```text
bg_<color1>[_<color2>][_<alphaPercent>][_r<radius>][_border[_<borderColor>]][_w<width>]_<suffix>
border_<strokeColor>[_<alphaPercent>]_r<radius>[_w<width>]
text_color_<color1>_<color2>[_<colorN>]_selector
```

| 字段 | 约定 |
|---|---|
| 颜色 | 6 位小写 hex，短别名用真实色值，如 `@color/color_33` 写作 `333333` |
| 状态颜色顺序 | 文件名先写默认色，再写激活色 |
| 透明度 | 数字表示不透明度百分比，`_40` 为 40% 不透明 |
| 圆角与描边 | `r2_5` 为 2.5dp，`border` 表示有描边，可带色值，`w1` 为 1dp 线宽 |
| 后缀 | `selector` 表示多状态，`shape` 表示单一形状，`gradient` 表示渐变 |

现有资源也可直接复用，如 [shape_bg_white_r10.xml](../../../../application/DevUtilsApp/src/main/res-features/drawable/shape_bg_white_r10.xml)。

## 状态资源示例

- [text_color_333333_ffffff_selector.xml](../../../../application/DevUtilsApp/src/main/res-features/color/text_color_333333_ffffff_selector.xml) 用 `android:color` 定义文本状态色，默认色为 `@color/color_33`。
- [shape_flashlight_selector.xml](../../../../application/DevUtilsApp/src/main/res-features/drawable/shape_flashlight_selector.xml) 用 `android:drawable` 在已有图标间切换。
- 简单背景可写成 `bg_ffffff_333333_r5_selector.xml`，用内联 shape 定义状态。

```xml
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <shape>
            <corners android:radius="@dimen/dp_5" />
            <solid android:color="@color/color_33" />
        </shape>
    </item>
    <item>
        <shape>
            <corners android:radius="@dimen/dp_5" />
            <solid android:color="@color/white" />
        </shape>
    </item>
</selector>
```

## values 命名

- 文案按用途使用 `title_`、`label_`、`hint_`、`msg_`、`error_` 等前缀，同一语义复用已有键。
- 调色板用 `color_<hex6>`，带透明度时加 `_<alphaPercent>`，例如 `color_000000_40` 对应 `#66000000`。已有语义色或公共色优先复用。
- [尺寸资源](../SKILL.md#尺寸资源)说明命名、可见性和等值转换。
- 按资源职责选择已有的 values 文件。App 主题见 [resources.xml](../../../../application/DevUtilsApp/src/main/res/values/resources.xml)，DevSimple 控件样式见 [DevSimple 的 values 目录](../../../../lib/DevSimple/src/main/res/values/)。

## 配置限定符顺序

按 [Android 配置限定符文档](https://developer.android.com/guide/topics/resources/providing-resources) 的优先顺序排列，同类限定符在同一目录名中只出现一次。例如 `values-zh-rCN`、`layout-sw600dp-land`、`drawable-night-xxhdpi`。
