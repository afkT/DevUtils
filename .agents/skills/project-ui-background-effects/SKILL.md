---
name: project-ui-background-effects
description: >-
  在 DevUtils Android 布局中选择或维护 DevWidget Round 与 ShadowLayout。
  适用于纯色圆角、描边、圆形头像、阴影、渐变、交互状态背景、虚线和子 View 圆角裁剪。
---

# DevUtils 布局背景与圆角

先检查目标布局、已有样式和模块依赖，再选择要复用的实现。维护已有控件时，沿用当前组件与属性前缀。

| 需求 | 选型 |
| --- | --- |
| 纯色圆角背景、描边或胶囊外框 | 模块已有 DevWidget 时用同类 `Round*` 控件，或给现有 View 设置 `RoundDrawable`。 |
| 圆形头像 | 用 `RoundImageView`，默认按 `CENTER_CROP` 缩放。 |
| 阴影、渐变、按压或选中态、ripple、虚线或任意子 View 的圆角裁剪 | 模块已有 ShadowLayout 时，按既有布局或 ViewTheme 样式复用其容器和 `app:hl_*` 属性。 |
| 目标模块没有现成组件，或需要通用 Android 状态资源 | 按 [Android XML 资源](../android-xml-resource/SKILL.md) 维护 drawable 或 ColorStateList。引入新依赖时按 [Gradle 依赖管理](../project-gradle-dependencies/SKILL.md) 更新集中配置。 |

由 `RoundDrawable` 管理纯色背景时，避免再设置 `android:background`。需要位图或渐变时，选择能保留该背景的控件。裁剪列表项时，核对 ShadowLayout 是否拦截列表项的点击。

- [DevWidget Round 参考](references/devwidget-round.md) 涵盖圆角优先级、XML 属性和代码 API。
- [ShadowLayout 参考](references/shadowlayout.md) 涵盖状态背景、渐变、虚线、裁剪和点击行为。
