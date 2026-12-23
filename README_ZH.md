<div align="center">
  <img src="logo/logo.png" alt="GooseRelayVPN 标志" width="112" height="112" />

  <h1>GooseRelayVPN Android 客户端</h1>
  <p><strong>GooseRelay-HN 版</strong> — 基于 Kotlin 与 Jetpack Compose 构建的现代 Android 客户端，底层搭载上游 GooseRelayVPN Go 核心与进程内 gVisor TUN 桥接。</p>

  <p>
    <a href="https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient/actions/workflows/android-ci.yml">
      <img src="https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient/actions/workflows/android-ci.yml/badge.svg" alt="Android CI" />
    </a>
    <a href="https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient/actions/workflows/go-test.yml">
      <img src="https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient/actions/workflows/go-test.yml/badge.svg" alt="Go Tests" />
    </a>
    <a href="LICENSE">
      <img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="License: MIT" />
    </a>
    <img src="https://img.shields.io/badge/Android-5.0%2B%20(API%2021%E2%80%9336)-3DDC84?logo=android&logoColor=white" alt="Android 5.0+" />
    <img src="https://img.shields.io/badge/Go-1.25%2B-00ADD8?logo=go&logoColor=white" alt="Go 1.25+" />
    <img src="https://img.shields.io/badge/Version-v1.7.1-0EA5E9" alt="应用与引擎版本" />
    <img src="https://img.shields.io/badge/Locales-EN%20%7C%20FA%20%7C%20ZH--CN%20%7C%20RU-6366F1" alt="支持语言" />
  </p>

  <p>
    <a href="README.md">English</a> | <a href="README_FA.md">فارسی</a> | <strong>简体中文</strong> | <a href="README_RU.md">Русский</a>
  </p>

  <p>
    <a href="#屏幕截图">屏幕截图</a> •
    <a href="#功能特性">功能特性</a> •
    <a href="#架构">架构</a> •
    <a href="#下载与安装">下载</a> •
    <a href="#快速开始">快速开始</a> •
    <a href="#配置参考">配置参考</a> •
    <a href="#从源码构建">构建</a> •
    <a href="#故障排查">故障排查</a>
  </p>
</div>

---

## 项目简介

