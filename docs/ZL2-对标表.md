# ZL2 对标表（B0 实物核对）

核对日期：2026-12-27
基线：main `1ab7faf`（1.8.1 公测版）
方法：每项在仓库找实物（类名/方法/资源），标「有／半成品／缺／两套并存」；不是听说法。

ZL2 侧口径：Zalith Launcher 2，公开资料显示为 PojavLauncher 内核 + Jetpack Compose + Material 3 界面，支持模组与整合包下载安装、渲染器、自动备份等（来源：opensourceplaystore.com/app/zalith-launcher-2/、sourceforge.net/projects/zalith-launcher-2.mirror/、87g.com/az/204925.html）。

| # | 功能 | ZL2（公开资料） | GCL 1.8.1 实物依据 | 结论 | GV1.0 动作 |
|---|---|---|---|---|---|
| 1 | 启动内核 | PojavLauncher 内核 | FCL 1.3.5.3 内核（`fclcore`、`fclauncher`、`LWJGL`） | 有（不同路线） | 不换内核；修缺陷 |
| 2 | 微软账号 | 支持 | `ui/account/OAuthAccountLoginDialog.java`、`MicrosoftAccountSkinDialog.kt` | 有（旧界面） | B2 迁到新「账户」页 |
| 3 | 离线账号 | 支持 | `ui/account/CreateAccountDialog.kt`、`ClassicAccountLoginDialog.kt` | 有（旧界面） | 同上 |
| 4 | 自定义认证服务器 | 支持 | `AddAuthlibInjectorServerDialog.java`、`ServerListAdapter.java`、`authlibInjector` 相关 28 个文件 | 有（旧界面） | 同上，B3 云手机验一次登录 |
| 5 | 版本下载（原版／快照／旧版） | 支持 | `ui/download/version/`（`DownloadListViewModel`、`RemoteVersionListAdapter`、`VersionInstallPage`、`VersionInstallInfoPage`） | 有（旧界面） | B2 迁到「下载与日志」 |
| 6 | 模组加载器安装（Forge／NeoForge／Fabric／Quilt／OptiFine） | 支持 | `InstallerListPage.java`；`neoforge` 40 文件、`quilt` 39、`optifine` 32 | 有（旧界面） | 同上 |
| 7 | 整合包（含 Modrinth mrpack） | 支持 | `ModpackHelper.java`（`ModrinthModpackProvider`）、`ModpackPage`、`ModpackInstaller`、`ModpackUpdateTask`、`ModpackSelectionPage` | 有（旧界面） | 同上；B3 云手机装一个整合包 |
| 8 | 模组管理（启用／禁用／搜索／元数据） | 支持 | `ui/manage/ModListPage.java`、`GclModsPage.kt`（新页） | 有（新页已有） | 新页补齐启用/禁用/搜索 |
| 9 | 资源包／光影／数据包管理 | 支持 | `ResourcePackListPage`、`ShaderPackListPage`、`DatapackListPage` | 有（旧界面） | B2 迁到版本详情 |
| 10 | 渲染器选择 | 支持（渲染器系统） | `RendererManager.kt`、`RendererPlugin.kt`、`RendererSelectItemAdapter`、`dialog_renderer_select` | 有（旧界面内设置） | 版本设置新页中保留 |
| 11 | 键位／控制器编辑 | 支持 | `ui/controller/**`（`ControllerManagePage`、`EditableControllerListAdapter` 等 12 文件） | 有（旧界面） | B2 迁到新「键位」页 |
| 12 | 多人联机（Terracotta／EasyTier） | — | `ui/multiplayer/MultiplayerUI.java`（主机／加入／反馈／EasyTier） | 有（旧界面） | B2 新多人页 |
| 13 | 存档管理 | 有 | `ui/manage/WorldListPage`、`WorldInfoPage`、`WorldExportDialog` | 有（旧界面） | B2 迁新页；修 `GclDetailPage`「存档」跳文件夹的占位 |
| 14 | 自动备份 | 有（自动备份） | 仅找到配置导出（`GclV16.configBackupDir`，`gcl/backup`）、迁移前 zip（`GclV17.migrateTo`）；**没有启动前自动备份世界** | **缺** | B3 新增：启动前自动备份世界 + 手动还原 |
| 15 | 日志与崩溃报告导出 | — | `LogExporter.java`（导出 zip）、`CrashGuard.java` 导出 crash-report zip 有；但 `GclDetailPage`「日志与崩溃报告」只调 `openFolders()` | 半成品（入口占位） | B3 新「下载与日志」页接上导出 |
| 16 | 崩溃自愈／安全模式 | — | `CrashGuard.java`：连续失败到阈值写 `safe_mode.flag`；`SplashActivity.showSafeModeDialog()`；`PatchManager` 安全模式跳过补丁注入 | 有（渲染器禁用待核） | B3 补「安全模式禁渲染器插件」并云手机造一次失败验证 |
| 17 | 外观与贴图（皮肤／披风／3D 绘画） | 皮肤／披风 | `GclLookPage.kt`（3D 绘画，新） | 有（新） | 统一新样式 |
| 18 | Java 运行时按需下载 | — | `RuntimeFragment.kt` 调 `RuntimeUtils.installJavaRemote`（JRE8/17/25）；`SplashActivity` 检测 | 有 | 保持；B3 云手机核验一次 |
| 19 | 安装包与桌面端 | — | `.github/workflows/gcl-release.yml`、`gcl-lite-release.yml`、`gcl-desktop-msi.yml`；桌面端 1.8.1 已出 MSI/便携/DMG | 有 | B5 版本号同步 GV1.0（界面不大改） |
| 20 | 中英双语 | — | `assets/gclui_i18n_en.tsv` 312 条；含变量拼接串 76 条未译 | 半成品 | B3 补 76 条，英文系统 0 未译 |
| 21 | 统一界面 | Compose + Material 3 单套 | 新界面 4 页签 + 6 旧页并存（见《GV1.0-界面清点表》） | 两套并存 | B1/B2 统一到 v1.9-ios27 并删旧码 |
| 22 | 自动更新／版本检查 | — | `upgrade/` 目录有；`GclLatestSave` 等 | 有 | 保持 |

## 结论

- **已有但住在旧界面里的功能**：微软／离线／认证服务器、版本下载与安装器、整合包、资源包／光影／数据包、渲染器选择、键位编辑、多人联机、存档管理、Java 运行时下载。→ B2 迁移即可，不重做。
- **真正缺的功能**：① 启动前自动备份世界（B3 新增）；② 安全模式禁渲染器插件（B3 补）。
- **半成品要收口**：① 版本详情「日志与崩溃报告」「光影」占位（B3 接实）；② 英文 76 条拼接串（B3 补）；③ 设置新旧两套（B2 收成一套）。
- **不做的**：不换 Pojav 内核；不做 ZL2 同款 Compose 重写（按 S 已定概念稿走原生 GclUI）。