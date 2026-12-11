---
name: release-changelog-update
description: >-
  按 DevUtils 各库现有 CHANGELOG.md 版式，根据 Git 提交和当前发版配置整理变更记录。
  仅在用户明确要求更新 CHANGELOG、发版说明或同步模块变更记录时使用。
---

# 更新 DevUtils 发版记录

## 确定库、版本与范围

1. 先读目标 `CHANGELOG.md` 顶部两个或三个版本块，确认版式、标签和上一版日期。多个模块共用日志时，按日志所在库根收集所有子模块的提交，例如 `lib/Environment/` 或 `lib/HttpCapture/`。
2. 使用用户指定的发布版本，或从目标库 `build.gradle` 找到发布使用的 `versionName` 或 `version`。通过 [versions.gradle](../../../file/gradle/versions.gradle) 解析对应变量。Sonatype 的 Android 和 Java 发布分别取模块的 Android 版本名和 Gradle 项目版本，见 [发布配置](../../../file/gradle/upload/sonatype/sonatypeConfig.gradle)。按实际发布值保留版本后缀，各库分别核对。
3. 从能对应上一版的发布标签或发布提交之后收集到 `HEAD`。找不到明确的提交边界时，以旧版本块的日期为起点，核查同日提交及是否已被旧版本收录。命令的 `release_commit` 和 `module_path` 使用已确认的提交和库根路径。

```bash
git log --format='%h%n%B' "${release_commit}..HEAD" -- "$module_path"
```

读取完整的提交标题与正文。需要确认代码行为时查看实际差异。合并提交若有子提交未涵盖的说明，保留该事实并去重。

## 写入新版本块

- 沿用文件的 `Change Log` 标题、`Version` 行、分隔线与条目前缀。把新版本放在已有历史之前，日期采用用户指定的发版日或本次编写日期。
- 按用户能观察到的变更归纳，一条写一件事。同一问题反复修正、合并或拣选时按最终结果归并。标签沿用该库或仓库已有写法，例如 `[Fix]`、`[Add]` 或 `[Chore]`。
- 只有依赖同步变化时，可沿用该库的同步升级条目。没有可记录的提交时如实说明。若用户仍要求记录发版，只写有依据的版本、日期和实际变化。
