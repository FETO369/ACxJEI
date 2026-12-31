# 贡献指南

感谢你愿意改进 ACxJEI。提交变更前，请先阅读[架构文档](docs/architecture.md)中的边界，尤其是 AnvilCraft 私有字段依赖和“只同步文本”的设计目标。

## 开发环境

- JDK 21，供 Gradle 工具链编译 Java 21 目标的模组；运行游戏时应使用对应 NeoForge 版本支持的 JDK。
- 首次构建需要网络下载 Gradle wrapper、JEI API 和 NeoForge 的 ModDevGradle 依赖。
- 运行 `powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/fetch-anvilcraft.ps1` 或 `sh scripts/fetch-anvilcraft.sh` 获取只用于编译的 AnvilCraft 1.6.0 官方 JAR。它位于 `libs/`，已被 `.gitignore` 排除，请勿强制加入提交。

## 修改与验证

```powershell
.\gradlew.bat clean build
```

修改同步器或 Mixin 后，至少按[测试清单](docs/testing.md)验证双向输入、清空、打开/关闭优先级、长文本与预览界面。新增兼容版本时，同步更新 [neoforge.mods.toml](src/main/resources/META-INF/neoforge.mods.toml) 和 README 的版本说明，并在 PR 中写明实际运行过的环境。

请勿在仓库中提交：

- 游戏 `run/`、存档、日志、崩溃报告、模组缓存或构建产物；
- AnvilCraft、JEI 或其他第三方模组的二进制文件；
- 玩家的账号信息、服务器地址、令牌、Cookie、私钥等敏感内容；
- 与本模组无关的测试整合包。

若改动涉及兼容范围、资源或用户可见行为，请同步更新相关文档。提交信息建议使用 Conventional Commits，例如 `fix: preserve long JEI searches` 或 `docs: describe sync lifecycle`。除非维护者明确要求，不要在 PR 中重写或强推他人的分支。

## 报告问题

请提供版本、复现步骤和清理过隐私信息的日志片段。安全问题请不要公开粘贴利用细节或令牌，先通过仓库维护者的 GitHub 联系方式私下沟通。
