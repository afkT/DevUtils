---
name: ui-dialogx-dialog
description: >-
  在 DevUtils 中维护使用 DialogX 的对话框、菜单、加载提示、轻提示、通知及自定义弹层。
  核对目标模块现有封装，按场景选组件，复用 DevEngine 的 PopTip 和 PopNotification 入口。
---

# DialogX 弹窗与提示

先查目标模块的现有调用与依赖。业务提示、通知优先复用 DevEngine，直接使用 DialogX 时按 [项目调用和版本参考](references/reference.md) 核对 API。

| 场景 | 组件或入口 |
| --- | --- |
| 提醒、确认或输入 | `MessageDialog`、`InputDialog` |
| 等待以及成功或失败提示 | `WaitDialog`、`TipDialog` |
| 列表、底部或锚点菜单 | `MessageMenu`、`BottomMenu`、`PopMenu` |
| 底部弹层、自定义布局或全屏展示 | `BottomDialog`、`CustomDialog`、`FullScreenDialog` |
| 高亮引导 | `GuideDialog` |
| 非阻断提示或应用内通知 | DevEngine 的 `poptip_show`、`popnotification_show`，或 DialogX 的 `PopTip`、`PopNotification` |

## 配置与验证

- 页面级样式用 `build()` 配置实例后 `show()`。修改全局 `DialogX.*` 会影响其他调用点。传实际颜色值给 `@ColorInt` 参数。
- 同一 Activity 中从等待切换结果时直接调用 `TipDialog.show(...)` 更新等待实例，避免先关闭再重新打开。
- DialogX 按钮和菜单点击回调通常返回 `false` 后关闭，返回 `true` 时保持弹窗。重用或调整回调时查看具体组件实现，验证点击、取消和失败路径。
- 自定义视图使用 `OnBindView` 或 `OnBindingView` 时，按具体组件核对支持的工厂方法与回调。
