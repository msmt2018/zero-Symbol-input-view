# Zero Symbol Input View V2

[![](https://jitpack.io/v/msmt2018/zero-Symbol-input-view.svg)](https://jitpack.io/#msmt2018/zero-Symbol-input-view)

<p align="center">

**面向 Android 编辑器的分组符号输入抽屉与编辑器中立动作框架。**

[English](README.md) · [View V2 模块指南](zero-symbol-input-view-v2/README.md) · [Compose V2 模块指南](zero-symbol-input-view-v2-compose/README.md) · [View V2 API 文档](zero-symbol-input-view-v2/api-docs/README.md) · [Compose V2 API 文档](zero-symbol-input-view-v2-compose/api-docs/README.md)

</p>

---

## 项目简介

Zero Symbol Input View V2 是面向代码编辑器、文本编辑器和 IDE 的 Android UI 组件库。它不是简单固定的一排快捷字符，而是一套完整的分组符号抽屉：包含独立的纵向抽屉交互、横向分组分页、符号管理、设置、数据持久化以及可扩展动作系统。

当前仓库以 V2 为主要开发和集成方向。V1 仍保留用于旧版兼容和数据迁移；新功能和新宿主应优先接入 V2。

### 核心能力

- **分组符号页面：** 一个符号组对应一个页面；横向翻页与纵向抽屉展开互相独立。
- **真实抽屉交互：** 拖动、fling、稳定锚点、折叠/展开和手势方向仲裁。
- **可配置网格：** 列数、折叠显示行数、单元格尺寸、间距、触摸目标和最大展开高度。
- **分组指示器：** 可替换真正的分组导航指示器，但原有 ViewPager2 仍是唯一分页状态所有者。
- **编辑器中立动作：** 插入、选区、光标、删除、剪贴板、编辑器命令和扩展动作。
- **管理和设置：** 分组/符号管理、收藏、最近使用、批量操作、外观、布局、交互和数据备份。
- **扩展能力：** 动作处理器、自定义符号单元格、分组指示器、设置 Tab/行、主题、旧数据提供器和生命周期回调。
- **自适应布局：** 紧凑/中等/展开窗口与大屏侧边停靠选项。
- **数据安全：** 版本化 JSON、校验、规范化、异常恢复和显式 V1 导入/迁移。

## 选择实现版本

仓库提供两个独立的 V2 UI 模块。它们共享符号输入领域模型和编辑器中立动作设计，但 UI 技术栈与接入方式不同。**同一个编辑器界面应根据宿主 UI 技术选择其中一个实现**，不要为了显示同一个符号抽屉而同时依赖两个模块。

| 对比项 | View V2 | Compose V2 |
|---|---|---|
| Gradle 模块 | `:zero-symbol-input-view-v2` | `:zero-symbol-input-view-v2-compose` |
| UI 技术栈 | Android Views，支持 XML / 代码创建 View | 原生 Jetpack Compose、Foundation 和 Material 3 |
| 主要入口 | `SymbolDrawerView` | `@Composable SymbolDrawer` |
| 接入方式 | 放入 Activity/Fragment 布局或 View 容器 | 在现有 Compose 页面中调用 Composable |
| UI 状态/生命周期模型 | 由传统 View 挂载和宿主 Activity/Fragment 管理 | Composition、重组、remember 和 effects；库 UI 不持有 Activity/Fragment/ViewModel |
| 适用场景 | 已有 View/XML 编辑器和传统 Android 页面 | Compose 优先的编辑器和应用 |

### View V2 模块简介

View 版本是面向传统 Android View 界面的 V2 实现，提供可复用的符号抽屉 View，包括 ViewPager2 分组分页、可配置符号网格、抽屉手势与锚点、管理/设置界面、数据持久化以及 JSON 导入导出。宿主将 `SymbolDrawerView` 放入布局，再通过编辑器中立动作适配器连接当前编辑器。

当宿主页面基于 XML、Activity/Fragment View 层级或已有 Android View 容器构建时，选择此模块。

### Compose V2 模块简介

Compose 版本是独立的原生 Compose artifact。符号抽屉、通用 Drawer 容器、分页、面板、管理和设置 UI 均使用 Compose UI/Foundation 与 Material 3 实现，而不是包装 View 版本的旧控件。它面向 Compose 页面，提供 `SymbolDrawer`、`DrawerContainer` 等 Composable 入口。

Compose 模块不会通过 `AndroidView` / `AndroidViewBinding` 嵌入旧版符号抽屉；其 UI 层也不持有 Activity、Fragment、ViewModel 或 LifecycleOwner。Compose 本身仍然具有正常的 Composition 与 effect 生命周期，因此“零传统 View 生命周期耦合”不等于完全没有生命周期。

当宿主页面使用 Jetpack Compose 构建时，选择此模块。编辑器操作仍由宿主适配器提供；阻塞式数据读写不应放在 Composable 函数体内。

### 两个模块的共同边界

两个模块都以编辑器中立为目标，不绑定某一种编辑器内核。宿主负责把受支持的动作映射到当前编辑器。两个 UI artifact 分别构建和发布，UI 类与接入 API 不能互换。选择依赖或复制接入代码前，应先阅读对应模块的专属指南。


## 核心模块归属与 Sora Editor 协议边界

以下三个模块是本项目符号输入控件的核心开发交付物：`zero-Symbol-input-view`（旧版 V1）、`zero-symbol-input-view-v2`（Android View 版 V2）和 `zero-symbol-input-view-v2-compose`（Jetpack Compose 版 V2）。其开发范围是符号输入控件、抽屉交互、符号分组与管理、编辑器中立动作契约、数据持久化以及编辑器接入适配，不是开发或再发行 Sora Editor 编辑器内核。

本仓库在 Demo、示例和集成测试环境中使用 Sora Editor 作为实际编辑器内核，用于测试符号控件的插入、动作分发及编辑器接入行为。旧版 V1 保留了对仓库内 editor/language 项目的既有集成依赖。这种测试和集成用途不代表三个符号输入模块属于 Sora Editor 内核，也不代表将 Sora Editor 的源码重新许可。V2 通过编辑器中立接口工作，由宿主适配器将符号动作映射到具体编辑器。

本项目三个符号输入模块中由本项目作者创作、且本项目有权许可的原创代码，适用本项目的 GNU GPL-3.0。Sora Editor 是独立上游组件，其源码、二进制、版权声明和 LGPL-2.1 许可条件仍归其各自权利人所有；本项目的 GPL-3.0 声明不会改变 Sora Editor 自身的许可。若应用或发行包包含或链接 Sora Editor，仍须遵守该组件适用的 LGPL-2.1 要求。本声明不是对第三方组件许可义务的概括豁免。

详细范围见[项目核心模块与 Sora Editor 协议边界说明](docs/SORA_LICENSE_SCOPE.md)，以及 [Sora Editor 上游许可证](https://github.com/Rosemoe/sora-editor/blob/main/LICENSE)。

## 架构概览

```text
宿主应用
├── 编辑器 / 文本文档
├── 编辑器适配器
│   ├── SymbolActionHost
│   └── SymbolTextDocument（可选）
└── Zero Symbol Input View V2
    ├── SymbolDrawerView
    │   ├── 抽屉交互与几何
    │   ├── ViewPager2 分组分页
    │   ├── 分组指示器插槽
    │   └── SymbolPageAdapter / 符号网格
    ├── SymbolAction + SymbolActionExecutor
    ├── SymbolDrawerExtensionRegistry
    ├── 管理页 + 设置页
    └── Repository + JSON codecs
```

**V2 核心不依赖任何特定编辑器内核。** 宿主只需为当前获得焦点的文档实现适配器。Sora、自研编辑器、EditText 或其它编辑器可以复用同一 V2 库，不需要把编辑器专属依赖引入 V2 核心。

仓库还包含独立的通用 Drawer 框架。它不是符号工具栏的替代实现：`DrawerContainer` 是功能中立的通用容器；`SymbolDrawerView` 继续使用自己的符号网格、ViewPager2 和符号交互管线。

## 两种接入方式

### View V2 — Android View 接入

在 settings.gradle.kts 中包含 View 模块：

```kotlin
include(":zero-symbol-input-view-v2")
```

在 app 模块添加依赖：

```kotlin
dependencies {
    implementation(project(":zero-symbol-input-view-v2"))
}
```

在 XML 布局中添加控件：

```xml
<com.zerostudio.idea.widget.editor.symbolinput.v2.SymbolDrawerView
    android:id="@+id/symbolDrawer"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />
```

连接宿主动作适配器并加载符号分组：

```kotlin
val actionHost: SymbolActionHost = createMyEditorActionHost()

drawer.onSymbolActionListener =
    SymbolDrawerView.OnSymbolActionListener { symbol, isLongPress ->
        val action = if (isLongPress) symbol.longAction else symbol.shortAction
        if (action != null) {
            val result = drawer.executeAction(action, actionHost)
            handleSymbolActionResult(result)
        }
    }

drawer.onOpenManagerListener = { openManagerScreen() }
drawer.onOpenSettingsListener = { openSettingsScreen() }
drawer.reloadGroups()
```

### Compose V2 — Jetpack Compose 接入

在 settings.gradle.kts 中包含独立的 Compose 模块：

```kotlin
include(":zero-symbol-input-view-v2-compose")
```

在 app 模块添加依赖：

```kotlin
dependencies {
    implementation(project(":zero-symbol-input-view-v2-compose"))
}
```

在现有 Compose 页面中调用 Composable：

```kotlin
@Composable
fun EditorSymbolTools(
    groups: List<SymbolGroup>,
    onInsert: (SymbolEntry) -> Unit,
    onOpenManager: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val drawerState = rememberSymbolDrawerState()

    SymbolDrawer(
        groups = groups,
        state = drawerState,
        onSymbolClick = onInsert,
        onOpenManager = onOpenManager,
        onOpenSettings = onOpenSettings
    )
}
```

符号数据和编辑器回调由宿主提供。阻塞式 I/O 应放在 Composable 函数之外；可以使用 Compose 模块的数据/Repository API，或由宿主持有状态对象负责加载和持久化。

远程 Maven 接入时，必须使用与所选 UI 实现匹配的 artifact，不能把 View artifact 坐标用于 Compose 模块。具体依赖坐标和接入步骤分别见 [View V2 模块指南](zero-symbol-input-view-v2/README.md) 与 [Compose V2 模块指南](zero-symbol-input-view-v2-compose/README.md)。


### Compose V2 远程 Maven 依赖

Compose artifact 与 View artifact 分开发布。在上方配置 JitPack 仓库后，在 app 模块的 `build.gradle.kts` 中添加：

```kotlin
dependencies {
    implementation("com.github.msmt2018.zero-Symbol-input-view:zero-symbol-input-view-v2-compose:<published-tag>")
}
```

将 `<published-tag>` 替换为已经实际发布并通过 JitPack 验证的 Git Tag。Compose 模块的 artifactId 是 `zero-symbol-input-view-v2-compose`，不能在 Compose 页面中误用 View 模块的 artifactId。当前仓库配置的是 JitPack 发布流程；除非另行完成 Maven Central 发布，否则不能将该依赖描述为已发布到 Maven Central。

## 远程 Maven SDK（JitPack）

V2 可以作为远程 Android SDK 依赖接入，不需要克隆本仓库，也不需要把模块源码复制到宿主工程。发布后的 Maven artifact 由 JitPack 提供。

先在依赖仓库配置中添加 JitPack。如果宿主工程使用 Gradle 集中式仓库管理，应在根目录的 `settings.gradle.kts` 中配置，而不只是写在 app 模块里：

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

然后在 app 模块的 `build.gradle.kts` 中添加 V2 SDK：

```kotlin
dependencies {
    implementation("com.github.msmt2018.zero-Symbol-input-view:zero-symbol-input-view-v2:<published-tag>")
}
```

将 `<published-tag>` 替换为已经创建且 JitPack 构建及 artifact 验证成功的 Git Tag（例如 `vX.Y.Z`）。版本号使用完整 Tag 名称，包含开头的 `v`；不要把尚未发布的分支名当作正式依赖版本。公开 artifact 不需要 Maven 账号、密码或 GitHub Token。完整坐标以及远程/本地接入说明见 [V2 模块接入指南](zero-symbol-input-view-v2/README.md#2-jitpack-远程-maven-导入)。

## 扩展 API 开发

扩展 API 接入的是**现有符号控件**，不会重新创建第二套工具栏、分页模型、手势识别器或持久化层。

```kotlin
val registration = drawer.extensions.registerAction(
    SymbolDrawerActionExtension(
        id = "com.example.editor.format",
        title = "格式化选区",
        description = "调用宿主格式化器处理当前选区",
        handler = SymbolActionHandler { host, payload ->
            host.executeEditorCommand("com.example.editor.format", payload)
        }
    )
)

// 符号数据保存 SymbolAction.Extension(id, payload)，而不是保存 lambda。
// registration 应由所属 Fragment View 或 Editor Session 负责关闭。
```

可扩展能力：

| 扩展类型 | 用途 |
|---|---|
| 动作扩展 | 通过稳定 ID + payload 注册运行时动作处理器 |
| 单元格渲染扩展 | 由原 SymbolPageAdapter 渲染自定义符号格 |
| 分组指示器扩展 | 替换真实分组导航指示器 |
| 设置 Tab / 设置行 | 向原有设置界面注入扩展 UI |
| 主题扩展 | 为已接入的抽屉表面提供 ARGB 主题 token |
| Legacy 分组提供器 | 通过原有 codec 导入 V1 模型数据 |
| 生命周期扩展 | 观察 attach、设置、分组、选中页和符号调用 |
| 内置功能可见性 | 隐藏/恢复已接入的内置入口 |

所有注册都会返回 `AutoCloseable`。宿主必须在对应 Fragment View 或编辑器 Session 结束时释放句柄。注册回调仅存在于运行时，进程重建后需要重新注册。

## 公共 API 包路径

新 Kotlin 集成建议优先使用通用抽屉公共命名空间：

```kotlin
com.zerostudio.idea.widget.drawer
com.zerostudio.idea.widget.drawer.core
com.zerostudio.idea.widget.drawer.navigation
com.zerostudio.idea.widget.drawer.panel
com.zerostudio.idea.widget.drawer.style
com.zerostudio.idea.widget.drawer.adapter
com.zerostudio.idea.widget.drawer.extension
com.zerostudio.idea.widget.drawer.action
```

符号输入产品 API 仍位于：

```kotlin
com.zerostudio.idea.widget.editor.symbolinput.v2
```

当前部分公共包入口使用 Kotlin `typealias` 指向现有实现类型。它们是 Kotlin 源码级 facade，不是独立 Java 可见类，也不代表源码物理迁移已经全部完成。详见[公共包路径与兼容性说明](zero-symbol-input-view-v2/api-docs/13-public-package-and-editor-neutral-actions.md)。

## 文档导航

| 文档 | 说明 |
|---|---|
| [View V2 模块 README](zero-symbol-input-view-v2/README.md) | Android View/XML 接入、JitPack、编辑器适配和迁移 |\n| [Compose V2 模块 README](zero-symbol-input-view-v2-compose/README.md) | 原生 Compose 接入、Composable API、状态与 UI 架构 |
| [API 文档总目录](zero-symbol-input-view-v2/api-docs/README.md) | 完整 API 参考导航 |
| [SymbolDrawerView API](zero-symbol-input-view-v2/api-docs/02-symbol-drawer-view.md) | 符号控件方法、回调和状态 |
| [动作执行 API](zero-symbol-input-view-v2/api-docs/04-action-runtime.md) | Host、Executor、Registry、结果与取消 |
| [扩展注册框架](zero-symbol-input-view-v2/api-docs/12-extension-framework.md) | 注册表和扩展契约 |
| [通用 Drawer 公共 API](zero-symbol-input-view-v2/api-docs/14-drawer-public-api-reference.md) | 通用 Drawer 框架完整参考 |
| [符号控件扩展 API 实战](zero-symbol-input-view-v2/api-docs/15-symbol-control-extension-api.md) | 扩展开发完整流程 |
| [自适应窗口 API](zero-symbol-input-view-v2/api-docs/09-adaptive-window.md) | 窗口与大屏适配 |

## JSON 数据格式与互通性

控件数据可以在宿主编辑器、外部符号管理工具和备份文件之间交换，而不局限于控件内部存储。

- **V1 紧凑 JSON：** 兼容旧版符号快捷栏数据。顶层为分组数组，分组字段为 `n`（名称）、`d`（符号项目）；项目字段 `a/b/c/d/e` 分别表示短按动作 ID、显示文本、短按参数、长按动作 ID、长按参数。
- **V2 完整 JSON bundle：** 使用版本化 envelope，保留稳定 Group/Symbol ID、图标和 typed actions，适合完整备份及 V2 应用之间交换。
- **兼容边界：** V1 只能表达旧数字动作目录支持的动作。Composite、部分 Selection 和任意 Extension 动作无法保证无损写回 V1；遇到无法表达的动作时会拒绝导出，不会静默丢失。
- **宿主扩展动作：** 通过稳定 action ID + payload 保存动作描述；handler/lambda 只在运行时注册，不会被序列化，进程重建后由宿主重新注册。

V1 紧凑 JSON 示例：

```json
[
  {
    "n": "常用",
    "d": [
      { "a": 0, "b": "括号", "c": "()", "d": 0, "e": "[]" }
    ]
  }
]
```

字段定义、严格导入校验、导出失败语义和 V2 bundle 使用方法见[数据模型与动作](zero-symbol-input-view-v2/api-docs/03-models-and-actions.md)及[仓储、管理与迁移](zero-symbol-input-view-v2/api-docs/05-data-and-management.md)。MT 管理器兼容性以此紧凑结构为准；其它 JSON 变体必须提供样例验证，不能仅凭扩展名认定兼容。

## 文档与接入指南

- [View V2 模块接入指南](zero-symbol-input-view-v2/README.md)：本地 Module、JitPack、XML/View、Activity/Fragment、任意编辑器适配器及 JSON 互通。\n- [Compose V2 模块接入指南](zero-symbol-input-view-v2-compose/README.md)：原生 Compose 抽屉、通用 Drawer、管理/设置 Composable、状态所有权和生命周期边界。
- [API 文档总目录](zero-symbol-input-view-v2/api-docs/README.md)：完整公共 API、模型、动作运行时、抽屉交互和扩展框架。
- [扩展注册框架](zero-symbol-input-view-v2/api-docs/12-extension-framework.md) 与[符号控件扩展 API 实战](zero-symbol-input-view-v2/api-docs/15-symbol-control-extension-api.md)：扩展现有控件，不创建平行控件。
- [测试、发布与故障排查](zero-symbol-input-view-v2/api-docs/16-testing-release-troubleshooting.md)：仓库维护者使用的工程文档。

## 兼容性与集成边界

- V2 核心不导入特定编辑器引擎。
- 宿主适配器只声明真实支持的能力；不支持的操作必须返回 false，不能伪装成功。
- Composite 动作会先校验完整动作树，但不自动构成事务；原子回滚需要宿主提供事务能力。
- 通用 `DrawerContainer` 与符号专用 `SymbolDrawerView` 职责不同，配置类型也不同。
- Kotlin typealias facade 不等于 Java ABI 兼容。
- Window Insets、折叠屏、嵌套滚动、触摸仲裁和无障碍仍需在目标宿主布局/设备矩阵中验证。

## 开源许可协议

三个符号输入 Library 模块中由项目作者拥有版权的原创作品，采用
**GNU Affero 通用公共许可证第三版（仅此版本，AGPL-3.0-only）**。
仓库根目录及各适用模块提供未经修改的 GNU 官方许可证完整正文；
官方文本：https://www.gnu.org/licenses/agpl-3.0.html。


本项目许可证不会重新许可第三方或导入的材料。必须保留并遵守这些
材料各自原有的版权声明和许可证条件。文件或目录存在独立上游许可
声明时，该具体声明继续适用于相应材料。

**Copyright (C) 2026 android_zero**  
作者：android_zero · GitHub：https://github.com/msmt2018 · 微信：`android_zero`
