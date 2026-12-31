# ArcMod

一个基于 [ArcLib](../ArcLib) 的 Minecraft 1.20.1 Forge 模组开发骨架。

模组使用 Arc 框架（Mindustry 使用的 UI/渲染库）来构建界面，ArcLib 负责把 Arc 移植进 Minecraft。

## 环境要求

| 项目 | 版本 |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.4.10 |
| JDK | 17 |
| Gradle | 8.14.4（wrapper 自带） |
| ArcLib | 1.0.0 |

> 注意：本项目的 wrapper 是 **Gradle 8.14.4**，不是 ArcLib 用的 9.8.0。
> ForgeGradle 6 的兼容目标是 Gradle 8.x，用 Gradle 9 会出问题。

## 先决条件：构建 ArcLib

本项目通过**本地 jar** 引用 ArcLib，不依赖远程 Maven：

```groovy
compileOnly files('../ArcLib/1.20.1/forge/build/libs/arclib-1.20.1-forge-1.0.0.jar')
```

所以**必须先构建 ArcLib**（在 ArcMod 的同级目录准备好 ArcLib）：

```bat
cd ..\ArcLib
gradlew.bat -p 1.20.1 :forge:build
cd ..\ArcMod
```

如果你把 ArcLib 移到了别处，改 `build.gradle` 里的 `arcLibJar` 路径即可。
找不到 jar 时构建会直接报错并提示上述命令。

## 构建

在 ArcMod 目录下执行：

```bat
gradlew.bat build
```

产物：`build/libs/arcmod-1.0.0.jar`

## 开发运行

```bat
gradlew.bat runClient
```

会在开发环境中启动 Minecraft 客户端，模组自动加载，可直接测试。

## 使用说明

进入游戏后，按 **R 键**（可在「选项 → 控制」里改）打开演示界面。

界面演示了 Arc 的常用组件：

| 组件 | 演示内容 |
|---|---|
| `Label` | 文本显示 |
| `TextButton` | 计数按钮，点击后更新标签 |
| `CheckBox` | 勾选后启用/禁用滑块 |
| `Slider` | 拖动改变音量数值 |
| `TextField` | 输入文字并实时回显 |
| `Table` | 布局容器（面板居中、控件纵向排列） |

样式全部来自 ArcLib 的 `ArcStyles`，无需自己准备贴图。

## 项目结构

```
ArcMod/
├── build.gradle                     # ForgeGradle 配置、ArcLib 本地依赖
├── gradle.properties                # 版本号与模组元数据
├── settings.gradle                  # 插件仓库
├── gradle/wrapper/                  # Gradle 8.14.4
└── src/main/
    ├── java/com/example/arcmod/
    │   ├── ArcMod.java              # 模组主类
    │   ├── ModKeybinds.java         # R 键绑定
    │   └── DemoScreen.java          # Arc 界面示例
    └── resources/
        ├── META-INF/mods.toml       # 模组元数据（声明依赖 arclib）
        ├── pack.mcmeta
        └── assets/arcmod/lang/      # 中英文语言文件
```

## 修改 Mod ID / 包名

改成你自己的需要同步修改：

| 文件 | 内容 |
|---|---|
| `gradle.properties` | `mod_id`、`mod_name`、`mod_group_id`、`mod_authors` |
| `build.gradle` | `archivesBaseName`（取自 `mod_id`，通常不用改） |
| `ArcMod.java` | `MOD_ID` 常量、类名 |
| `ModKeybinds.java` / `DemoScreen.java` | `package` 语句 |
| `assets/<mod_id>/lang/*.json` | 目录名与 key |
| `META-INF/mods.toml` | 已用占位符自动填充，无需手改 |

## 常见问题

**编译报找不到 `arc.*` 类**

ArcLib 的 jar 还没构建。先跑「先决条件」里的命令。

**启动时报缺少 arclib**

ArcLib 是 `compileOnly`，不进你的 jar。正式使用时把
`arclib-1.20.1-forge-1.0.0.jar` 也放进 `mods/`。

**`runClient` 启动很慢或卡住**

ForgeGradle 首次运行需要下载并反编译 Minecraft，通常 10-20 分钟。
之后会走缓存。

**Gradle 版本报错 / 插件不兼容**

请用 `.\gradlew.bat`，不要用全局 `gradle`（你机器上是 9.7，与 FG6 不兼容）。

## 未来扩展

结构上已为跨加载器预留：`src/main/java` 放通用代码，
将来加 Fabric 时新增 `src/fabric/` 源集，并把共用的 Arc 界面代码抽到独立模块。
