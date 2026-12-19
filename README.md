# Zero Symbol Input View V2

[![](https://jitpack.io/v/msmt2018/zero-Symbol-input-view.svg)](https://jitpack.io/#msmt2018/zero-Symbol-input-view)

<p align="center">

**A reusable symbol-input drawer and editor-neutral action framework for Android.**

[简体中文](README_CN.md) · [View V2 Guide](zero-symbol-input-view-v2/README.md) · [Compose V2 Guide](zero-symbol-input-view-v2-compose/README.md) · [View V2 API Documentation](zero-symbol-input-view-v2/api-docs/README.md) · [Compose V2 API Documentation](zero-symbol-input-view-v2-compose/api-docs/README.md)

</p>

---

## Overview

## Screenshot

The following screenshot shows the symbol-input drawer UI:

<p align="center">
  <img src="zero-Symbol-input-view/ResizedImage_2026-04-27_12-59-55_6518.png" alt="Zero Symbol Input View screenshot" width="420" />
</p>

Zero Symbol Input View V2 is an Android library for code editors, text editors and IDEs. It provides a real grouped symbol drawer—not just a static row of shortcut buttons—with independent vertical drawer interaction, horizontal group paging, symbol management, settings, persistence and an extensible action system.

V2 is the primary integration path in this repository. The legacy V1 module remains for compatibility and data migration. New integrations should use V2.

### What it provides

- **Grouped symbol pages:** each symbol group owns a page; horizontal paging is independent from vertical drawer expansion.
- **Real drawer interaction:** drag, fling, settle, collapsed/expanded states and gesture-axis arbitration.
- **Configurable grid:** columns, visible collapsed rows, cell dimensions, spacing, touch targets and expanded height.
- **Group navigation:** replaceable navigation indicator presentation while the original ViewPager2 remains the single page-state owner.
- **Editor-neutral actions:** typed actions for insertion, selection, cursor, deletion, clipboard, editor commands and extensions.
- **Management and settings:** groups, symbols, favorites, recent items, batch operations, appearance, layout, interaction and data backup.
- **Extensibility:** action handlers, custom cell renderers, group indicators, settings tabs/rows, themes, legacy group providers and lifecycle hooks.
- **Adaptive layout:** compact/medium/expanded window handling and large-screen docking options.
- **Data safety:** versioned JSON, validation, canonicalization, recovery handling and explicit V1 import/migration.

## Choose an implementation

This repository provides two independent V2 UI artifacts. They share the symbol-input domain and editor-neutral action concepts, but use different UI toolkits and integration models. **Choose one implementation for a given editor surface**; do not add both just to display the same drawer.

| | View V2 | Compose V2 |
|---|---|---|
| Gradle module | `:zero-symbol-input-view-v2` | `:zero-symbol-input-view-v2-compose` |
| UI stack | Android Views, XML / programmatic View integration | Native Jetpack Compose, Foundation and Material 3 |
| Main entry point | `SymbolDrawerView` | `@Composable SymbolDrawer` |
| Integration | Add a View to an Activity/Fragment layout or View container | Call composables from an existing Compose screen |
| UI lifecycle model | Traditional View attachment and host Activity/Fragment ownership | Composition, recomposition, remember and effects; no Activity/Fragment/ViewModel ownership in the library UI |
| Best fit | Existing View-based editors and applications | Compose-first editors and applications |

### View V2 module

The View implementation is the compatibility-oriented V2 UI module. It provides the symbol drawer as a reusable Android View, with ViewPager2 group paging, configurable symbol grid, drawer gestures and anchors, manager/settings surfaces, persistence and JSON import/export. The host places `SymbolDrawerView` in its layout and connects editor operations through the editor-neutral action host.

Use this module when the host screen is View/XML based or when the application already manages its UI through Android Views.

### Compose V2 module

The Compose implementation is a separate, Compose-native artifact. Its symbol drawer, generic Drawer container, paging, panels, manager and settings UI are implemented with Compose UI/Foundation and Material 3 rather than wrapping the View implementation. It is designed for Compose-first screens and exposes composable entry points such as `SymbolDrawer` and `DrawerContainer`.

The Compose module does not use `AndroidView` / `AndroidViewBinding` to embed the legacy drawer, and its UI layer does not own Activity, Fragment, ViewModel or LifecycleOwner instances. Compose still has its normal Composition and effect lifecycle; this is not a claim that the UI has no lifecycle at all.

Use this module when the host screen is already built with Jetpack Compose. Keep editor-specific operations in the host adapter and keep blocking persistence work outside composable functions.

### Shared concepts and boundaries

Both modules are intended to keep symbol data and editor commands independent of a particular editor engine. The host is responsible for mapping supported operations to its active editor. The two UI artifacts are separately built and published; their UI classes and integration APIs are not interchangeable. Consult the module-specific guide before choosing dependencies or copying integration code.


## Project Core Modules and Sora Editor License Boundary

The three symbol-input modules — `zero-Symbol-input-view` (legacy V1), `zero-symbol-input-view-v2` (View V2), and `zero-symbol-input-view-v2-compose` (Compose V2) — are the core development deliverables of this project. Their purpose is to develop reusable symbol-input controls, drawer UI, symbol management, editor-neutral action contracts and editor integration adapters.

Sora Editor is used in the repository's demo and integration-test environment as an editor engine to test symbol-control behavior. The legacy V1 module retains its existing integration dependency on the in-repository editor/language projects. This does not make the symbol-input modules the Sora Editor core or a relicensing of Sora Editor. V2 is editor-neutral and can be connected to Sora or another editor through a host-provided adapter.

The original code authored for these three symbol-input modules is licensed under this project's GNU GPL-3.0 terms. Sora Editor remains a separate upstream component under LGPL-2.1; its own source, binaries, copyright notices and license obligations are not changed by this project's license. Where an application or distribution includes or links Sora Editor, the LGPL-2.1 requirements applicable to that component still apply. This declaration does not claim a blanket exemption from third-party license obligations. See [the detailed license-boundary statement](docs/SORA_LICENSE_SCOPE.md) and [Sora Editor's upstream license](https://github.com/Rosemoe/sora-editor/blob/main/LICENSE).

## Architecture

```text
Host Application
├── Editor / Text Document
├── Editor Adapter
│   ├── SymbolActionHost
│   └── SymbolTextDocument (optional)
└── Zero Symbol Input View V2
    ├── SymbolDrawerView
    │   ├── Drawer interaction + geometry
    │   ├── ViewPager2 group pages
    │   ├── Group indicator slot
    │   └── SymbolPageAdapter / grid
    ├── SymbolAction + SymbolActionExecutor
    ├── SymbolDrawerExtensionRegistry
    ├── Manager + Settings screens
    └── Repository + JSON codecs
```

**The library does not depend on a particular editor core.** The host supplies an adapter for the currently focused document. Sora, a custom editor, EditText or another editor can use the same V2 library without adding editor-specific dependencies to the V2 core.

The repository also contains a separate generic Drawer framework. It is not a replacement symbol toolbar: `DrawerContainer` is a function-neutral container, while `SymbolDrawerView` retains its own symbol grid, ViewPager2 and symbol interaction pipeline.

## Integration paths

### View V2 — Android View integration

Include the View module:

```kotlin
// settings.gradle.kts
include(":zero-symbol-input-view-v2")

// app/build.gradle.kts
dependencies {
    implementation(project(":zero-symbol-input-view-v2"))
}
```

Add the View to an XML layout:

```xml
<com.zerostudio.idea.widget.editor.symbolinput.v2.SymbolDrawerView
    android:id="@+id/symbolDrawer"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />
```

Connect the host action adapter and reload the symbol groups:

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

### Compose V2 — Jetpack Compose integration

Include the separate Compose module:

```kotlin
// settings.gradle.kts
include(":zero-symbol-input-view-v2-compose")

// app/build.gradle.kts
dependencies {
    implementation(project(":zero-symbol-input-view-v2-compose"))
}
```

Call the composable from a Compose screen:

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

The host supplies symbol data and editor callbacks. Keep blocking I/O outside composable functions; use the Compose module's repository/data APIs or a host-owned state holder to load and persist data.

For remote Maven consumption, use the artifact matching the selected UI implementation. See the [View V2 guide](zero-symbol-input-view-v2/README.md) and [Compose V2 guide](zero-symbol-input-view-v2-compose/README.md) for the module-specific dependency coordinates and integration details.


### Compose V2 remote Maven dependency

The Compose artifact is published separately from the View artifact. Add the JitPack repository as shown above, then declare:

```kotlin
dependencies {
    implementation("com.github.msmt2018.zero-Symbol-input-view:zero-symbol-input-view-v2-compose:<published-tag>")
}
```

Replace `<published-tag>` with a Git tag that has actually been published and verified by JitPack. The artifact ID is `zero-symbol-input-view-v2-compose`; do not use the View artifact ID for a Compose integration. This repository currently configures this publication through JitPack; do not assume it is available from Maven Central unless a separate Maven Central release has been completed.

## Remote Maven SDK (JitPack)

You can consume V2 as a remote Android library without cloning this repository or copying the module into your project. The published artifact is hosted by JitPack.

Add JitPack to the repositories used for dependency resolution (with centralized repositories, configure this in the root `settings.gradle.kts`, not only in the app module):

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Then add the V2 SDK dependency to your app module's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.msmt2018.zero-Symbol-input-view:zero-symbol-input-view-v2:<published-tag>")
}
```

Replace `<published-tag>` with a Git tag whose JitPack build and artifacts have been verified (for example, `vX.Y.Z`). The version is the tag name, including its leading `v`; do not use an unpublished branch name as a release version. The public artifact requires no Maven credentials or GitHub token. The exact coordinates and full remote/local integration instructions are documented in the [V2 module guide](zero-symbol-input-view-v2/README.md#2-jitpack-remote-maven-import).

## Extension API

Extensions attach to the **existing** drawer instance. They do not create a second toolbar, page model, gesture recognizer or persistence layer.

```kotlin
val registration = drawer.extensions.registerAction(
    SymbolDrawerActionExtension(
        id = "com.example.editor.format",
        title = "Format selection",
        description = "Format the current selection",
        handler = SymbolActionHandler { host, payload ->
            host.executeEditorCommand("com.example.editor.format", payload)
        }
    )
)

// Persist SymbolAction.Extension(id, payload), not the callback.
// Close registration with its owning editor/Fragment session.
```

Available extension families:

| Extension | Purpose |
|---|---|
| Actions | Register runtime handlers addressable by stable ID + payload |
| Item view renderer | Customize cells through the existing SymbolPageAdapter |
| Group indicator | Replace the real group navigation indicator |
| Settings tab / row | Add settings UI to the existing settings screen |
| Theme | Provide ARGB theme tokens to connected drawer surfaces |
| Legacy group provider | Feed existing V1 model records through the existing codec |
| Lifecycle observer | Observe attach, settings, groups, selection and symbol use |
| Built-in visibility | Hide/show supported built-in entry points |

All registrations return `AutoCloseable`. The host must release handles with the owning Fragment View or editor session. Registered callbacks are runtime-only and must be registered again after process recreation.

## Public API package direction

New Kotlin integrations should prefer the generic drawer namespace:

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

The symbol-input product APIs remain under:

```kotlin
com.zerostudio.idea.widget.editor.symbolinput.v2
```

Some new public package entry points are currently Kotlin typealiases to existing implementation types. They are Kotlin source-level facades, not separate Java-visible classes or a completed physical relocation. See [public package and compatibility notes](zero-symbol-input-view-v2/api-docs/13-public-package-and-editor-neutral-actions.md).

## Documentation

| Guide | Description |
|---|---|
| [View V2 Module README](zero-symbol-input-view-v2/README.md) | Android View integration, XML layout, JitPack, editor adapter and migration |\n| [Compose V2 Module README](zero-symbol-input-view-v2-compose/README.md) | Compose-native integration, composable APIs, state and UI architecture |
| [API documentation index](zero-symbol-input-view-v2/api-docs/README.md) | Full API reference and navigation |
| [SymbolDrawerView API](zero-symbol-input-view-v2/api-docs/02-symbol-drawer-view.md) | Symbol control methods, callbacks and state |
| [Action runtime](zero-symbol-input-view-v2/api-docs/04-action-runtime.md) | Host, executor, registry, result and cancellation |
| [Extension framework](zero-symbol-input-view-v2/api-docs/12-extension-framework.md) | Registry and extension contracts |
| [Public Drawer API reference](zero-symbol-input-view-v2/api-docs/14-drawer-public-api-reference.md) | Generic Drawer public API |
| [Symbol control extension guide](zero-symbol-input-view-v2/api-docs/15-symbol-control-extension-api.md) | End-to-end extension development |
| [Adaptive window API](zero-symbol-input-view-v2/api-docs/09-adaptive-window.md) | Window and large-screen adaptation |

## JSON data and interoperability

The symbol data model is designed for exchange between the host editor, external symbol managers and backup files—not just for use inside this View.

- **V1 compact JSON:** supports the legacy symbol-toolbar structure. The top-level value is a group array; groups use `n` (name) and `d` (entries), while entries use `a/b/c/d/e` for short-action ID, display text, short-action payload, long-action ID and long-action payload.
- **V2 full bundle:** a versioned JSON envelope that preserves stable group/symbol IDs, icons and typed actions for complete backups and V2-to-V2 exchange.
- **Compatibility boundary:** V1 can represent only actions in the legacy numeric action catalog. Composite, some Selection and arbitrary Extension actions cannot be losslessly represented. Export must reject unsupported data rather than silently dropping it.
- **Host-defined actions:** persist a stable action ID and payload; runtime handlers/lambdas are registered by the host and are not serialized.

Legacy compact JSON example:

```json
[
  {
    "n": "Common",
    "d": [
      { "a": 0, "b": "Brackets", "c": "()", "d": 0, "e": "[]" }
    ]
  }
]
```

See [models and actions](zero-symbol-input-view-v2/api-docs/03-models-and-actions.md) and [repository, management and migration](zero-symbol-input-view-v2/api-docs/05-data-and-management.md) for field definitions, validation, export failure semantics and the full V2 bundle API. MT Manager interoperability is limited to the documented compact structure; other variants require a real sample before compatibility can be claimed.

## Integration and API documentation

- [View V2 module guide](zero-symbol-input-view-v2/README.md): local module, JitPack, XML/View integration, Activity/Fragment, editor adapters and JSON exchange.\n- [Compose V2 module guide](zero-symbol-input-view-v2-compose/README.md): Compose-native drawer, generic Drawer, manager/settings composables, state ownership and lifecycle boundaries.
- [API documentation index](zero-symbol-input-view-v2/api-docs/README.md): public APIs, models, action runtime, drawer interaction and extension framework.
- [Extension framework](zero-symbol-input-view-v2/api-docs/12-extension-framework.md) and [symbol-control extension guide](zero-symbol-input-view-v2/api-docs/15-symbol-control-extension-api.md): extend the existing control instead of creating a parallel implementation.
- [Testing, release and troubleshooting](zero-symbol-input-view-v2/api-docs/16-testing-release-troubleshooting.md): repository-maintainer engineering reference.

## Compatibility and integration boundaries

- V2 core does not import a specific editor engine.
- Host adapters implement the capabilities they support; unsupported operations must return false rather than pretending success.
- Composite actions validate the full action tree before execution, but they are not automatically transactional. Atomic rollback requires host transaction support.
- The generic `DrawerContainer` and symbol-specific `SymbolDrawerView` have distinct roles and configuration types.
- Kotlin typealias facade availability does not imply Java ABI compatibility.
- Window Insets, foldables, nested scrolling, touch arbitration and accessibility must be validated in the target host layout/device matrix.

## License

### License

The original project-authored work in the three symbol-input library modules is
licensed under the **GNU General Public License, version 3 only
(GPL-3.0-only)**. The complete, unmodified GNU GPL version 3 license text is
provided as `LICENSE` at the repository root and in each applicable module's
license directory. The official text is also available at
https://www.gnu.org/licenses/gpl-3.0.html.


This project license does not relicense third-party or imported material.
Preserve and comply with each such component's original copyright notices and
license terms. Where a file or directory carries a separate upstream license,
that more specific notice continues to govern that material.

**Copyright (C) 2026 android_zero**  
Author: android_zero · GitHub: https://github.com/msmt2018 · WeChat: `android_zero`