**GooseRelayVPN Android 客户端（GooseRelay-HN 版）** 将 [GooseRelayVPN](https://github.com/kianmhz/GooseRelayVPN) 隧道生态带到 Android 平台，采用响应式、无障碍的 **Material 3 / Jetpack Compose** 界面，提供实时中继统计信息、多配置与订阅管理、二维码/JSON/深层链接工作流、局域网网络共享以及包括波斯语 RTL 在内的四种语言本地化。

流量在本地通过 SOCKS5 端点进入，使用每个配置独立的 `tunnel_key` 进行 **AES-256-GCM** 加密，经由 **Google Apps Script** 部署的 HTTPS 通道（域前置）传输，最后由运行 `goose-server` 的 **VPS** 出口服务器转发到目标地址。

### 上游关系与仓库范围

| 组件 | 说明 |
| :--- | :--- |
| **上游核心** | [`kianmhz/GooseRelayVPN`](https://github.com/kianmhz/GooseRelayVPN)（内置引擎 `v1.7.1`） |
| **Android 客户端仓库** | [`Hidden-Node/GooseRelayVPN-AndroidClient`](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient) |
| **桥接集成** | Go 核心 + `gVisor` netstack 通过 `gomobile` 编译为 `android/app/libs/gooserelayvpn.aar` |
| **应用包名 (Application ID)** | `com.gooserelay.gooserelayvpn` |

> **说明：** 本仓库专注于 Android 应用（`android/`）和 `gomobile` 桥接层（`mobile/`）。进行 Android 端开发时，请将上游 Go 核心（`internal/`）视为只读，且 Android 构建脚本不得修改 `go.mod` / `go.sum`。

---

## 屏幕截图

### 主页 — 连接生命周期

| 未连接 | 连接中 | 已连接（实时遥测） | 错误状态 |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/en/01_home_disconnected.png" width="210" alt="未连接" /> | <img src="screenshots/en/02_home_connecting.png" width="210" alt="连接中" /> | <img src="screenshots/en/03_home_connected.png" width="210" alt="已连接" /> | <img src="screenshots/en/04_home_error.png" width="210" alt="错误状态" /> |

### 核心页面

| 配置列表 | 结构化日志 | 全局设置 | 配置详情 |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/en/05_profiles_list.png" width="210" alt="配置列表" /> | <img src="screenshots/en/07_logs_populated.png" width="210" alt="日志页面" /> | <img src="screenshots/en/09_global_settings.png" width="210" alt="全局设置" /> | <img src="screenshots/en/10_profile_settings.png" width="210" alt="配置详情" /> |

<details>
  <summary><strong>更多界面（关于页面与空状态）</strong></summary>
  <br />

| 关于 | 配置（空） | 日志（空） |
| :---: | :---: | :---: |
| <img src="screenshots/en/11_info_screen.png" width="200" alt="关于页面" /> | <img src="screenshots/en/06_profiles_empty.png" width="200" alt="空配置状态" /> | <img src="screenshots/en/08_logs_empty.png" width="200" alt="空日志状态" /> |

</details>

<details>
  <summary><strong>原生 RTL 预览（波斯语 / فارسی）</strong></summary>
  <br />

| 主页（已连接） | 配置列表 | 日志 | 全局设置 |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/fa/fa_01_home_connected.png" width="200" alt="波斯语主页" /> | <img src="screenshots/fa/fa_02_profiles_list.png" width="200" alt="波斯语配置列表" /> | <img src="screenshots/fa/fa_03_logs_populated.png" width="200" alt="波斯语日志" /> | <img src="screenshots/fa/fa_04_global_settings.png" width="200" alt="波斯语全局设置" /> |

</details>

---

## 功能特性

### 连接与路由
- **双连接模式：** 支持全局 **VPN 模式**（Android `VpnService` + gVisor netstack）或 **PROXY 模式**（仅本地 SOCKS5 代理）。
- **gVisor TUN 桥接：** 纯 Go 用户态 TCP/IP 协议栈（`mobile/tun/gvisor_bridge.go`），已彻底移除旧版 `tun2socks` / FakeDNS。DNS（UDP/53）在**进程内**使用假 IP（`240.0.0.0/4`，对端 `198.18.0.2`）直接应答，TCP 流量通过回环 SOCKS5 转发并在出口节点远端解析域名。
- **AES-256-GCM 隧道加密：** 按配置独立设置 `tunnel_key`，通过 HTTPS 与可配置的 Google IP（`google_host`）及 SNI 列表进行域前置通信。
- **分应用代理（Split Tunneling）：** 支持**仅代理所选应用**（`INCLUDE`）或**绕过所选应用**（`EXCLUDE`）。
- **局域网网络共享：** 内置本地 **SOCKS5**（默认端口 `8090`）与 **HTTP**（默认端口 `8091`）代理服务器，支持可选用户名/密码认证（RFC 1929 / HTTP Basic，恒定时间比较）。
- **快捷设置磁贴：** 可直接从 Android 通知栏快捷开关连接或断开（`VpnTileService`）。
- **常驻前台通知：** 可选在通知栏实时显示上传/下载速率。

### 配置、订阅与导入导出
- **多配置管理：** 基于 **Room Database v6** 的创建、选择、编辑、分享与删除，支持自动迁移（`4 → 5 → 6`）。
- **订阅分组：** 支持导入 `http://` / `https://` 订阅链接（最大 2 MB，最多 5 次重定向），按订阅标签筛选配置并一键手动刷新。
- **深层链接与批量导入：** 支持通过剪贴板、Intent 或文件导入单条或多行 `goose-relay://` Base64 链接、裸 Base64 JSON 或原始 JSON。
- **二维码工作流：** 使用 ZXing 生成配置二维码，并通过内置 CameraX 扫码器（`ScannerActivity`）实时扫描导入。
- **JSON 与剪贴板工具：** 支持 `.json` 文件导入导出（含系统 `ACTION_VIEW` 关联）以及全局设置剪贴板导入导出（不包含共享凭据）。
- **自动保存：** 配置与全局设置修改自动持久化保存。

### 实时遥测与诊断
- **主页遥测面板：** 实时显示会话时长、上下行速率与总量、活跃连接数、会话数（开启/关闭）、轮询统计（成功/失败）、核心流量（出站/入站）、各账号状态（如 `acc#1:ok`）及 SOCKS5 地址。
- **结构化日志查看器：** 2,000 行环形缓冲区，支持 `All` / `Core` / `Android` 筛选、`Entries` / `Errors` / `Warnings` 统计、级别标签（`INFO`、`WARN`、`ERROR`）、自动滚动开关、分享与清空。

### 本地化、无障碍与兼容性
- **四语言本地化：** 英语（`en`）、波斯语（`fa`，完整 RTL）、简体中文（`zh-CN`）和俄语（`ru`），支持应用内语言切换（`AppLocalesMetadataHolderService` + `locales_config.xml`）。
- **TalkBack 无障碍：** Compose 页面全面配备语义标题、角色及本地化描述。
- **响应式设计系统：** 基于 `MdvTokens` 的深色优先 Material 3 设计系统，适配竖屏与宽屏布局。
- **广泛的 Android 兼容性：** 支持 **Android 5.0+（API 21）** 至 **Android 16（compileSdk/targetSdk 36）**，覆盖 `arm64-v8a`、`armeabi-v7a`、`x86_64` 与 `x86`。

---

## 架构

```mermaid
flowchart TB
    subgraph UI["Android 应用 (Kotlin · Jetpack Compose · Material 3 · Hilt)"]
        Screens["主页 · 配置 · 日志 · 设置 · 关于"]
        QR["ScannerActivity (CameraX + ZXing)"]
        Tile["快捷设置磁贴 (VpnTileService)"]
        DB["Room DB v6 (配置与订阅) + DataStore"]
    end

    subgraph SVC["Android 服务"]
        VpnSvc["GooseRelayVpnService (VpnService · Foreground SpecialUse)"]
        ShareSrv["SharingServer (LAN SOCKS5 :8090 / HTTP :8091)"]
    end

    subgraph BRIDGE["Go Mobile 桥接 (gooserelayvpn.aar / gomobile)"]
        MobAPI["mobile/mobile.go (StartClient · StopClient · StartTunGvisor · GetTunBandwidth)"]
        Tun["mobile/tun/gvisor_bridge.go (gVisor 用户态 TCP/IP 协议栈)"]
    end

    subgraph CORE["上游 GooseRelayVPN Go 核心 (internal/)"]
        Carrier["Carrier · AES-256-GCM 帧封装 · 请求合并 · 配额桶"]
        Socks["本地 SOCKS5 监听 (RFC 1928 / 可选 RFC 1929)"]
    end

    Screens --> DB
    Screens --> VpnSvc
    QR --> DB
    Tile --> VpnSvc
    VpnSvc --> ShareSrv
    VpnSvc -->|"TUN FD + 配置"| MobAPI
    MobAPI --> Tun
    Tun -->|"DNS (UDP/53) 进程内 Fake-IP"| Tun
    Tun -->|"TCP 经回环 SOCKS5"| Socks
    ShareSrv -->|"SOCKS5 隧道"| Socks
    MobAPI --> Socks
    Socks --> Carrier
    Carrier -->|"HTTPS 域前置"| GAS["Google Apps Script → VPS (goose-server)"]
```

---

## 页面与组件

| 页面 / 组件 | 路由 / 类名 | 功能说明 |
| :--- | :--- | :--- |
| **主页 (Home)** | `home` | 连接开关、会话计时、实时上下行速率与流量、核心中继统计（连接、会话、轮询、流量、账号状态）及 SOCKS5 地址 |
| **配置 (Profiles)** | `profiles` | 配置增删改查、订阅筛选标签与手动刷新、批量链接/JSON/剪贴板/二维码导入、分享/二维码导出及空状态 |
| **日志 (Logs)** | `logs` | 2,000 行结构化日志时间线，支持 `All` / `Core` / `Android` 筛选、统计计数、自动滚动、分享与清空 |
| **全局设置 (Settings)** | `settings` | 语言切换、连接模式（`VPN` / `PROXY`）、分应用代理、通知速率开关、局域网网络共享与剪贴板导入导出 |
| **配置详情 (Profile Settings)** | `profile_settings/{profileId}` | `debug_timing`、SOCKS5 地址/端口/认证、`google_host`、`sni`、`script_keys`、`tunnel_key`、`coalesce_step_ms`、`idle_slots_per_bucket` 及文件/剪贴板导入 |
| **关于 (Info)** | `info` | 项目概述、上游与客户端 GitHub 链接、应用版本及内置引擎版本 |
| **二维码扫描器** | `ScannerActivity` | 基于 CameraX + ZXing 的实时竖屏扫码器 |
| **快捷磁贴** | `VpnTileService` | 通知栏快捷开关，一键连接/断开 VPN |

---

## 下载与安装

1. 打开仓库的 [**Releases**](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient/releases) 页面。
2. 下载对应架构的签名发行版 APK（`GooseRelayVPN-HN-<version>-<abi>-release.apk`）：

| APK 变体 | 适用设备 |
| :--- | :--- |
| **`universal`** | **推荐**大多数用户使用 — 兼容所有受支持的 Android 设备 |
| `arm64-v8a` | 现代 64 位 ARM 手机与平板（体积更小） |
| `armeabi-v7a` | 较旧的 32 位 ARM 设备 |
| `x86_64` | 64 位模拟器及 x86_64 Chromebook/平板 |
| `x86` | 旧版 32 位模拟器 |

3. 在设备上安装 APK；如系统提示，请允许浏览器或文件管理器**安装未知应用**。

> 每次发布也会同步提供编译好的 `GooseRelayVPN-HN-<version>-release.aar` 库文件。

---

## 快速开始

> 连接前，请先按 [kianmhz/GooseRelayVPN](https://github.com/kianmhz/GooseRelayVPN) 准备好上游服务端环境：
> 1. 在具有公网 IP 的 VPS 上部署并运行 **`goose-server`**。
> 2. 将 **`apps_script/Code.gs`** 部署为 Google Apps Script Web 应用，获取 **Deployment ID**。
> 3. 运行 `scripts/gen-key.sh` 生成 64 位十六进制 **`tunnel_key`**。

### 方式 A — 手动创建配置
1. 打开**配置**标签页，点击 **`+`** 手动新增配置。
2. 在 **`script_keys`** 中逐行填入部署 ID（格式：`DEPLOYMENT_ID` 或 `DEPLOYMENT_ID|account`）。
3. 在 **`tunnel_key`** 中填入 64 位十六进制密钥（需与服务端一致）。
4. 按需保持或调整 **`google_host`**（默认 `216.239.38.120`）和 **`sni`** 列表。
5. 选中该配置，返回**主页**并点击电源按钮即可**连接**。

### 方式 B — 通过链接、二维码、JSON 或订阅导入
- **深层链接 / 批量导入：** 粘贴一条或多条 `goose-relay://` 链接、裸 Base64 JSON 或原始 JSON（以 `#`、`//` 或 `;` 开头的注释行会自动忽略）。
- **订阅 URL：** 在**配置**页添加 `http://` 或 `https://` 订阅地址，点击刷新图标（`↻`）手动同步。
- **二维码：** 使用内置 CameraX 扫码器扫描他人分享的配置二维码。
- **JSON 文件：** 直接使用 GooseRelayVPN 打开 `.json` 文件，或在**配置详情**中导入。

---

## 配置参考

### 配置 JSON 示例

```json
{
  "name": "My VPN Profile",
  "debug_timing": false,
  "socks_host": "127.0.0.1",
  "socks_port": 1080,
  "socks_user": "",
  "socks_pass": "",
  "google_host": "216.239.38.120",
  "sni": [
    "www.google.com",
    "mail.google.com",
    "accounts.google.com"
  ],
  "script_keys": [
    { "id": "REPLACE_WITH_DEPLOYMENT_ID", "account": "acct-a" }
  ],
  "tunnel_key": "REPLACE_WITH_64_HEX_CHARACTER_RANDOM_KEY",
  "coalesce_step_ms": 0,
  "idle_slots_per_bucket": 2
}
```

### 字段说明

| 字段 | 类型 | 默认值 | 说明 |
| :--- | :--- | :--- | :--- |
| `name` | string | `"Imported"` | 配置列表中的显示名称 |
| `debug_timing` | boolean | `false` | 是否开启耗时调试日志 |
| `socks_host` | string | `"127.0.0.1"` | 本地 SOCKS5 绑定地址 |
| `socks_port` | integer | `1080` | 本地 SOCKS5 端口（`1–65535`） |
| `socks_user` | string | `""` | 可选 SOCKS5 用户名（需与 `socks_pass` 成对填写） |
| `socks_pass` | string | `""` | 可选 SOCKS5 密码（需与 `socks_user` 成对填写） |
| `google_host` | string | `"216.239.38.120"` | 用于 HTTPS 域前置的 Google IP |
| `sni` | array / CSV | Google 域名 | TLS SNI 主机名（`www.google.com`、`mail.google.com`、`accounts.google.com`） |
| `script_keys` | array / string | — | Apps Script 部署 ID（`ID`、`ID\|account` 或 `{"id":"...","account":"..."}`） |
| `tunnel_key` | string | — | 64 位十六进制 AES-256-GCM 密钥（需与服务端一致） |
| `coalesce_step_ms` | integer | `0` | 上行合并延迟（毫秒；建议 `20–40` 以减少 Apps Script 调用，`0` 表示关闭） |
| `idle_slots_per_bucket` | integer | `2` | 每个桶的下载并发槽位数（`1–3`；单部署账号建议设为 `1`） |

### 全局设置默认值

| 设置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| **连接模式** | `VPN` | `VPN`（gVisor TUN）或 `PROXY`（仅 SOCKS5） |
| **分应用代理** | 关闭 | 模式：`仅所选应用`（`INCLUDE`） / `排除所选应用`（`EXCLUDE`） |
| **通知栏速率** | 开启 | 在前台通知中实时显示上传/下载速率 |
| **LAN 共享 SOCKS5 端口** | `8090` | 限制范围 `1025–65535`（非 root Android 限制） |
| **LAN 共享 HTTP 端口** | `8091` | 限制范围 `1025–65535`（非 root Android 限制） |
| **LAN 共享认证** | 可选 | 启用时必须同时填写用户名和密码 |

### 支持的导入格式与协议
- **配置 URI 协议：** `goose-relay://`（Base64 编码的 JSON 载荷）
- **订阅源：** `http://` 与 `https://` 链接（最大 2 MB，最多 5 次重定向；仅手动刷新）
- **配置文件：** `.json` 配置文件（支持 `ACTION_VIEW` 或文件选择器）

---

## 从源码构建

### 环境要求
- **JDK 17**
- 兼容 `compileSdk 36` 的 **Android SDK** 与 **Android NDK**（`ANDROID_HOME`、`ANDROID_NDK_HOME`）
- **Go 1.25.0+**
- **`gomobile` 与 `gobind`**（构建脚本会自动按 `android/gomobile.version` 中固定的版本安装）

### 1. 构建 Go Mobile AAR

两个脚本都会在独立的临时目录中执行构建，确保不会修改仓库的 `go.mod` 与 `go.sum`，并输出 `android/app/libs/gooserelayvpn.aar`。详情请参阅 [android/app/libs/README.md](android/app/libs/README.md)。

**Linux / macOS (Bash)：**
```bash
bash ./android/build_go_mobile.sh
```
> 通过 `tar` 复制当前工作树（排除 `.git`、构建目录、`android/app/libs` 以及 `client_config.json`、`server_config.json`、`*.token` 等本地敏感文件）。

**Windows (CMD / PowerShell)：**
```bat
android\build_go_mobile.bat
```
> 通过 `robocopy` 复制工作树，并校验 `go.mod` 和 `go.sum` 未被改动。

> **AAR 校验守卫：** 每次 Gradle 构建都会在 `preBuild` 之前运行 `:app:verifyMobileAar`。如果 `android/app/libs/gooserelayvpn.aar` 缺失、损坏、缺少 `startTunGvisor`/`isTunGvisorRunning`，或仍包含旧版标记（`tun2socks`、`FakeDNS`、`startTunBridge`、`stopTunBridge`），构建会立即失败。

### 2. 构建 Debug APK

```bash
cd android
./gradlew :app:assembleDebug
```

输出的 APK（分 ABI 与通用版 `GooseRelayVPN.apk`）位于 `android/app/build/outputs/apk/debug/`。

### 3. 构建签名 Release APK 或 App Bundle（本地）

签名配置通过 `android/app/build.gradle.kts` 读取以下环境变量：

| 变量名 | 必填 | 说明 |
| :--- | :---: | :--- |
| `ANDROID_SIGNING_ENABLED` | 是 | 设为 `true` 启用 release 签名 |
| `ANDROID_KEYSTORE_PATH` | 是 | `.jks` 密钥库文件的绝对路径 |
| `ANDROID_KEYSTORE_PASSWORD` | 是 | 密钥库密码 |
| `ANDROID_KEY_ALIAS` | 是 | 签名密钥别名 |
| `ANDROID_KEY_PASSWORD` | 是 | 密钥密码 |
| `ANDROID_VERSION_NAME` | 否 | 版本名称（默认 `1.7.1`） |
| `ANDROID_VERSION_CODE` | 否 | 整数版本号（默认 `1`） |

```bash
cd android
./gradlew :app:assembleRelease   # 分架构 + 通用 APK
./gradlew :app:bundleRelease     # Google Play App Bundle (app-release.aab)
```

---

## 测试与验证

运行与 CI 相同的校验命令：

```bash
# Android JVM 单元测试（24 个测试文件）与 lint
cd android && ./gradlew :app:testDebugUnitTest :app:lintDebug

# Go 核心测试（排除根包和顶层 mobile 桥接包）
go test -count=1 $(go list ./... | grep -v -e '^github.com/kianmhz/GooseRelayVPN$' -e '^github.com/kianmhz/GooseRelayVPN/mobile')

# gVisor TUN 桥接测试（CI 显式执行）
go test -count=1 ./mobile/tun/... -v

# Go 静态检查与格式化检查
go vet ./mobile/...
gofmt -l mobile/
```

---

## CI/CD 工作流

| 工作流 | 触发方式 | 执行内容与产物 |
| :--- | :--- | :--- |
| [`.github/workflows/android-ci.yml`](.github/workflows/android-ci.yml) | Push / PR 至 `main`、`master` | 构建 Go AAR、Debug APK，执行 `:app:testDebugUnitTest` 与 `:app:lintDebug`，编译插桩测试，上传 `goose-relay-android-debug-universal-apk` 与 `gooserelayvpn-aar` |
| [`.github/workflows/go-test.yml`](.github/workflows/go-test.yml) | Push / PR 至 `main`、`master` | 执行上游 Go 测试与 `go test -count=1 ./mobile/tun/... -v` |
| [`.github/workflows/release-manual.yml`](.github/workflows/release-manual.yml) | 手动 `workflow_dispatch` | 校验 SemVer 标签，解码 `ANDROID_KEYSTORE_BASE64`，构建 AAR 与签名分架构/通用 APK（`GooseRelayVPN-HN-<ver>-<abi>-release.apk`），发布 GitHub Release |

---

## 仓库结构

```text
GooseRelayVPN/
├── android/                     # Gradle Android 工程 (Kotlin, Compose, Hilt, Room v6, DataStore)
│   ├── app/src/main/java/       # UI 页面、导航、服务、仓库与工具类
│   ├── app/src/main/res/        # 多语言资源 (en, fa, zh-CN, ru) 与 XML 配置
│   ├── app/src/test/            # 24 个 JVM 单元测试文件
│   ├── app/libs/                # 预构建的 gooserelayvpn.aar (忽略提交) 与 README.md
│   ├── build_go_mobile.sh       # Linux/macOS 隔离构建 gomobile AAR 脚本
│   ├── build_go_mobile.bat      # Windows 隔离构建 gomobile AAR 脚本
│   └── gomobile.version         # 固定的 gomobile/gobind 版本
├── mobile/                      # Go gomobile 桥接包
│   ├── mobile.go                # 导出 Mobile.* API (客户端生命周期、gVisor TUN、带宽统计)
│   └── tun/                     # gVisor 用户态 TUN 桥接、fake-IP DNS 与 Go 测试
├── internal/ & cmd/             # 上游 GooseRelayVPN Go 核心（视为只读）
├── apps_script/                 # Google Apps Script 部署脚本 (Code.gs)
├── scripts/                     # 密钥生成与服务端脚本
├── logo/                        # 项目图标 (logo.png)
├── screenshots/                 # 应用截图 (en/, fa/)
├── .github/workflows/           # CI/CD 工作流
├── AGENTS.md                    # 仓库规范与贡献指南
├── LICENSE                      # MIT 许可证
├── README.md                    # 英文文档
├── README_FA.md                 # 波斯语 (RTL) 文档
├── README_ZH.md                 # 简体中文文档
└── README_RU.md                 # 俄语文档
```

---

## Android 权限说明

| 权限 | 用途 |
| :--- | :--- |
| `INTERNET` | 连接 Google Apps Script 端点并拉取订阅源 |
| `ACCESS_NETWORK_STATE` | 监听网络状态变化与可用性 |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | 在后台稳定保持 VPN 隧道连接（兼容 Android 14+） |
| `POST_NOTIFICATIONS` | 显示连接状态与可选的实时速率通知 |
| `RECEIVE_BOOT_COMPLETED` | 预留用于后续开机启动支持 |
| `WAKE_LOCK` | 防止设备休眠时活跃隧道流量中断 |
| `CAMERA` *（可选）* | 仅用于应用内二维码扫描；无摄像头设备仍可正常使用 |

---

## 安全与隐私提示

- 请仅从官方 [GitHub Releases](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient/releases) 下载 APK，或自行从源码构建。
- 切勿公开分享你的 `tunnel_key`、`script_keys`、SOCKS 凭据或原始配置 JSON 文件。
- 提交 Issue 时上传日志或截图前，请先脱敏凭据、部署 ID 与敏感 IP。
- 在不可信 Wi-Fi 上启用**局域网网络共享**时，请务必设置强**用户名**和**密码**。
- 注意：`android/app/src/main/res/xml/network_security_config.xml` 当前允许明文 HTTP（例如本地或 HTTP 订阅源），且 `AndroidManifest.xml` 中启用了 `android:allowBackup="true"`。

---

## 故障排查

| 问题 | 解决方法 |
| :--- | :--- |
| **应用未安装 / 更新失败** | 若设备已安装不同签名密钥的版本（例如 debug 与 release 切换），请先卸载旧版本再重新安装。 |
| **重连时提示 SOCKS 端口被占用** | 断开后等待数秒再重连，并确认没有其他应用占用 `1080`（或你配置的 `socks_port`）。 |
| **卡在连接中 / 无流量** | 检查 `script_keys`、64 位十六进制 `tunnel_key`（需与服务端一致）、VPN 权限及分应用代理设置，并查看**日志**（`Core` + `Android`）。 |
| **速度较慢或触发配额限制** | 尝试更换 `google_host` IP，将 `coalesce_step_ms` 设为 `20–40` 以合并请求，或调整 `idle_slots_per_bucket`（单部署账号建议设为 `1`）。 |
| **配置 / 二维码 / 链接导入失败** | 确认 JSON 格式合法或 `goose-relay://` 链接包含有效 Base64 JSON；订阅地址需为 `http://` 或 `https://` 且不超过 2 MB。 |
| **局域网共享端口错误** | 请使用 `1025–65535` 范围内的端口（Android 禁止 `< 1025` 的特权端口），确保 SOCKS5 与 HTTP 端口不同且启用认证时凭据匹配。 |
| **构建报错 `verifyMobileAar`** | 运行 `bash ./android/build_go_mobile.sh`（Linux/macOS）或 `android\build_go_mobile.bat`（Windows）重新生成 `android/app/libs/gooserelayvpn.aar`。 |
| **NDK 或 `gomobile` 错误** | 确认已安装 Go `1.25.0+` 与 Android NDK，并正确配置 `ANDROID_HOME` 与 `ANDROID_NDK_HOME`。 |

---

## 参与贡献

欢迎提交贡献！请遵循 [AGENTS.md](AGENTS.md) 中的约定：
- 使用 **Conventional Commits** 提交规范（`feat(ui):`、`fix(android):`、`chore(mobile):`、`docs(readme):`）。
- Android 端改动请勿修改 `go.mod`、`go.sum` 或上游 `internal/` 代码。
- 提交 PR 前请运行 `./gradlew :app:testDebugUnitTest :app:lintDebug`（涉及 Go 代码时请同时运行 `go vet ./mobile/...`）。
- 界面开发请复用 `MdvTokens` 与 `ui/components/mdv/` 组件，并保持 `en`、`fa`、`zh-CN`、`ru` 四种语言翻译同步。

---

## 免责声明

本工具仅用于学习研究与经授权的网络用途。用户须自行遵守当地法律法规、网络管理策略及基础设施服务条款。开发者不对任何滥用或损失承担责任。

## 许可证

本项目基于 **MIT 许可证** 发布，详情见 [LICENSE](LICENSE)。

## 致谢

- **上游核心：** [kianmhz](https://github.com/kianmhz) 及贡献者维护的 [GooseRelayVPN](https://github.com/kianmhz/GooseRelayVPN)
- **Android 客户端：** [Hidden-Node/GooseRelayVPN-AndroidClient](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient) 维护者与社区测试者
- **灵感来源：** [MasterHttpRelayVPN](https://github.com/masterking32/MasterHttpRelayVPN)
- **核心开源库：** gVisor、Jetpack Compose、Material 3、Hilt、Room、DataStore、CameraX、ZXing、Gson、`go-socks5` 与 `gomobile`
