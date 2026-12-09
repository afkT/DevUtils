# Gradle Wrapper 下载失败时切换阿里云镜像

Wrapper 下载 Gradle 失败时，打开 [wrapper/gradle-wrapper.properties](./wrapper/gradle-wrapper.properties)，找到 `distributionUrl`。确认当前 Gradle 版本和包类型后，将这一行从官方地址换成对应的阿里云镜像地址。

`build.gradle` 中的 Maven 仓库配置不会改变 Wrapper 的下载地址。

## Gradle 9.9.3

**官方地址**

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-9.9.3-bin.zip
```

**阿里云镜像地址**

```properties
distributionUrl=https\://mirrors.aliyun.com/gradle/distributions/v9.9.3/gradle-9.9.3-bin.zip
```

[查看 9.9.3 阿里云镜像目录][aliyun-9.9.3]

## Gradle 9.7.1

**官方地址**

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-9.7.1-bin.zip
```

**阿里云镜像地址**

```properties
distributionUrl=https\://mirrors.aliyun.com/gradle/distributions/v9.7.1/gradle-9.7.1-bin.zip
```

[查看 9.7.1 阿里云镜像目录][aliyun-9.7.1]

两种地址指向相同的 Gradle 版本和包类型。除了域名不同，阿里云地址还在 `distributions/` 后多了一层 `v<版本号>/` 目录。

要查找其他版本，打开 [阿里云 Gradle 镜像目录][aliyun-gradle]，进入对应的 `v<版本号>/` 目录查看可下载的 ZIP。

Wrapper 需要手动切换地址，请只保留一行 `distributionUrl`。替换后重新同步项目或运行构建，Wrapper 会从新地址下载。

运行 `:wrapper --gradle-version` 后，请检查 `distributionUrl`。本项目未单独配置镜像地址，Wrapper 会将它重新生成为官方地址。

[aliyun-gradle]: https://mirrors.aliyun.com/gradle/distributions/
[aliyun-9.9.3]: https://mirrors.aliyun.com/gradle/distributions/v9.9.3/
[aliyun-9.7.1]: https://mirrors.aliyun.com/gradle/distributions/v9.7.1/
