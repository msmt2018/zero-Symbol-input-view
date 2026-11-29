# Compose V2 符号管理页面：完整触摸、拖动与列表测试规范

测试对象仅为 `zero-symbol-input-view-v2-compose`。View V2 模块不在本次修改范围内。

本版本已取消拖动期间的悬浮 `DragPreview`：拖动时只保留列表中的原 item 占位（源 item 视觉隐藏），不再创建跟随手指移动的悬浮卡片。**任何测试都不得再把 DragPreview 可见作为通过条件。**

## 1. 测试目标与风险

重点验证首个符号 item 从长按启动拖动，到向下移动、跨行、自动滚动、释放和取消的完整过程。必须区分以下行为：

- **拖动重排**：手指移动改变拖动 item 的目标插入位置。
- **列表滚动**：手指位于列表边缘热区时，列表内容自动滚动。
- **普通滚动**：没有在拖动手柄上成功长按时，列表按普通 LazyGrid 规则滚动。
- **布局重排**：拖动源 item 隐藏但保留原位置，其他 item 因排序变化重新布局。
- **手势结束**：正常释放提交一次排序；取消/系统中断不得提交半成品顺序。

测试不应只观察最终顺序，还要记录拖动过程中的 item 位置变化、滚动偏移、列表可见范围、拖动是否持续，以及是否出现连续多项跳跃。

## 2. 测试环境矩阵

每个核心拖动场景至少在下列环境覆盖：

| 维度 | 覆盖值 |
|---|---|
| Android | API 29、35；可用时增加最低支持 API |
| 设备 | 真机触摸屏 + Android Emulator |
| 屏幕 | 窄屏手机、常规手机、平板/宽屏 |
| 方向 | 竖屏；横屏至少跑首项和自动滚动 |
| 密度 | 至少两种不同 density |
| 字体缩放 | 1.0x、较大字体 |
| 数据规模 | 12 项、30 项、100 项 |
| 网格列数 | 1 列、2 列、3 列（按自适应布局实际可用值） |

每轮测试记录 commit SHA、设备型号、Android API、屏幕分辨率、density、字体缩放、列数和符号数量。核心场景至少连续执行 20 次；首项跳位与自动滚动场景建议执行 50 次，统计复现次数。

## 3. 拖动手势全流程

### A. 命中区域与长按识别

| ID | 操作 | 通过标准 |
|---|---|---|
| DR-001 | 在首项拖动手柄区域短按后立即松开 | 不启动拖动，顺序不变 |
| DR-002 | 在首项内容区域长按 | 不启动重排；内容点击/长按行为按既定设计执行 |
| DR-003 | 在首项拖动手柄区域长按，达到系统 long-press 阈值后不移动 | 源 item 进入拖动状态；不出现悬浮 DragPreview |
| DR-004 | 在长按阈值到达前轻微移动手指 | 长按取消或按系统手势规则处理；不得意外启动重排 |
| DR-005 | 在其他 item 的拖动手柄长按 | 对应 item 成为唯一拖动源；ID 不得错配 |
| DR-006 | 在手柄边界、卡片边界和网格间距处分别按下 | 命中结果稳定，不得把相邻 item 误识别为拖动源 |
| DR-007 | 在搜索、非 ALL 筛选、批量选择状态尝试拖动 | 不启动排序；列表内容和顺序不改变 |

### B. 首项向下移动（最高优先级）

准备至少 30 个 item，记录初始顺序。所有操作均从第一个 item 的拖动手柄开始。

| ID | 操作 | 通过标准 |
|---|---|---|
| DR-101 | 长按首项，向下移动约 2–4 dp 后停留 1 秒，再释放 | 不应因微小位移突然跳过多个 item；不得触发无界自动滚动 |
| DR-102 | 长按首项，向下移动约 8–12 dp 后停留 1 秒 | 列表不得在手指静止时持续加速滚动；位置变化必须符合边缘自动滚动规则 |
| DR-103 | 首项缓慢向下移动，每次移动约 4–8 dp，间隔 80–150 ms | item 应逐步经过目标位置，不得突然跨越 7–10 个条目 |
| DR-104 | 首项以连续匀速向下移动，穿过第二、第三、第四项 | 排序位置与手指穿越的目标一致，不因列表重新布局重复触发多次重排 |
| DR-105 | 首项快速向下移动到第 5 项附近后停住 | 不得继续自行跳到第 10 项或更后位置 |
| DR-106 | 首项在一个目标 item 中心附近小幅上下抖动 | 不得在相邻 item 之间反复振荡或连续改变顺序 |
| DR-107 | 首项向下拖动跨越多行网格 | 按屏幕实际落点重排；不能只按线性 index 猜测列/行 |
| DR-108 | 首项移动到列表中部后立即反向向上 | 应及时响应方向反转，不得继续沿旧方向滚动 |
| DR-109 | 首项移动到目标 item 的上半区、中心线、下半区分别释放 | 插入前后规则稳定、边界一致，无随机 off-by-one |
| DR-110 | 首项拖到末项之后再释放 | 首项成为末项；无丢失、重复或 ID 变化 |

