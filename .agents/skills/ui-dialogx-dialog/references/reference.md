# DialogX 项目入口与 API 核对

## 项目依赖与调用

- [集中依赖声明](../../../../file/gradle/config_libs.gradle)的 `deps_lib.common_widget.dialogX` 是版本来源。[DevEngine 构建配置](../../../../lib/DevEngine/build.gradle)通过 `api` 引入核心模块，默认使用 Material 样式。新增主题包或升级版本时，查阅 [Gradle 依赖管理](../../project-gradle-dependencies/SKILL.md)。
- [DevEngine PopTip](../../../../lib/DevEngine/src/main/java/dev/engine/core/poptip/engine_dialogx_poptip.kt) 和 [DevEngine PopNotification](../../../../lib/DevEngine/src/main/java/dev/engine/core/popnotification/engine_dialogx_popnotification.kt) 将应用调用映射到 DialogX。
- [轻提示示例](../../../../application/DevUtilsApp/src/main/java/afkt/project/features/dev_engine/PopTipFragment.kt) 和 [通知示例](../../../../application/DevUtilsApp/src/main/java/afkt/project/features/dev_engine/PopNotificationFragment.kt) 分别通过 `poptip_show` 与 `popnotification_show` 调用现有封装。需要动接口、默认实现或初始化时另读 [DevEngine 实现](../../project-devengine-implementation/SKILL.md)。
- [环境切换模块](../../../../application/DevEnvironmentUse/src/main/java/afkt/environment/use/MainViewModel.kt)有直接调用 `InputDialog` 的示例。

## 按依赖版本核对 API

在 [DialogX 上游仓库](https://github.com/kongzue/DialogX) 选择与 Gradle 坐标匹配的发布标签，再在 `DialogX/src/main/java/com/kongzue/dialogx/` 查看需要的文件。

| 要核对的内容 | 对应源码 |
| --- | --- |
| 初始化、全局主题、明暗模式与默认值 | `DialogX.java` 和 `interfaces/BaseDialog.java` |
| 工厂重载、链式配置、选中状态、返回键与点击处理 | `dialogs/<组件名>.java` |
| 回调、自定义 View 或 ViewBinding | `interfaces/` 和对应组件的绑定方法 |
| 文本、输入和菜单分隔线 | `util/TextInfo.java`、`util/InputInfo.java`、`util/ItemDivider.java` |
| 主题的现有版本、构件名与配置方式 | 该标签的 README 和对应主题子模块 |
