# GV1.0 B1 工作记录（设计系统与壳，进行中）

更新：2026-12-27

## 一、B1 目标（与《GV1.0-完整最终详细计划》一致）

- v1.9-ios27（iOS 27 Terminal）令牌落地；
- 开屏 Terminal 自检（按真实检查项，条数不固定，未过项 `[FAIL]` 可点处理）；
- 4 tab 壳；
- 10 项特效可演示；
- G1 门禁：ui-check 0 FAIL、深浅主题截图、单测过。

## 二、本轮已落地（代码已提交，待 CI 验证）

| 文件 | 内容 |
|---|---|
| `gclui/GclSelfCheckModel.kt` | 新增 `GclTerminal` 令牌（背景 #000000、面板 #0B0B0D、发丝线、[OK] #3DDC97 / [WARN] #FFD60A / [FAIL] #FF453A / [INFO] 60% 白、等宽字形、圆角与间距阶梯、弹簧 k=300/c=26）；`GclCheckItem` 与格式化/汇总纯逻辑（不依赖 Android） |
| `gclui/GclMotion.kt` | 新增 `springTo` 物理弹簧（k/c 可调，定步长 1/240s 积分，支持带初速度、可打断不回跳） |
| `gclui/GclTabBar.kt` | 特效 02「弹簧标签丸」：选中胶囊改为 k=300 / c=26 弹簧滑行（带方向初速度 520dp/s），布局回调不重启动画 |
| `gclui/GclSelfCheck.kt` | 开屏自检视图 `GclSelfCheckView`：黑底等宽日志逐行刷出，点按跳过，刷完淡出；`collect()` 生成真实检查项：设备、数据目录、数据目录可写、日志目录、LWJGL、Caciocavallo、Java 运行时 21、JNA、MioLibPatcher、MioLaunchWrapper、插件目录、配置、可用空间（条数随机器变化） |
| `activity/MainActivity.kt` | 首次进入主界面（`savedInstanceState == null`）挂自检视图；`[FAIL]` 项点按调 `GclRouter.openFolders()` 进文件夹页处理；`onDone` 移除视图 |
| `src/test/.../GclSelfCheckModelTest.kt` | 5 个 JVM 用例：标签与行格式、通过/警告/失败统计、条数不固定、字节可读、颜色映射 |
| `docs/GV1.0-决策记录.md` | 收录 2026-12-27 S 拍板的四项待定小项 |

## 三、尚未落地（B1 剩余）

- 10 项特效其余 8 项按概念稿逐项落地与演示入口：透镜跟随、滚动收起与折叠大标题、共享元素转场、玻璃菜单形变、三档 detent 启动面板、滑块拉伸与动量、开关过冲弹簧、左缘滑动返回；
- 深浅双主题令牌（现 `GclTheme.dark()` 恒为深色，需补浅色）；
- 4 tab 壳按 Terminal 令牌统一换肤；
- ui-check 0 FAIL 与深浅主题截图（需真机/模拟器，走 CI 模拟器或云手机截取）。

## 四、验证状态（诚实记录）

- 本地 vm 无 Android SDK / 无 KVM，不能本地编译；本轮靠 GitHub Actions `gcl-release.yml`（workflow_dispatch）跑 `:FCL:testFordebugUnitTest` 与 `assembleRelease` 验证能否编译通过。
- 验证结果：2026-12-27 运行 51989667135（main `964e715`）Unit tests ✓、Build arm64-v8a release APK ✓（结论 success）。弹簧标签丸改动待下一轮 CI 验证。