### C. 微小移动与自动滚动边界

| ID | 操作 | 通过标准 |
|---|---|---|
| DR-201 | 在列表中央长按任意 item，向下微移但不接近视口边缘 | 不应启动自动滚动 |
| DR-202 | 将拖动指针缓慢接近底部热区边界，分段停留 | 滚动速度应平滑增加，不得在刚进入热区时突然达到最大速度 |
| DR-203 | 指针停留在底部热区 0.5 秒 | 列表向下连续滚动，速度有上限；item 目标同步更新 |
| DR-204 | 指针停留在底部热区 2 秒 | 不得无限加速；不能跳过多个屏幕；不能丢失拖动源 |
| DR-205 | 指针从热区移回视口中部 | 自动滚动应立即停止，不得在手指离开热区后继续滚动 |
| DR-206 | 指针由底部热区移动到顶部热区 | 滚动方向平滑反转，无旧滚动任务残留 |
| DR-207 | 列表已到末尾仍停留在底部热区 | 到达边界后停止，不得持续消耗无效滚动或抖动 |
| DR-208 | 列表已到顶部仍停留在顶部热区 | 到达边界后停止 |
| DR-209 | 在自动滚动期间连续改变拖动方向 | 只允许一个有效边缘滚动循环；不得出现多个协程叠加 |
| DR-210 | 不同 density 设备执行同样的 dp 手势 | 体感速度应接近；不得出现按像素常量造成的设备间速度差异 |

### D. 拖动与列表布局一致性

| ID | 操作 | 通过标准 |
|---|---|---|
| DR-301 | 拖动首项时观察源卡片 | 源 item 隐藏但仍保留稳定布局占位，不应造成列表整体塌陷 |
| DR-302 | 连续拖动并触发多次重排 | 每个 ID 始终唯一；总数不变；内容与动作数据不丢失 |
| DR-303 | 拖动首项经过可见区边界 | LazyGrid 可见 item 更新正确；目标检测不依赖已离开视口的旧坐标 |
| DR-304 | 拖动中列表发生滚动 | 指针坐标、grid viewport 坐标和 item offset 必须处于同一坐标空间 |
| DR-305 | 拖动时发生重组/窗口尺寸变化 | 不得切换拖动源 ID；不应出现索引错乱 |
| DR-306 | 两列/三列网格中沿同列垂直移动 | 目标按实际 item bounds 判定 |
| DR-307 | 两列/三列网格中斜向移动 | 目标选择稳定，不因 x/y 单轴判断产生错误插入 |
| DR-308 | 拖动过程中横向切换分组页 | 拖动应安全取消或按既定策略结束；不得把一个分组的顺序写入另一个分组 |

### E. 释放、取消与恢复

| ID | 操作 | 通过标准 |
|---|---|---|
| DR-401 | 在有效目标位置正常松开 | 只提交一次 reorder；数据源顺序与 UI 一致 |
| DR-402 | 长按后不移动即松开 | 不写入无意义排序，不显示错误撤销记录 |
| DR-403 | 拖动到一半触发系统 pointer cancel | 清理拖动状态；不提交半成品顺序 |
| DR-404 | 拖动中切换应用/打开通知栏后返回 | 不残留拖动状态、滚动协程或隐藏 item |
| DR-405 | 拖动中旋转屏幕或改变窗口尺寸 | 不崩溃；按明确策略取消拖动并恢复可交互状态 |
| DR-406 | 完成排序后立即再次拖动同一 item | 第二次拖动正常启动，不继承前一次 pointer/target |
| DR-407 | 排序后立即点击 item、打开菜单、滚动列表 | 点击、菜单和普通滚动均恢复正常 |
| DR-408 | 排序后执行撤销 | 精确恢复拖动前顺序；不丢失 item 属性 |

## 4. 普通列表与非拖动交互回归

| ID | 操作 | 通过标准 |
|---|---|---|
| LS-001 | 在非手柄区域上下滑动 | LazyVerticalGrid 正常滚动，不启动重排 |
| LS-002 | 在手柄区域按下但未达到长按阈值就滑动 | 普通滚动/取消行为符合设计，无误触发拖动 |
| LS-003 | 列表快速 fling 到顶部/底部 | 无卡顿、空白、重复 item |
| LS-004 | 滚动到中部切换分组再切回 | 分组数据与滚动状态符合产品设定 |
| LS-005 | 搜索过滤后滚动 | 可见结果、空状态和筛选结果正确 |
| LS-006 | 批量选择、取消选择、删除、移动 | selection 与数据一致 |
| LS-007 | 添加、编辑、复制、删除、撤销 | 列表立即反映数据层变化 |
| LS-008 | 导入/导出 JSON | 顺序、动作、标题、分组和 ID 规则正确 |
| LS-009 | 长标题、超长动作说明、大字体 | item 高度与点击区域稳定，无布局溢出 |
| LS-010 | 快速连续点击菜单、编辑和关闭 | 不出现重复弹窗或状态残留 |

