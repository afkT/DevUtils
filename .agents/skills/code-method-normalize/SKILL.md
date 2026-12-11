---
name: code-method-normalize
description: 统一 DevUtils 新增或改写的 Java/Kotlin 方法风格，包括 Java 形参 final、JavaDoc 与 KDoc、布尔返回值、备注和异常处理。用于实现或整理工具方法及其注释。
---

# Java / Kotlin 方法规范

## 签名与实现

- Java 普通方法的形参加 `final`。抽象声明、接口默认方法和带 `@Override` 的实现省略 `final`，Kotlin 沿用语言惯例。
- 新工具方法有链式使用需求时，可返回处理后的对象或原入参，例如 `TextViewUtils.setUnderlineText`。纯副作用方法可返回 `void` / `Unit`。改写已有方法时保留调用方依赖的签名、返回值和异常契约。
- 工具方法对可恢复的异常沿用同模块的捕获和日志写法，返回与约定一致的安全值，例如 `false`、`null` 或原入参，避免异常传到主线程造成崩溃。

## 注释写法

- 摘要用一句纯文本说明方法用途，必要时带上适用版本。API 引用、用途限制和其他补充放到摘要后的 `<pre>` 块。
- 方法既有形参又有非 `void` / `Unit` 的返回值时，为每个形参写 `@param`，并写 `@return`。仅有副作用时可以省略 `@return`。
- 布尔返回值写清 `true`、`false` 各自的条件。新注释沿用项目的中文写法，表意清楚的现有英文说明可保留。

| 位置 | JavaDoc | KDoc |
|---|---|---|
| 备注中的代码 | `{@code setId(id)}` | Markdown 反引号包裹代码 |
| 类型或符号引用 | `{@link View}`、`{@link View#setId(int)}` | `[View]`、`[View.setId]` |
| `@param` | 可用 `@param view {@link View}` | 只写参数语义，类型以签名为准。例如 `@param xy 相对位移，可为 null` |
| 布尔 `@return` | `@return {@code true} 设置成功，{@code false} 跳过` | `` @return `true` 已执行，`false` 跳过 `` |

参考 [ViewUtils.java](../../../lib/DevApp/src/main/java/dev/utils/app/ViewUtils.java) 的 `setId` 和 [ViewScroll.kt](../../../lib/DevSimple/src/main/java/dev/simple/bindingadapters/view/ViewScroll.kt) 的 `bindingScrollInstantRelDxDy`。
