# 故障排查

先保留一份 `latest.log` 和崩溃报告，再按现象检查。提问时无需发送账号令牌、完整服务器列表或与他人有关的聊天记录。

## 模组没有出现在模组列表

1. 确认客户端是 Minecraft 1.21.1 / NeoForge 21.1.268 或兼容版本，而不是原版、Fabric 或 Forge。
2. 确认 AnvilCraft 与 JEI 的版本满足 [README 的兼容表](../README.md#兼容版本)。
3. 确认 JAR 直接位于实例的 `mods` 目录，文件名仍以 `.jar` 结尾；不要把它改成 `.jar.disabled`。
4. 在 `latest.log` 搜索 `acxjei`、`ACxJEI loaded`、`Missing or unsupported mandatory dependencies`。依赖不满足时，NeoForge 会在启动阶段给出明确提示。

## 能看到模组，但搜索没有同步

- 只有正常的 AnvilCraft `StorageScreen` 在打开时同步。普通箱子、其他模组容器、创造模式物品栏、终端悬停快捷搜索浮窗和预览界面均不在此版本范围。
- 打开仓储界面的首个客户端 tick 以 JEI 文本为准。请先在 JEI 输入，再打开仓储；界面打开后再从任意一边修改。
- 输入框文本同步不等于结果一致。`@`、`#`、多词和排除语法由两个模组各自解释，结果列表可以不同。
- 检查 JEI 是否正常加载并能按 `Ctrl+O` 显示物品列表。若 JEI 运行时不可用，本模组不会修改搜索。
- 若日志出现 `ACxJEI could not access AnvilCraft's storage search field`，说明当前 AnvilCraft 的 `StorageScreen` 结构与 1.6.0 不一致。请附上该错误及其 `Caused by` 堆栈反馈；不要自行安装未知的第三方 Mixin 插件来绕过。
- 若日志出现 `acxjei.mixins.json` 的注入失败，请核对实际安装的 AnvilCraft 版本。模组元数据只声明 `1.6.0 <= version < 1.7.0`。

## 长查询在 AnvilCraft 中被截断

JEI 搜索框允许 128 个字符，AnvilCraft 默认允许 32 个。ACxJEI 在打开正常仓储界面期间会把该输入框的上限提高，因此请确认：

- 当前界面确实是 `StorageScreen`，不是其他自定义搜索框；
- 安装的是本仓库构建的 ACxJEI 0.1a，且没有其他模组再次覆盖搜索框；
- 日志中没有上面的 Mixin 访问失败信息。

## 启动时在很早期就崩溃

若崩溃发生在游戏窗口刚创建时，且堆栈形如：

```text
DisplayWindow.setupMinecraftWindow
  -> DisplayWindow.initRender
  -> FMLConfig.getBoolConfigValue
NullPointerException: Cannot invoke "java.lang.Boolean.booleanValue()" ...
```

而堆栈中没有 ACxJEI，本模组通常尚未开始搜索同步。我们在一个大型整合包中确认过 NeoForge 21.1.268 的早期窗口配置重载竞态可以产生这种堆栈。作为参考，该实例在备份配置后设置：

```toml
# config/fml.toml
earlyWindowControl = false
```

随后使用标准窗口流程启动成功。**这不是 ACxJEI 的安装步骤，也不是对所有启动崩溃的通用修复。** `earlyWindowControl` 影响窗口创建时机，其他整合包、显卡驱动或启动器选项可能需要不同处理。仅当堆栈和版本与上述情况吻合时尝试，并保留原配置及崩溃日志；如果启动器重置了配置，新实例也需要重新判断。不要用重装 ACxJEI、删除 JAR 或关闭 JEI 来处理发生在模组加载前的空指针。

## 反馈问题时建议提供

- 实际安装的 Minecraft、NeoForge、AnvilCraft、JEI、ACxJEI 版本；
- 能否稳定复现、操作的仓储名称、输入的查询文本（可以用无隐私的示例替代）；
- `latest.log` 中与 `acxjei` / `anvilcraft` / `jei` 相关的行，以及完整崩溃报告（如果有）；
- 是否使用了其他会修改搜索框、输入事件或 JEI 的模组。

请不要在公开 Issue 中上传整个游戏账号目录或未清理的完整日志。
