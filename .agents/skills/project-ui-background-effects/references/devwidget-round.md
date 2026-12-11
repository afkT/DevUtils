# DevWidget Round 参考

控件实现和属性以 [lib/DevWidget](../../../../lib/DevWidget/README.md)、[round 源码](../../../../lib/DevWidget/src/main/java/dev/widget/ui/round) 与 [attrs.xml](../../../../lib/DevWidget/src/main/res/values/attrs.xml) 为准。工作区缺少该模块时，在 [上游仓库](https://github.com/afkT/DevUtils) 查看依赖版本对应的 `lib/DevWidget`。

## 控件与属性

| 用途 | 实现 |
| --- | --- |
| 对应布局容器 | `RoundFrameLayout`、`RoundLinearLayout`、`RoundConstraintLayout`、`RoundRelativeLayout` |
| 纯色圆角文字或按钮 | `RoundTextView`、`RoundButton` |
| 圆形头像及边框 | `RoundImageView` |
| 保留现有 View 类型，代码设置背景 | `RoundDrawable` |

RoundDrawable 系列读取 `R.styleable.DevWidget` 中的这些属性。

| 属性 | 作用 |
| --- | --- |
| `app:dev_backgroundColor` | 纯色填充，支持 `ColorStateList`。 |
| `app:dev_borderWidth`、`app:dev_borderColor` | 描边宽度和颜色。宽度为零时无描边。 |
| `app:dev_radius` | 统一半径。 |
| `app:dev_radiusLeftTop`、`app:dev_radiusRightTop`、`app:dev_radiusLeftBottom`、`app:dev_radiusRightBottom` | 任一角为正值时按四角分别绘制。 |
| `app:dev_isRadiusAdjustBounds` | XML 胶囊样式中显式启用，圆角为短边的一半。正值的统一或独立半径会关闭自动半径。 |

`RoundImageView` 默认以圆形和 `CENTER_CROP` 显示，另有 `dev_borderWidth`、`dev_borderColor`、`dev_borderOverlay` 和 `dev_circleBackgroundColor`。需要矩形图片的四角裁剪时，选择支持该形状的控件。

## 代码与示例

- `RoundDrawable.fromAttributeSet(context, attrs, defStyleAttr, defStyleRes)` 用布局的同一套属性生成背景。
- `RoundDrawable.setBackgroundKeepingPadding(view, drawable)` 设置背景并保留 padding。
- 代码配置颜色和描边时，查看 `setBgData`、`setStrokeData` 和 `setStrokeColors` 的签名。

[DevUtilsApp 底部弹层布局](../../../../application/DevUtilsApp/src/main/res-features/layout/dialog_material_bottom_sheet.xml) 使用不同的顶部圆角。[购物车红点布局](../../../../application/DevUtilsApp/src/main/res-features/layout/include_shop_cart_red_dot_view.xml) 展示标签和纯色圆角组合。
