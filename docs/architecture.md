# 架构与同步语义

## 设计目标

ACxJEI 只做一件事：在 **AnvilCraft 的真实仓储界面（`StorageScreen`）处于打开状态**时，让它的搜索输入框与 JEI 的搜索输入框保持相同的文本。

它不注册新方块、物品、菜单或网络包，也不接管按键输入。这样用户可以继续用任意输入法或 JEI 的快捷键，而 ACxJEI 只观察、同步最终写入两个 `EditBox` 的文本。

## 组件

| 位置 | 职责 |
| --- | --- |
| `src/main/java/dev/acxjei/ACxJEI.java` | `@Mod("acxjei")` 入口，输出加载日志。 |
| `src/main/java/dev/acxjei/client/ACxJEIPlugin.java` | JEI 的 `IModPlugin`。运行时可用时取得 `IJeiRuntime#getIngredientFilter()`，不可用时清空桥接。 |
| `src/main/java/dev/acxjei/client/JeiBridge.java` | 以 `volatile` 字段持有 JEI 的 `IIngredientFilter` 引用，供客户端 tick 使用。 |
| `src/main/java/dev/acxjei/client/StorageSearchSync.java` | 监听 `ClientTickEvent.Post`，维护当前界面、搜索框及上一次观察到的文本，并完成同步。 |
| `src/main/java/dev/acxjei/mixin/StorageScreenAccessor.java` | `@Mixin(StorageScreen.class, remap = false)` 的 `@Accessor`，读取 AnvilCraft 的私有 `search` 字段。 |

所有功能代码都位于客户端分发集；加载器元数据把 AnvilCraft 和 JEI 声明为仅客户端的必需依赖，并要求它们先于本模组加载。模组不把这两个依赖打进最终 JAR。

## 为何调用 `EditBox#setValue`

AnvilCraft 为自己的搜索框注册了 responder。用户输入时，Minecraft 的 `EditBox` 调用这个 responder；AnvilCraft 借它更新客户端设置、通知服务端重新请求筛选与排序，并刷新本地状态。

因此，`StorageSearchSync` 在需要把 JEI 文本写入 AnvilCraft 时调用 `search.setValue(text)`，而不是只把字符串塞进字段或发送一个自定义包。这样服务端看到的仍是 AnvilCraft 原本的搜索请求。写入 JEI 则调用公开的 `IIngredientFilter#setFilterText(text)`，由 JEI 自己更新过滤结果并通知其监听器。

反过来，把 AnvilCraft 文本写入 JEI 或把 JEI 文本写入 AnvilCraft 都不会再次调用 ACxJEI 的同步方法，因此不存在 ACxJEI 自己制造的更新循环。

## 一次同步的生命周期

每个客户端 tick 末尾执行 `StorageSearchSync.onClientTick`：

1. 读取当前 `Minecraft.screen`、JEI 过滤器和 AnvilCraft 搜索框。
   - 当前界面不是 `StorageScreen`、是预览界面、JEI 尚不可用或无法访问搜索框时，只清空 ACxJEI 记住的引用，不修改任何一方。
2. 记录界面对象和搜索框对象；若 AnvilCraft 搜索框当前上限低于 128，调用 `EditBox#setMaxLength` 放宽到 128，写入时也确保上限不小于要写入的文本长度。
3. **首次附加到某个界面**：记下两边的文本；若不同，以 JEI 为准调用 `setValue`。随后更新观察值并结束本 tick。
4. **后续 tick**：分别比较当前文本与 ACxJEI 上一次观察到的值。
   - 都没变：不做任何事。
   - 只有 AnvilCraft 改变：把新值写入 JEI，再从两个真实 getter 回读观察值，兼容 JEI 对文本的规范化或同步通知。
   - 只有 JEI 改变：把新值写入 AnvilCraft，再从 AnvilCraft 搜索框回读。
   - 同一 tick 内两边都变化：优先保留 AnvilCraft 搜索框中的本地文本，并写入 JEI。正常键盘输入不会同时改动两个输入框；这一规则用于应对其他模组批量更新文本的情况。

关闭界面后引用被清空，JEI 搜索不再驱动 AnvilCraft 设置。下次打开同一个或其他有效仓储界面时重新执行首次附加，JEI 再次优先。搜索文本本身由各模组正常保存，ACxJEI 不另建持久化配置。

## 边界与兼容性约束

- **锚点依赖 AnvilCraft 私有字段名 `search`。** 元数据只声明兼容 `1.6.0 <= version < 1.7.0`。升级 AnvilCraft 后必须检查 `StorageScreen` 的字段、`isPreview()` 和搜索框 responder 是否仍保持同一语义，不能只凭“能编译”判断兼容。
- **预览界面被排除。** AnvilCraft 的预览界面不安装或不同步持久搜索设置，所以代码跳过 `storage.isPreview()`，避免副作用。
- **上限是输入框实例级设置。** 本模组把当前 `StorageScreen` 的输入框上限提高到至少 128；它不修改 AnvilCraft 的全局默认值。重新创建一个界面时，AnvilCraft 会按自己的默认值初始化新输入框，再由同步器按需放宽。
- **只在客户端 tick 同步。** 两边变化通常在同一个 tick 内处理，文本更新并非逐按键事件即时完成；对用户而言至多是一个客户端 tick 的延迟。
- **文本相同不代表结果相同。** 两个模组各自解析查询；ACxJEI 不修改查询语言、排序或服务端返回的列表。
- **JEI 运行时可以重建。** 插件在 `onRuntimeAvailable` / `onRuntimeUnavailable` 中替换或清空桥接引用。JEI 不可用时只停止同步，不缓存旧搜索结果。
- **Mixin 访问失败会记录一次错误并停用同步。** 相关日志前缀是 `ACxJEI could not access AnvilCraft's storage search field`，随后每次 tick 会安全地跳过，不会在聊天栏刷屏。

## 构建期依赖

- AnvilCraft：`libs/anvilcraft-neoforge-1.21.1-1.6.0.jar`，只用于 `compileOnly`。该文件由脚本从官方发行页下载并校验，不提交到 Git，也不复制进 ACxJEI JAR。
- JEI：`mezz.jei:jei-1.21.1-common-api:19.70.0.469` 与 `mezz.jei:jei-1.21.1-neoforge-api:19.70.0.469`，同样为 `compileOnly`。
- NeoForge 与 Minecraft 由 ModDevGradle 根据 `build.gradle` 中的版本准备。
