# ArcMod

ArcMod 是一个 Minecraft 1.20.1 Forge 模组，使用 Arc 框架（Mindustry 的 UI/渲染库）构建界面。[ArcLib](https://github.com/squi2rel/ArcLib) 负责将 Arc 移植到 Minecraft，本项目通过本地 jar 依赖 ArcLib。

## 环境要求

| 项目 | 版本 |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.4.10 |
| JDK | 17 |
| Gradle | 8.14.4（wrapper 自带） |
| [ArcLib](https://github.com/squi2rel/ArcLib) | 1.0.0 |

项目使用 Gradle 8.14.4 的 wrapper。ForgeGradle 6 面向 Gradle 8.x，不使用 Gradle 9。

## 前置条件：构建 [ArcLib](https://github.com/squi2rel/ArcLib)

ArcLib 以本地 jar 的形式通过 `compileOnly` 引入，不来自远程 Maven：

```groovy
compileOnly files('../ArcLib/1.20.1/forge/build/libs/arclib-1.20.1-forge-1.0.0.jar')
```

默认路径假定 ArcLib 与 ArcMod 位于同一父目录。若 ArcLib 位于其他位置，需修改 `build.gradle` 中的 `arcLibJar` 路径。jar 不存在时，构建会失败并输出构建 ArcLib 的命令。

在 ArcMod 的同级目录准备好 ArcLib 后，先构建 ArcLib：

```bat
cd ..\ArcLib
gradlew.bat -p 1.20.1 :forge:build
cd ..\ArcMod
```

## 构建

在 ArcMod 目录下执行：

```bat
gradlew.bat build
```

产物为 `build/libs/arcmod-1.0.0.jar`。

## 开发运行

```bat
gradlew.bat runClient
```

该命令在开发环境中启动 Minecraft 客户端并加载模组。

## 功能

### 演示界面

在游戏内按 **R** 键打开演示界面；按键可在「选项 → 控制」中修改。界面由 `DemoScreen` 实现，包含以下 Arc 组件：

| 组件 | 行为 |
|---|---|
| `Label` | 显示文本 |
| `TextButton` | 计数按钮，点击后更新标签 |
| `CheckBox` | 勾选后启用/禁用滑块 |
| `Slider` | 拖动调整音量数值 |
| `TextField` | 输入文字并实时回显 |
| `Table` | 布局容器，面板居中、控件纵向排列 |

样式来自 ArcLib 的 `ArcStyles`，不使用额外贴图。

### HUD 叠加层

`HudOverlay` 将面板添加到 ArcLib 的主场景，进入世界后常驻显示：

- 显示当前 FPS 和玩家所在方块的 XYZ 坐标；
- 首次显示时位于屏幕右下角，可用鼠标左键拖动；
- 拖动时面板位置限制在窗口范围内；
- 不在世界（主菜单、加载中）时隐藏。

## 项目结构

```
ArcMod/
├── build.gradle                     # ForgeGradle 配置、ArcLib 本地依赖
├── gradle.properties                # 版本号与模组元数据
├── settings.gradle                  # 插件仓库
├── gradle/wrapper/                  # Gradle 8.14.4
└── src/main/
    ├── java/com/example/arcmod/
    │   ├── ArcMod.java              # 模组主类，注册客户端钩子
    │   ├── ModKeybinds.java         # R 键绑定，打开演示界面
    │   ├── DemoScreen.java          # Arc 演示界面
    │   └── HudOverlay.java          # 可拖动的 FPS / 坐标叠加层
    └── resources/
        ├── META-INF/mods.toml       # 模组元数据（声明依赖 arclib）
        ├── pack.mcmeta
        └── assets/arcmod/lang/      # 中英文语言文件
```

## 修改 Mod ID / 包名

| 文件 | 需同步修改的内容 |
|---|---|
| `gradle.properties` | `mod_id`、`mod_name`、`mod_group_id`、`mod_authors` |
| `build.gradle` | `archivesBaseName`（取自 `mod_id`） |
| `ArcMod.java` | `MOD_ID` 常量、类名 |
| `ModKeybinds.java` / `DemoScreen.java` / `HudOverlay.java` | `package` 语句 |
| `assets/<mod_id>/lang/*.json` | 目录名与 key |
| `META-INF/mods.toml` | 由 `gradle.properties` 的占位符自动填充 |

## 注意事项

- **找不到 `arc.*` 类**：ArcLib 的 jar 尚未构建，按「前置条件」先构建 ArcLib。
- **运行时缺少 arclib**：ArcLib 为 `compileOnly`，不包含在 ArcMod 的 jar 中。运行时需将 `arclib-1.20.1-forge-1.0.0.jar` 放入 `mods/`。
- **首次运行较慢**：ForgeGradle 首次运行需下载并反编译 Minecraft，后续使用缓存。
- **Gradle 版本不兼容**：使用 `gradlew.bat`（8.14.4），不使用 Gradle 9 的全局安装。

## 许可证

本项目使用 [GNU General Public License v3.0](LICENSE)（GPL-3.0-only）。

[ArcLib](https://github.com/squi2rel/ArcLib) 使用 Apache-2.0。本项目仅以 `compileOnly` 方式引用 ArcLib，不包含或修改 ArcLib 的代码。

## 当前范围

目前仅支持 Forge 1.20.1。通用代码位于 `src/main/java`；项目尚未包含其他加载器的源集或构建配置。
