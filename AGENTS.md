# AGENTS.md

## 适用范围与优先级

- 本文件适用于整个仓库；子目录存在更具体的 `AGENTS.md` 时，以距离目标文件最近的规则为准。
- 先理解用户当前请求、相关实现和现有差异，再做最小范围修改；不要顺手重构、改名或扩展未要求的功能。
- 用户当前请求与本文件冲突时，以用户当前请求为准，并在交付说明中指出取舍。

## 工作区与 Git 安全

- 开始修改前先检查 `git status --short` 和相关 `git diff`，识别并保留用户已有的未提交改动。
- 不得使用破坏性的 `git reset`、`git checkout`、`git clean`、强制覆盖或类似操作清理工作区。
- 不修改 `local.properties`；不得在命令、补丁、日志或回复中输出其内容以及其中的 SDK 路径、密钥或其他敏感信息。
- 不覆盖、回退或格式化与当前请求无关的文件。若用户改动与目标文件重叠，应在保留其意图的前提下做增量修改。
- 完成修改后，先向用户报告变更内容与验证结果。除非用户在当前请求中明确授权，否则不执行 `git add`、`git commit` 或 `git push`。
- 即使用户授权 Git 操作，也要先核对精确文件范围；不得把无关的用户改动一并暂存或提交。

## 文案与本地化

- 禁止硬编码任何面向用户的字符串，包括按钮、标题、提示、Toast、Dialog、通知、无障碍描述和错误文案。
- Composable 中使用 `stringResource(R.string.xxx)`；非 Composable 或持有应用上下文的代码使用 `appContext.getString(R.string.xxx)`。带动态内容时使用字符串资源格式参数，不用字符串拼接绕过本地化。
- 新增或修改字符串时，必须同步维护以下三个文件，并保持 key 集合、占位符数量与类型一致：
  - `app/src/main/res/values/strings.xml`
  - `app/src/main/res/values-zh/strings.xml`
  - `app/src/main/res/values-zh-rTW/strings.xml`
- UI 规范中的资源目录同样以这三个实际目录为准；不得照搬其他工程的包名、资源限定符或文件路径。

## 实现约束

- 遵循现有 Kotlin、Compose、ViewModel、数据层和 miuix 组织方式，优先复用仓库已有组件与依赖。
- miuix 当前使用 `0.9.5-rc08`，相关模块统一版本，直接从 Maven Central 拉取。与此版本配套的 Compose 为 `1.13.0`，Kotlin 为 `2.5.0`，AGP 为 `9.5.3`，Gradle 为 `9.9.4`，编译 SDK 为 37.2。升级时核对实际发布版本及 API，并同步维护本节。新版 miuix-nav 的内联 API 使用 JVM 21，Java 与 Kotlin 编译目标保持 21。
- UI 变更必须遵循下方 UI 规范：二级页顶栏适配手机与宽屏，长列表保持 Lazy item 粒度，复杂多行卡片拆成独立的 Lazy item 并拼接为连续卡片。
- 文档中引用实现时，必须先核对当前仓库；已有实现使用 `app/src/main/java/com/neoruaa/xhsdn/` 下的真实路径，不存在的组件改写为行为要求，不得保留其他工程的包名或创建无关空壳组件。
- 下方 UI 规范已按当前项目结构调整；后续若目录或组件迁移，应同步更新引用，但不得擅自放宽行为与性能约束。
- 不无故增加依赖、模块、抽象层或兼容分支。确需新增时，应说明原因并验证对 `minSdk 24` 的兼容性。
- 协程、下载、文件与 MediaStore 操作必须正确处理取消、异常和资源释放；不要吞掉异常或把失败误报为成功。
- Flow 在 Compose 层使用 `collectAsStateWithLifecycle()`；列表必须提供稳定 key，并避免把大型多行内容塞进单个 Lazy item。
- 保持代码标识符、代码注释、日志和建议的 commit message 为英文；面向用户的说明与本文件使用中文。

## 验证与交付

- 根据改动范围执行最小但充分的验证。至少运行 `git diff --check`；Kotlin/Compose 改动优先运行 `./gradlew :app:compileDebugKotlin`，逻辑改动再运行相关测试。
- 涉及交互、布局、权限、文件保存或系统 Intent 的变更，应在可用的模拟器或真机上验证对应流程；无法运行时必须明确说明未验证项，不得推测为通过。
- 不得自行启动无头 AVD。用户指定安装到实机并亲自验收时，只覆盖安装并核对包信息，界面验收留给用户。
- 最终报告应包含：修改文件、关键行为变化、实际执行的验证命令及结果、尚未验证的风险。未经当前请求授权，不附带执行 Git 写操作。
## UI 规范

UI 设计、组件选型、材质采样、布局安全区、弹层、导航与验收统一遵循官方 [miuix-skills](https://github.com/compose-miuix-ui/miuix-skills)（对应 `miuix 0.9.5-rc08`）。以下仅补充 skill 未覆盖的项目特有约定：

- **共享 UI 封装**：位于 `app/src/main/java/com/neoruaa/xhsdn/ui/`（`MiuixComponents.kt`、`MiuixOverlays.kt`、`AdaptiveUi.kt`、`MiuixEffects.kt`、`GroupedCardItems.kt`）。项目内可复用 Composable 的第一可选参为 `modifier: Modifier = Modifier` 并应用到根节点。
- **路由与多 Activity 入口**：主导航集中于 `MainActivity.kt` 的 `miuix-nav` 与 `ui/navigation/AppRoute.kt`；保留的独立 Activity（`SettingsActivity`、`DetailActivity`、`WebViewActivity`）必须复用同一套主题、宿主配置与共享 UI 封装，二级页面签名禁止传 `bottomPadding: Dp`。
- **WebView 硬件渲染例外**：WebView 容器禁用 `squircleClip` / `squircleSurface`（其离屏 shader mask 在部分 Android 16 设备上会导致 WebView Vulkan draw functor 崩溃），保留普通 `clip(RoundedCornerShape(...))`。
- **视觉、反馈与状态**：
  - 轻量反馈统一使用 Toast 与字符串资源；颜色优先取 `MiuixTheme.colorScheme.*`，禁止在屏幕代码中硬编码 `Color(0xFF...)` / `Color.White`。
  - 媒体详情与选择性下载瀑布流保持双栏视觉平衡与懒加载；长设置列表禁止把多行内容塞进单个 `item { Card { ... } }`。
  - Flow 在 Compose 层统一使用 `collectAsStateWithLifecycle()`，`UiState` 保持不可变；未实际引入 immutable collections 前不使用 `ImmutableList` / `ImmutableMap`。
