# GCL 测试体系（GV1.0 起生效）

制定日期：2026-12-27
基线：main `1ab7faf`

## 一、四级测试

| 级 | 名称 | 怎么跑 | 1.8.1 基线 | GV1.0 门槛 |
|---|---|---|---|---|
| L1 | JVM 单测 | CI：`./gradlew :FCL:testFordebugUnitTest -Darch=arm64 --no-daemon` | 11 个测试文件 / 71 项，全过 | ≥ 120 项，全过 |
| L2 | 仪器测试 androidTest | CI 模拟器：API 35 x86_64 跑 `connectedDebugAndroidTest` | 25 个文件 / 171 项，从未接入 CI | 接入 CI 并跑绿 |
| L3 | 云手机主流程 | 网易云手机装官方包，`adb` 驱动，固定 10 步 | 未走通（1.8.0 只到渲染全景） | 10 步全过，截图＋录屏留证 |
| L4 | 真机／桌面实装 | 人工 | 未做 | 非硬门槛，做了如实写，没做进「未验证」 |

## 二、环境事实（B0 实查）

- 云主机 vm：2 vCPU / 4 GB，**无 `/dev/kvm`**，且无 JDK17 / Android SDK → 本地不能编译、不能跑安卓模拟器，编译只走 GitHub Actions。
- GitHub Actions：`gcl-release.yml`、`gcl-lite-release.yml` 用 `ubuntu-latest`，`gcl-desktop-msi.yml` 用 `windows-latest` / `macos-latest`。
- L2 方案：在 ubuntu runner 上用 `reactivecircus/android-emulator-runner`（GitHub 托管 runner 带 KVM 虚拟化）；B4 批首次接入时验证，若 runner 不支持则降级为云手机 `adb shell am instrument` 直跑。
- L3 云手机：网易云手机（账号与实例由 S 侧提供），通过 adb 连接；本机 vm 连不到，L3 走查在能连云手机的机器上执行并回传证据。

## 三、L3 云手机固定 10 步

1. `adb install -r GCL-<版本>-arm64-v8a.apk`，记录 versionName / versionCode
2. 冷启动 → 开屏自检 → 点按跳过 → 主界面（截图）
3. 底部 4 页签逐个切换（4 张截图）
4. 版本页：下载一个原版版本到完成（截图）
5. 我的 → 管理版本 → 新建／选择实例（截图）
6. 启动面板：三档拖动与吸附，点启动（截图）
7. 进游戏到主菜单、可见世界列表；有条件进世界（截图）
8. 下载与日志、模组管理、外观与贴图、版本设置、键位、设置、关于逐页打开（每页截图）
9. 每页按返回逐级退回主界面，无崩溃无卡死
10. 杀进程重开：版本、账号、设置数据仍在（截图）

留证：每步 PNG ＋ 全程 MP4，存 `evidence/云手机-<日期>/`，文件名带步骤号；附带 `device.txt`（机型、Android 版本、分辨率）。

## 四、缺陷分级

| 级别 | 定义 | 处置 |
|---|---|---|
| P0 | 崩溃、进不了游戏、数据丢失 | 停发，必修 |
| P1 | 主流程不可用、中英缺译、界面不统一 | 发布前必修 |
| P2 | 样式细节、动效手感 | 记进未完成清单，不挡发布 |

## 五、发版门禁（与《GV1.0-完整最终详细计划》一致）

- 出包前：L1 全过 + 版本号一致性检查；
- 出包后发布前：L3 云手机 10 步全过；
- L2 接入 CI 后：每次出包跑绿；
- 任一不过不得打 tag、不得发 Release。