## 5. 自动化测试要求

自动化测试应使用 Compose UI Test 的 `performTouchInput` 注入真实 down/move/up 序列，并推进事件时间；不能用单纯调用排序 API 代替手势测试。

必须覆盖：
1. 首项长按启动、首项向下微移、首项缓慢逐项移动。
2. 首项跨多个 item 后停止，验证不会在静止时继续级联跳位。
3. 底部热区自动滚动、离开热区停止、到达列表末端停止。
4. 正常释放提交一次、取消不提交。
5. 拖动前后 ID 集合完全相等且无重复。
6. 重复发送同一目标坐标的 move 事件时，不能因为布局变化而级联重排。
7. pointer cancel 不提交临时顺序，并且立即恢复源 item 的显示与交互。
6. 拖动期间不存在 `symbol-manager-drag-preview` 节点。
8. 搜索/筛选/批量模式禁用拖动。
9. 多列布局与长列表覆盖。

对时间敏感的自动滚动测试，应固定 Compose test clock，并断言滚动偏移在给定时间窗口内的上限/下限；禁止只断言“滚动发生过”。测试还应输出拖动前后 ID 顺序、首可见 item index、首可见 item offset 和每段移动的时间/距离，便于定位跳位与过度滚动。

推荐命令：

```bash
./gradlew :zero-symbol-input-view-v2-compose:testDebugUnitTest
./gradlew :zero-symbol-input-view-v2-compose:connectedDebugAndroidTest
```

## 6. 手动验收与失败证据

DR-101 至 DR-110、DR-202 至 DR-210 必须在真机或触摸模拟器录屏。录屏从按下前开始，完整包含长按识别、移动路径、停留、边缘滚动、释放和最终列表。

每个失败记录：
- 设备/API/density/屏幕方向/字体缩放；
- commit SHA、符号数量、网格列数；
- 起始 item ID、手指 down 坐标、每段 move 坐标和时间、up/cancel 时间；
- 发生跳位时的 item 顺序、可见 item bounds、滚动偏移；
- 复现次数/总次数；
- 原始录屏和测试日志。

**通过条件：** 所有自动化测试通过；DR-101 至 DR-110 与 DR-201 至 DR-210 在目标设备上通过；不存在首项突然跨越多个 item、微小移动导致持续极速滚动、离开热区后仍滚动、ID 丢失/重复或拖动状态残留。

## 7. 官方文档核对

- [Understand gestures — Jetpack Compose](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures)：自定义长按拖动、pointer event dispatch/hit-testing、事件消费与 `performTouchInput` 测试。
- [Drag composables — Jetpack Compose](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/drag-composables)：官方区分 Material 标准拖动组件、`draggable`、`draggable2D` 与自定义 pointer input；符号网格重排属于自定义 item-to-item reorder，并非 Material3 提供的现成 reorderable grid。
- [Swipe to dismiss or update — Material 3](https://developer.android.com/develop/ui/compose/touch-input/user-interactions/swipe-to-dismiss)：`SwipeToDismissBox` 是单个列表项的横向滑动更新/移除交互，不适用于跨 item 的二维网格重排；不能把它误当作拖动排序解决方案。
- [Lazy lists and grids — Jetpack Compose](https://developer.android.com/develop/ui/compose/lists)：使用 Lazy 布局、观察可见项与滚动状态、控制滚动位置。
- [LazyGridState API](https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/grid/LazyGridState)：`layoutInfo`、可见 item 与滚动状态。官方特别提示 `layoutInfo` 每次滚动/重新测量都会更新，不应不加控制地在 composition 中直接读取并引发重组循环。
- [LazyGridLayoutInfo API](https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/grid/LazyGridLayoutInfo)：`visibleItemsInfo`、`viewportStartOffset`、`viewportEndOffset` 和 viewport 尺寸。
- [Test your Compose layout](https://developer.android.com/develop/ui/compose/testing)：语义节点、用户操作、同步与时间控制。

官方原则与本项目的核对重点：优先采用高层手势 API；只有“长按后拖动”这类组合手势才需要自定义 pointer input；自定义处理必须明确 hit-test、事件消费和取消路径。LazyGrid 的 item offset 是布局信息，使用时必须与 pointerInput 的坐标空间一致；自动滚动应受视口边界、帧时间和速度上限约束。
