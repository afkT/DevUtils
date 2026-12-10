
## 发布顺序及依赖情况

```
- DevApp                                   | Android 工具类库
   - DevAssist                             | 快捷功能辅助类与 Engine 兼容框架
      - DevEngine                          | 第三方库解耦与替换 ( 支持同类 Engine 混合使用 )
         - DevSimple                       | Android 敏捷开发基础封装
   - DevBase                               | Activity 和 Fragment 基类 ( MVP, MVVM )
   - DevHttpCapture                        | OkHttp 抓包与可视化组件
      - DevHttpCaptureCompiler             | Debug 抓包可视化
      - DevHttpCaptureCompilerRelease      | Release 占位实现
   - DevHttpManager                        | OkHttp 管理 ( Retrofit 多 BaseUrl 切换, 请求进度监听 )
   - DevWidget                             | Android 自定义 View 组件
   - DevDeprecated                         | 集中存放 Dev 系列已弃用代码
- DevRetrofit                              | Retrofit 与 Kotlin 协程封装
- DevEnvironmentBase                       | 注解类、实体类、监听事件等通用基础
   - DevEnvironment                        | Android 环境配置切换
   - DevEnvironmentCompiler                | Debug ( 打包 / 编译 ) 生成实现代码
   - DevEnvironmentCompilerRelease         | Release ( 打包 / 编译 ) 生成实现代码
- DevJava                                  | Java 工具类库 ( 不依赖 Android API )
```