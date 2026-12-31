# ACxJEI

一个用于 Minecraft **1.21.1 / NeoForge** 的轻量客户端模组：把 **AnvilCraft** 仓储界面的搜索栏与 **Just Enough Items（JEI）** 的搜索栏连接起来，输入任意一边，另一边立即同步。

> 简单来说就是和AE一样双向同步搜索，完全是AI完成的，应该后续不会更新了

## 界面预览

![AnvilCraft 板条箱搜索框中的 561561 已同步到 JEI 搜索框](docs/images/search-sync-demo.png)

图中在 AnvilCraft 板条箱搜索框输入的 `561561` 已同步到 JEI 搜索框（右下角）。

## 功能

- **双向同步**：在 AnvilCraft 仓储搜索框中输入、删除、粘贴、清空，或使用输入法提交文本，JEI 搜索框随之更新；反向操作同理。
- **打开即以 JEI 为准**：如果打开仓储界面前 JEI 中已有查询，该查询会写入 AnvilCraft 搜索框，并驱动原有的筛选、排序和服务端请求。
- **关闭即停止**：关闭仓储界面后，再改 JEI 搜索不会改写你的仓储搜索设置；下次打开时重新以 JEI 为准。
- **适配长查询**：AnvilCraft 搜索框默认限制 32 个字符，JEI 为 128；仓储界面打开期间会临时放宽 AnvilCraft 搜索框的上限，避免同步时被截断。
- **没有额外前置库**：JEI 联动通过公开的 `IIngredientFilter` API 接入，本模组不包含 AnvilCraft、JEI 或第三方库的代码。

## 兼容版本

| 项目 | 版本 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268 或同一 Minecraft 版本上的更新版本 |
| AnvilCraft | 1.6.0（模组声明的兼容范围：`>=1.6.0, <1.7.0`） |
| JEI | 1.21.1，19.70.0.469 或更新版本（使用该版本公开 API 编译） |
| ACxJEI | 0.1a |
| Java | 模组以 Java 21 为编译目标；实际启动使用对应 NeoForge 版本支持的 JDK |

版本声明写在 [neoforge.mods.toml](src/main/resources/META-INF/neoforge.mods.toml)。跨小版本升级 AnvilCraft 或 JEI 后，请先按[测试清单](docs/testing.md)复核。

## 安装

1. 准备一个已安装 NeoForge 21.1.268、AnvilCraft 1.6.0 和 JEI 的 Minecraft 1.21.1 客户端。
2. 从本仓库的 **Releases** 页面下载 `ACxJEI0.1a.jar`，或按下文从源码构建。
3. 将 JAR 放入客户端的 `mods` 文件夹后启动游戏。
4. 在“模组”列表中看到 `ACxJEI 0.1a` 即表示已加载。

这是客户端功能模组。专用服务器不需要安装；在没有客户端的服务端上也不会执行搜索同步。

## 使用方法

1. 正常进入世界，打开 JEI 搜索栏（默认按 `Ctrl+O` 切换附近物品列表的显示）。
2. 打开 AnvilCraft 的仓储界面。适用于实际使用 `StorageScreen` 的仓储，例如板条箱、大型板条箱、集装箱和超维存储站，以及复用该界面的终端。
3. 打开界面的第一个客户端 tick 会以 JEI 当前查询为准；随后在任意一边输入即可看到另一边同步变化。

支持的仓储以 AnvilCraft 实际创建的界面类型为准。**预览界面**和悬停在终端物品上弹出的**快捷搜索浮窗**不是正常的 `StorageScreen`，不在同步范围内。普通箱子、其他模组的容器和创造模式物品栏也不在范围内。

### 同步的是文本，不是搜索语法

JEI 支持多关键词、排除词、`@模组`、`#标签` 等查询语法；AnvilCraft 的仓储搜索有自己的一套物品名称、ID 和符号处理规则。ACxJEI 会把文本原样交给两边，但**不会翻译查询语法，也不保证两边的结果列表完全一致**。例如同一个 `@` 查询在两边可能得到不同结果，这是预期行为。

更完整的实现和边界说明见 [架构文档](docs/architecture.md)。

## 从源码构建

环境要求：

- Windows、Linux 或 macOS，可运行 Gradle wrapper；
- JDK 21（Gradle 的 Java 工具链；请安装 JDK 21，或让 `JAVA_HOME` 指向它）；
- 首次构建能访问 Gradle、Maven 与 GitHub 下载依赖。

```powershell
# 1. 下载 AnvilCraft 1.6.0 官方发行 JAR 到 libs/，并校验 SHA-256。
#    JAR 只用于编译，不会被打进 ACxJEI，也不提交到 Git。
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/fetch-anvilcraft.ps1

# 2. 使用 Gradle wrapper 构建。
.\gradlew.bat clean build

# 产物：
# build\libs\ACxJEI0.1a.jar
```

Linux 或 macOS 可使用 `sh scripts/fetch-anvilcraft.sh` 和 `./gradlew clean build`。仓库的 wrapper 固定使用 Gradle 9.7.1 并校验发行包摘要。JEI 从 Maven 仓库下载，AnvilCraft 的编译依赖由脚本从[官方 1.6.0 发行页](https://github.com/Anvil-Dev/AnvilCraft/releases/tag/1.6.0)获取；脚本会校验官方 SHA-256。

为了在部分网络环境下完成依赖下载，[build.gradle](build.gradle) 和 [settings.gradle](settings.gradle) 优先使用 Aliyun 与 NeoForged CDN 镜像，并保留官方仓库作为回退。构建配置不会打包任何第三方 JAR。

## 验证与故障排查

- 构建方式、已做的手动验证和可重复的检查步骤见 [docs/testing.md](docs/testing.md)。
- 仓库仅包含一张说明搜索同步效果的界面截图；不包含崩溃日志、玩家存档或私有整合包文件。
- 如果你的整合包在 **ACxJEI 加载之前**出现 NeoForge `FMLConfig.getBoolConfigValue` / `DisplayWindow` 的启动空指针，这通常是 NeoForge 早期窗口配置竞态，而不是搜索同步逻辑。可参考[启动故障排查](docs/troubleshooting.md)，先备份配置，再判断是否需要调整 `earlyWindowControl`，不要直接关闭或删除模组来“修复”一个发生在模组加载前的堆栈。

## 开发与反馈

- [架构文档](docs/architecture.md)：同步状态、Mixin 锚点、JEI 生命周期及维护时需要注意的约束。
- [测试清单](docs/testing.md)：手动验收步骤，尤其适合升级 AnvilCraft / JEI 后使用。
- [贡献指南](CONTRIBUTING.md)：开发、提交和构建约定。
- [更新记录](CHANGELOG.md)：版本变化。

遇到问题时，请通过本仓库的 GitHub Issues 提供：Minecraft、NeoForge、AnvilCraft、JEI、ACxJEI 的版本，复现步骤和 `latest.log`。提交前请移除日志中可能出现的账号令牌、服务器地址或其他个人信息。

## 许可证

本项目以 [MIT License](LICENSE) 发布。AnvilCraft 与 JEI 是其各自作者的独立项目，不包含在本仓库中；使用和分发它们时请遵守各自的许可证。
