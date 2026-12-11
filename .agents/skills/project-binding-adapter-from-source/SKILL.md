---
name: project-binding-adapter-from-source
description: 为 DevUtils 的 DevSimple 从 Java/Kotlin 工具方法或 View API 设计和维护 Android Data Binding 适配器，处理 XML 属性命名、重复触发、可空状态和成组参数。
---

# DevSimple BindingAdapter

1. 阅读目标源码和 [DevSimple 现有实现](references/reference.md)。候选方法须能作用于布局中当前节点，且业务参数可用绑定表达式传入。以 `View.kt` 为边界参考，`inflate`、`getActivity`、`getChildAt`、`convertViewGroup` 等由调用代码处理。
2. 选择能满足 API 的 View 接收者。适配器按控件放入 `bindingadapters/view`，合并参数类型放入同级的 `bindingadapters/attribute`。
3. XML 属性和 `@BindingAdapter` 名称一致。Kotlin 扩展及属性前缀沿用同组的现有写法。命名或改动前检索声明与布局调用，保留已有属性的兼容性。
4. 按 [Java/Kotlin 方法规范](../code-method-normalize/SKILL.md)写 KDoc，记录属性名、对应工具方法、缺省行为和必要的使用约束。返回值、异常和日志参照同控件现有实现。需要返回执行状态时，可用 `Boolean` 表达已执行或已跳过。

## 属性设计

- **重复事件**使用 `Long?`。滚动用 `qualifiesScroll()`，通用 View 命令用 `qualifiesBindingAction()`。两者都仅接受非空且大于零的值。每次触发传入变化的正值，例如时间戳或递增计数。
- **状态开关**按底层语义选择。当有设置和移除方法时，用 `Boolean?` 表达三态：`null` 保留原状态，`true` 设置，`false` 移除。只有执行操作且无撤销语义时，可沿用已有仅 `true` 执行的属性。需要重复执行时提供时间戳入口。
- **成组参数**放进可空属性对象，例如 `XYI?` 一起传入横纵偏移，`null` 时跳过。独立可缺省的参数可使用 `requireAll = false`，并为缺省值保留工具方法的语义。
