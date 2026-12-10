# About

该目录主要存储 DevUtils project 全部 lib module，封装快捷使用的工具类及 API 方法调用，隐藏内部逻辑判断对外提供便捷辅助类、统一回调类、Bean、Event 以及
Engine 兼容框架等

## 项目目录结构（ 全部已迁移至 Maven Central ）

```
- lib                                            | 根目录
   - DevApp                                      | Android 工具类库
   - DevAssist                                   | 快捷功能辅助类与 Engine 兼容框架
   - DevBase                                     | Activity 和 Fragment 基类 ( MVP, MVVM )
   - DevEngine                                   | 第三方库解耦与替换 ( 支持同类 Engine 混合使用 )
   - DevSimple                                   | Android 敏捷开发基础封装
   - DevWidget                                   | Android 自定义 View 组件
   - DevDeprecated                               | 集中存放 Dev 系列已弃用代码
   - Environment                                 | Android 环境配置切换与代码生成
      - DevEnvironment                           | Android 环境配置切换界面
      - DevEnvironmentBase                       | 注解类、实体类、监听事件等通用基础
      - DevEnvironmentCompiler                   | Debug ( 打包 / 编译 ) 生成实现代码
      - DevEnvironmentCompilerRelease            | Release ( 打包 / 编译 ) 生成实现代码
   - HttpCapture                                 | OkHttp 抓包与可视化组件
      - DevHttpCapture                           | OkHttp 抓包功能
      - DevHttpCaptureCompiler                   | Debug 抓包可视化
      - DevHttpCaptureCompilerRelease            | Release 占位实现
   - HttpRequest                                 | Android 网络请求库
      - DevRetrofit                              | Retrofit 与 Kotlin 协程封装
      - DevHttpManager                           | OkHttp 管理 ( Retrofit 多 BaseUrl 切换, 请求进度监听 )
   - DevJava                                     | Java 工具类库 ( 不依赖 Android API )
```


## Dev 系列开发库全部 Lib Gradle

```gradle

// DevApp - Android 工具类库
implementation 'io.github.afkt:DevAppX:2.5.3'

// DevAssist - 快捷功能辅助类与 Engine 兼容框架
implementation 'io.github.afkt:DevAssist:1.4.7'

// DevBase - Activity 和 Fragment 基类 ( MVP, MVVM )
implementation 'io.github.afkt:DevBase:1.2.3'

// DevEngine - 第三方库解耦与替换 ( 支持同类 Engine 混合使用 )
implementation 'io.github.afkt:DevEngine:1.1.9'

// DevSimple - Android 敏捷开发基础封装
implementation 'io.github.afkt:DevSimple:1.0.8'

// DevWidget - Android 自定义 View 组件
implementation 'io.github.afkt:DevWidgetX:1.2.8'

// DevRetrofit - Retrofit 与 Kotlin 协程封装
implementation 'io.github.afkt:DevRetrofit:1.1.0'

// DevHttpManager - OkHttp 管理 ( Retrofit 多 BaseUrl 切换, 请求进度监听 )
implementation 'io.github.afkt:DevHttpManager:1.1.1'

// DevHttpCapture - OkHttp 抓包与可视化组件
implementation 'io.github.afkt:DevHttpCapture:1.2.2'

// DevHttpCaptureCompiler - Debug 抓包可视化
debugImplementation 'io.github.afkt:DevHttpCaptureCompiler:1.2.2'
// DevHttpCaptureCompilerRelease - Release 占位实现
releaseImplementation 'io.github.afkt:DevHttpCaptureCompilerRelease:1.2.2'

// DevEnvironment - Android 环境配置切换
implementation 'io.github.afkt:DevEnvironment:1.2.0'
debugAnnotationProcessor 'io.github.afkt:DevEnvironmentCompiler:1.2.0' // kaptDebug
releaseAnnotationProcessor 'io.github.afkt:DevEnvironmentCompilerRelease:1.2.0' // kaptRelease
//annotationProcessor 'io.github.afkt:DevEnvironmentCompiler:1.2.0' // kapt

// DevDeprecated - 集中存放 Dev 系列已弃用代码
implementation 'io.github.afkt:DevDeprecated:1.0.3'

// DevJava - Java 工具类库 ( 不依赖 Android API )
implementation 'io.github.afkt:DevJava:1.5.6'
```