# GV1.0 界面清点表（B0 基线冻结）

清点日期：2026-12-27
基线：main `1ab7faf`（1.8.1 公测版）
统计命令：`python3 scripts/gv10_inventory.py .`

## 一、存量快照

| 项目 | 数值 |
|---|---|
| 旧界面包（`ui/account`、`controller`、`download`、`manage`、`multiplayer`、`setting`、`version`、`main`） | 103 文件 / 21,237 行 |
| 新界面包 `com.tungsten.fcl.gclui` | 34 文件 / 7,819 行 |
| 布局 XML 总数 | 201 |
| 旧界面专属布局（含 `<include>` 闭包） | 91（G2 目标：0） |
| 非旧界面布局（fcllibrary 对话框、游戏内浮层、系统 Activity 等） | 104 |
| 无引用布局（待核） | 7：`dialog_world_name`、`fragment_runtime`、`item_about`、`item_about_desc`、`item_spinner_dropdown`、`ui_main`、`ui_version` |
| JVM 单测 `@Test` | 71（11 个测试文件） |
| 仪器测试 androidTest `@Test` | 171（25 个文件，从未接入 CI） |

## 二、可达屏清点（从主界面入口能走到）

### A. 新界面（保留，按 v1.9-ios27 概念稿改版）

| # | 屏幕 | 入口 | 现状 | 目标（GV1.0） | 备注 |
|---|---|---|---|---|---|
| A1 | 游戏（首页）`GclHomeUI` | 底部页签 0 | 新 | 概念稿「游戏」页 | — |
| A2 | 版本 `GclVersionsUI` | 底部页签 1 | 新 | 概念稿「版本」页 | — |
| A3 | 站点 `GclSitesUI` | 底部页签 2 | 新 | 概念稿「站点」页 | — |
| A4 | 我的 `GclMeUI` | 底部页签 3 | 新 | 概念稿「我的」页 | 页内入口逐个改指新页 |
| A5 | 账号 `GclAccountPage` | 我的 → 头像 | 新 | 概念稿「账户」页 | — |
| A6 | 外观与贴图 `GclLookPage` | 我的 → 外观与贴图 | 新 | 概念稿「外观与贴图」3D 绘画 | — |
| A7 | 键位 `GclKeysPage` | 我的 → 键位布局 | 新 | 概念稿「键位」 | 页内「控制器」入口现跳旧 `ControllerUI` |
| A8 | 设置 `GclSettingsPage` | 我的 → 设置 | 新 | 概念稿「设置」 | 6 处入口现跳旧 `SettingUI` |
| A9 | 设置主页 `GclSettingsHomePage` | 设置页入口 | 新 | 合并进概念稿「设置」 | 「更多系统设置」现跳旧 `SettingUI` |
| A10 | 外观 `GclAppearancePage` | 我的 → 外观 | 新 | 统一新样式 | — |
| A11 | 模组 `GclModsPage` | 版本详情 → 模组 | 新 | 概念稿「模组管理」 | — |
| A12 | 版本详情 `GclDetailPage` | 版本列表点按 | 新（有占位） | 概念稿「版本详情」 | 「光影」只是 toast 占位；「存档」「日志与崩溃报告」都跳 `openFolders()`；「删除实例」跳旧 `ManageUI` |
| A13 | 启动面板 `GclLaunchSheet` | 版本列表启动 | 新 | 概念稿三档 detent 启动面板 | — |

### B. 旧界面仍可达（GV1.0 全部替换成新页并删旧码）

