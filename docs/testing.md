# 测试与验收

## 0.1a 的验证记录

- **构建**：使用仓库自带的 Gradle 9.7.1 wrapper 与 JDK 21 执行 `clean build`，生成 `build/libs/ACxJEI0.1a.jar`。构建成功后另外检查了 JAR 中的模组元数据、Mixin 配置、翻译资源和编译后的类。
- **客户端加载**：在 Minecraft 1.21.1、NeoForge 21.1.268、AnvilCraft 1.6.0、JEI 19.76.1.484 的环境中启动。开发运行时的日志打印 `ACxJEI loaded: AnvilCraft storage search <-> JEI search`；在带大量其他模组的 Rapid Optimization 实例中，模组列表显示 `ACxJEI 0.1a`，仓储界面可以打开并正常显示 JEI 列表。
- **兼容性故障**：真实整合包首次启动时曾在 NeoForge 的 `DisplayWindow` / `FMLConfig` 初始化阶段崩溃。调用栈不含 ACxJEI；按[故障排查](troubleshooting.md)处理实例配置后，实际客户端稳定进入主菜单并加载本模组。该环境问题不是搜索同步的测试失败。
- **边界**：0.1a 没有自动化游戏内集成测试，也没有逐一测试所有 AnvilCraft 仓储变体。下面的清单是升级依赖或修改同步器后的最低人工验收范围。

日志、存档、玩家名、服务器地址和测试时截图没有提交到本仓库。

## 发布前构建检查

在仓库根目录执行：

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/fetch-anvilcraft.ps1
.\gradlew.bat clean build
```

预期结果：

1. 构建以 `BUILD SUCCESSFUL` 结束，存在 `build/libs/ACxJEI0.1a.jar`。
2. JAR 中包含 `META-INF/neoforge.mods.toml`、`acxjei.mixins.json` 和 `dev/acxjei/` 下的类。
3. JAR 中不包含 `AnvilCraft` 或 JEI 的类，也不包含测试运行时、日志、玩家数据或 Gradle 缓存。

## 人工验收清单

建议每次更新 AnvilCraft 或 JEI 后，在只安装必需模组的干净实例中先执行一遍，再在目标整合包中复测。

### 基本双向同步

- [ ] 打开一个有内容的仓储界面（例如板条箱）。在 AnvilCraft 搜索框输入一段可匹配物品的文本：JEI 搜索框应立即显示相同文本，JEI 物品列表随查询更新。
- [ ] 在 JEI 搜索框追加、删除、选定文本替换或粘贴：AnvilCraft 搜索框应显示相同文本，仓储物品列表应按 AnvilCraft 的规则重新筛选。
- [ ] 两边分别清空：另一边也为空，列表恢复未过滤状态。
- [ ] 输入中文或采用输入法提交：已提交到 `EditBox` 的文本应出现在另一边。
- [ ] 粘贴超过 32 个字符、短于 128 个字符的查询：两边文本不应被截断到 32 个字符。

### 打开与关闭语义

- [ ] 先在 JEI 输入 `planks`，再打开仓储界面：AnvilCraft 搜索框应自动变成 `planks`，仓储列表按该文本筛选。
- [ ] 先清空 JEI，再打开仓储界面：AnvilCraft 搜索框应为空，即使它上次保存了非空查询。
- [ ] 在仓储界面把文本改成其他内容，关闭界面，然后在 JEI 中输入或清空：不应引起仓储设置或服务端列表更新。
- [ ] 再次打开仓储界面：搜索框应重新采用 JEI 当前文本。

### 语法与边界

- [ ] 输入包含多个词、`@mod` 或 `#tag` 的查询：两边**输入框文本**一致。结果数不要求相同，因为两边的查询语义不同。
- [ ] 两个不同仓储界面和复用 `StorageScreen` 的终端分别测试：每次重新打开时均以 JEI 为准，界面之间不串用记录下来的旧观察值。
- [ ] 打开终端物品的悬停快捷搜索浮窗或 AnvilCraft 预览界面：不应修改正常仓储搜索设置。
- [ ] 打开普通箱子、其他模组容器和创造模式物品栏：不应触发 AnvilCraft 仓储同步。
- [ ] 若使用全局按键或其他模组自动修改 JEI 搜索：在仓储界面打开时仍应与 AnvilCraft 搜索框保持一致。

### 日志与回归

- [ ] `latest.log` 中能看到 ACxJEI 的加载信息，不出现 `ACxJEI could not access AnvilCraft's storage search field`。
- [ ] 不出现由 `dev.acxjei` 包或 `acxjei.mixins.json` 引起的 Mixin 注入错误。
- [ ] 关闭仓储界面后游戏可继续正常操作；JEI 配置页仍可打开，其他模组未被禁用。

## 升级依赖时的检查重点

- AnvilCraft 的 `StorageScreen` 是否仍使用名为 `search` 的 `EditBox`、是否存在 `isPreview()`、`setValue` 是否仍调用原本的 responder。
- JEI 的 `IModPlugin` 生命周期回调、`IJeiRuntime#getIngredientFilter()`、`IIngredientFilter#getFilterText()` / `setFilterText` 是否仍可用且语义未变。
- 更新 `neoforge.mods.toml` 的版本范围前，先完成上面的验收；不要仅因为游戏可以启动就扩大兼容声明。
