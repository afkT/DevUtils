# DevSimple BindingAdapter 参考

属性设计见 [SKILL.md](../SKILL.md)。以下入口可直接对照 DevSimple 实现。

| 场景 | 参考源码 | XML 属性 |
|---|---|---|
| 单 View 配置与通用事件 | [View.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/view/View.kt)、[BindingAdaptersExt.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/BindingAdaptersExt.kt) | `binding_view_*` |
| 滚动与布局后重试 | [ViewScroll.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/view/ViewScroll.kt)、[ViewScrollDelayed.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/view/ViewScrollDelayed.kt)、[ViewScrollDelayAssist.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/view/ViewScrollDelayAssist.kt) | `binding_scroll_*` |
| 文本与输入框 | [TextView.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/view/TextView.kt)、[EditText.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/view/EditText.kt) | `binding_tv_*`、`binding_et_*` |
| 图片引擎加载、缓存与回调 | [ImageViewLoadEngine.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/view/ImageViewLoadEngine.kt) | `binding_image_*` |
| Android 原生图片设置及异常日志 | [ImageViewLoadNative.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/view/ImageViewLoadNative.kt) | `binding_image_native_*` |
| 可见性 | [ViewVisibility.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/view/ViewVisibility.kt) | `binding_visibility`、`binding_visibleOrGone` |
| RecyclerView 绑定 | [RecyclerView.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/view/RecyclerView.kt) | 查文件内已有声明 |
| 成组参数类型 | [XYI.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/attribute/XYI.kt)、[EtAttrs.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/attribute/EtAttrs.kt)、[TVAttrs.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/attribute/TVAttrs.kt)、[ShapeAttrs.kt](../../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/attribute/ShapeAttrs.kt) | `XYI.KEEP_SCROLL` 用于绝对滚动，可让指定轴保持当前位置 |

## 布局示例

```xml
<!-- 滑到底，每次触发更新 scrollBottomTrigger -->
app:binding_scroll_event_smooth_bottom="@{viewModel.scrollBottomTrigger}"

<!-- 一次提交相对位移 XYI，空值跳过 -->
app:binding_scroll_instant_rel_xy="@{viewModel.relScroll}"

<!-- 单独开关下划线和删除线，可空值保留原效果 -->
app:binding_tv_underline="@{viewModel.showUnderline}"
app:binding_tv_strike_thru="@{viewModel.showStrikeThru}"
```

下划线或删除线开启时，分别读取可选的 `binding_tv_underline_anti_alias` 或 `binding_tv_strike_thru_anti_alias`，默认 `true`。关闭时调用各自的 `TextViewUtils.remove*` 方法。