| # | 屏幕 | 入口 | 现状 | 目标（GV1.0） | 待删 |
|---|---|---|---|---|---|
| B1 | 下载 / 下载管理 `DownloadUI` | 我的 → 下载管理；版本页下载入口 | 旧 FCL 界面 | 下载与日志 | `ui/download/**` 界面类与旧布局 |
| B2 | 管理版本 `ManageUI` | 我的 → 管理版本 | 旧 FCL 界面 | 版本详情 + 模组管理 + 版本设置 | `ui/manage/**` 界面类与旧布局 |
| B3 | 控制器 `ControllerUI` | 键位页内入口 | 旧 FCL 界面 | 新键位页 | `ui/controller/**` |
| B4 | 多人游戏 `MultiplayerUI`（`GclMultiplayerLegacyPage` 包壳） | 我的 → 多人游戏 | 壳新内旧 | 新多人页 | `ui/multiplayer/**`、`GclLegacyPages.kt` 中对应页 |
| B5 | 设置 `SettingUI` | 新设置页 6 处入口；我的 → 关于 | 旧 FCL 界面 | 设置 + 关于 | `ui/setting/**` |
| B6 | 账号（旧）`AccountUI` | 旧入口残留 | 旧 FCL 界面 | 账户 | `ui/account/**` |
| B7 | 文件夹 `GclFoldersUI`（`GclFoldersLegacyPage` 包壳） | 我的 → 文件夹 | 壳新内旧 | 文件夹管理 | `GclFoldersUI.kt`、`GclLegacyPages.kt` |
| B8 | 版本与模组 `GclExtrasUI`（`GclExtrasLegacyPage` 包壳） | 版本与模组入口 | 壳新内旧 | 版本与模组 | `GclExtrasUI.kt`、`GclLegacyPages.kt` |
| B9 | 全版本 `GclVanillaUI`（`GclVanillaLegacyPage` 包壳） | 全版本入口 | 壳新内旧 | 版本页筛选（全部版本） | `GclVanillaUI.kt`、`GclLegacyPages.kt` |
| B10 | 关于 GCL | 我的 → 关于 | 旧 `SettingUI` tab 4 | 设置 → 关于 | 随 `SettingUI` 删除 |

### C. 不可达死代码（可直接删）

| 文件 | 说明 |
|---|---|
| `ui/main/MainUI.java` | 原主界面首页，已被 `GclHomeUI` 取代，`UIManager` 不再引用 |
| `ui/version/VersionUI.java` | 原版本页，已被 `GclVersionsUI` 取代，`UIManager` 不再引用 |
| 7 个无引用布局 | 见 §一 |

## 三、旧界面页内部子页清点（B2 迁移时逐项对照新页）

| 旧页 | 内部标签/子页 |
|---|---|
| 下载 `DownloadUI` | 游戏、整合包、模组、资源包、世界、光影、收藏 7 个标签；子页：版本安装与安装信息、整合包选择/本地整合包/远程整合包、远程模组详情/版本/下载页 |
| 管理 `ManageUI` | 游戏设置、管理、安装器、模组、世界、资源包、光影 7 个标签；子页：模组信息/更新/回滚、整合包信息与文件选择、世界信息/导出、版本设置 |
| 设置 `SettingUI` | 全局管理、启动器设置、插件、关于 4 个标签 + 游戏设置（复用 `VersionSettingPage`） |
| 控制器 `ControllerUI` | 信息、下载、仓库、管理页、上传页、历史版本、截图 |
| 账号 `AccountUI` | 微软 OAuth、离线、角色选择、authlib-injector 服务器列表与添加 |
| 多人 `MultiplayerUI` | 主机、加入、反馈、EasyTier |
| 版本 `ui/version` | 版本列表/ViewModel/重命名/复制/删除/整合包选择（部分数据层可能被新页复用，删前核对） |

## 四、待删清单（B2 分批执行，先迁后删）

- 目录：`FCL/src/main/java/com/tungsten/fcl/ui/{account,controller,download,manage,multiplayer,setting,version,main}` 下界面类（103 文件、21,237 行中扣除新页复用的 ViewModel/数据类后删除）
- 新壳旧页：`gclui/GclLegacyPages.kt`（整文件）、`gclui/GclFoldersUI.kt`、`gclui/GclExtrasUI.kt`、`gclui/GclVanillaUI.kt`
- 旧界面专属布局：91 个（`scripts/gv10_inventory.py` 输出闭包清单为准）
- 旧布局白名单：**0 个**（104 个非旧界面布局本来就不属旧界面；若 B2 发现有必须保留的，逐条写进本表并报 S）
- 删除后 G2 判定：`python3 scripts/gv10_inventory.py .` 输出「G2 布局判定: PASS」

## 五、迁移顺序（B2 分 2 小批）

- B2a：B1 下载与日志 → B2 管理版本（拆 3 页）→ B5 设置与关于 → B6 账号
- B2b：B3 控制器/键位 → B4 多人游戏 → B7 文件夹 → B8 版本与模组 → B9 全版本
- 每页完成三件事：新页实现 → 入口切换 → 删旧类与旧布局 → 跑云手机截图对比概念稿