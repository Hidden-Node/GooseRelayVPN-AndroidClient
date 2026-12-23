<div align="center">
  <img src="logo/logo.png" alt="GooseRelayVPN Logo" width="112" height="112" />

  <h1>GooseRelayVPN Android Client</h1>
  <p><strong>GooseRelay-HN Edition</strong> — Modern Kotlin &amp; Jetpack Compose Android client powered by the upstream Go GooseRelayVPN core and an in-process gVisor TUN bridge.</p>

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
    <img src="https://img.shields.io/badge/Version-v1.7.1-0EA5E9" alt="App & Engine Version" />
    <img src="https://img.shields.io/badge/Locales-EN%20%7C%20FA%20%7C%20ZH--CN%20%7C%20RU-6366F1" alt="Supported Languages" />
  </p>

  <p>
    <strong>English</strong> | <a href="README_FA.md">فارسی</a> | <a href="README_ZH.md">简体中文</a> | <a href="README_RU.md">Русский</a>
  </p>

  <p>
    <a href="#screenshots">Screenshots</a> •
    <a href="#features">Features</a> •
    <a href="#architecture">Architecture</a> •
    <a href="#download-and-install">Download</a> •
    <a href="#quick-start">Quick Start</a> •
    <a href="#configuration-reference">Configuration</a> •
    <a href="#build-from-source">Build</a> •
    <a href="#troubleshooting">Troubleshooting</a>
  </p>
</div>

---

## Overview

**GooseRelayVPN Android Client (GooseRelay-HN)** brings the [GooseRelayVPN](https://github.com/kianmhz/GooseRelayVPN) tunneling ecosystem to Android with a responsive, accessible **Material 3 / Jetpack Compose** interface, real-time relay statistics, multi-profile and subscription management, QR/JSON/deep-link workflows, LAN internet sharing, and full localization across four languages (including native Persian RTL).

Traffic flows locally through a SOCKS5 endpoint, gets encrypted with **AES-256-GCM** using your per-profile `tunnel_key`, travels over HTTPS via **Google Apps Script** deployments (domain fronting), and exits through your own **VPS** running `goose-server`.

### Upstream & Repository Scope

| Component | Details |
| :--- | :--- |
| **Upstream Core** | [`kianmhz/GooseRelayVPN`](https://github.com/kianmhz/GooseRelayVPN) (bundled engine `v1.7.1`) |
| **Android Client Repo** | [`Hidden-Node/GooseRelayVPN-AndroidClient`](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient) |
| **Bridge Integration** | Go core + `gVisor` netstack compiled via `gomobile` into `android/app/libs/gooserelayvpn.aar` |
| **Application ID** | `com.gooserelay.gooserelayvpn` |

> **Note:** This repository focuses on the Android application (`android/`) and the `gomobile` bridge (`mobile/`). Treat the upstream Go core (`internal/`) as read-only when making Android-side changes, and do not modify `go.mod` / `go.sum` from Android build scripts.

---

## Screenshots

### Home — Connection Lifecycle

| Disconnected | Connecting | Connected (Live Telemetry) | Error State |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/en/01_home_disconnected.png" width="210" alt="Home Disconnected" /> | <img src="screenshots/en/02_home_connecting.png" width="210" alt="Home Connecting" /> | <img src="screenshots/en/03_home_connected.png" width="210" alt="Home Connected with Live Telemetry" /> | <img src="screenshots/en/04_home_error.png" width="210" alt="Home Error State" /> |

### Core Screens

| Profiles | Structured Logs | Global Settings | Profile Settings |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/en/05_profiles_list.png" width="210" alt="Profiles List" /> | <img src="screenshots/en/07_logs_populated.png" width="210" alt="Populated Logs Timeline" /> | <img src="screenshots/en/09_global_settings.png" width="210" alt="Global Settings" /> | <img src="screenshots/en/10_profile_settings.png" width="210" alt="Profile Settings" /> |

<details>
  <summary><strong>More screens (Info &amp; Empty States)</strong></summary>
  <br />

| Info | Profiles (Empty) | Logs (Empty) |
| :---: | :---: | :---: |
| <img src="screenshots/en/11_info_screen.png" width="200" alt="Info Screen" /> | <img src="screenshots/en/06_profiles_empty.png" width="200" alt="Profiles Empty State" /> | <img src="screenshots/en/08_logs_empty.png" width="200" alt="Logs Empty State" /> |

</details>

<details>
  <summary><strong>Native RTL Preview (Persian / فارسی)</strong></summary>
  <br />

| Home (Connected) | Profiles | Logs | Global Settings |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/fa/fa_01_home_connected.png" width="200" alt="Persian Home Connected" /> | <img src="screenshots/fa/fa_02_profiles_list.png" width="200" alt="Persian Profiles List" /> | <img src="screenshots/fa/fa_03_logs_populated.png" width="200" alt="Persian Logs" /> | <img src="screenshots/fa/fa_04_global_settings.png" width="200" alt="Persian Global Settings" /> |

</details>

---

## Features

### Connectivity & Routing
- **Dual Connection Modes:** Full-device **VPN Mode** (via Android `VpnService` + gVisor netstack) or **Proxy Mode** (local SOCKS5 listener only).
- **gVisor TUN Bridge:** Pure Go userspace TCP/IP stack (`mobile/tun/gvisor_bridge.go`) — the legacy `tun2socks` / FakeDNS engine has been completely removed. DNS (UDP/53) is answered **in-process** with fake IPs (`240.0.0.0/4`, peer `198.18.0.2`), and TCP connections are forwarded over loopback SOCKS5 for remote domain resolution at the exit node.
- **AES-256-GCM Tunnel Encryption:** Per-profile `tunnel_key` encryption routed over HTTPS with configurable Google IP (`google_host`) and SNI list.
- **Per-App Split Tunneling:** Route **only selected apps** (`INCLUDE`) or **all except selected apps** (`EXCLUDE`) through the VPN.
- **LAN Internet Sharing:** Built-in local **SOCKS5** (default port `8090`) and **HTTP** (default port `8091`) proxy servers for sharing the tunnel across your LAN, with optional Username/Password auth (RFC 1929 / HTTP Basic with constant-time comparison).
- **Quick Settings Tile:** Connect or disconnect directly from the Android notification shade (`VpnTileService`).
- **Persistent Foreground Notification:** Optional live upload/download speed display in the ongoing notification.

### Profiles, Subscriptions & Import/Export
- **Multi-Profile Management:** Create, select, edit, share, and delete profiles stored in **Room Database v6** with automated migrations (`4 → 5 → 6`).
- **Subscription Groups:** Import `http://` / `https://` subscription URLs (up to 2 MB, max 5 redirects), filter profiles by subscription chips, and refresh feeds manually with one tap.
- **Shareable Deep Links & Batch Import:** Import single or multi-line feeds of `goose-relay://` Base64 links, bare Base64 JSON, or raw JSON (via clipboard, intent, or file picker).
- **QR Code Workflows:** Generate profile QR codes (ZXing) and scan them in real time using the built-in CameraX scanner (`ScannerActivity`).
- **JSON File & Clipboard Tools:** Import/export `.json` profiles (including system `ACTION_VIEW` support) and export/import Global Settings via clipboard (sharing credentials excluded).
- **Auto-Save:** Profile and global settings changes persist automatically.

### Live Telemetry & Diagnostics
- **Home Telemetry Dashboard:** Live session timer, download/upload speed and total volume, active connections, sessions (open/closed), polls (success/failure), core traffic (out/in), per-account status (`acc#1:ok`, etc.), and active SOCKS5 address.
- **Structured Log Viewer:** Unified `All` / `Core` / `Android` filter chips with a 2,000-line ring buffer, `Entries` / `Errors` / `Warnings` counters, severity badges (`INFO`, `WARN`, `ERROR`), auto-scroll toggle, Share, and Clear.

### Localization, Accessibility & Compatibility
- **4-Language Localization:** English (`en`), Persian (`fa`, full RTL), Simplified Chinese (`zh-CN`), and Russian (`ru`) with in-app per-app language switching (`AppLocalesMetadataHolderService` + `locales_config.xml`).
- **TalkBack Accessibility:** Semantic headings, roles, and localized accessibility labels across Compose screens.
- **Responsive Design System:** Custom `MdvTokens` dark-first Material 3 design system supporting both compact portrait and wide layouts.
- **Wide Android Compatibility:** Supports **Android 5.0+ (API 21)** through **Android 16 (compileSdk/targetSdk 36)** across `arm64-v8a`, `armeabi-v7a`, `x86_64`, and `x86`.

---

## Architecture

```mermaid
flowchart TB
    subgraph UI["Android App (Kotlin · Jetpack Compose · Material 3 · Hilt)"]
        Screens["Home · Profiles · Logs · Settings · Info"]
        QR["ScannerActivity (CameraX + ZXing)"]
        Tile["Quick Settings Tile (VpnTileService)"]
        DB["Room DB v6 (Profiles & Subscriptions) + DataStore"]
    end

    subgraph SVC["Android Services"]
        VpnSvc["GooseRelayVpnService (VpnService · Foreground SpecialUse)"]
        ShareSrv["SharingServer (LAN SOCKS5 :8090 / HTTP :8091)"]
    end

    subgraph BRIDGE["Go Mobile Bridge (gooserelayvpn.aar via gomobile)"]
        MobAPI["mobile/mobile.go (StartClient · StopClient · StartTunGvisor · GetTunBandwidth)"]
        Tun["mobile/tun/gvisor_bridge.go (gVisor Userspace TCP/IP Stack)"]
    end

    subgraph CORE["Upstream GooseRelayVPN Go Core (internal/)"]
        Carrier["Carrier · AES-256-GCM Framing · Coalescing · Quota Buckets"]
        Socks["Local SOCKS5 Listener (RFC 1928 / optional RFC 1929)"]
    end

    Screens --> DB
    Screens --> VpnSvc
    QR --> DB
    Tile --> VpnSvc
    VpnSvc --> ShareSrv
    VpnSvc -->|"TUN FD + Config"| MobAPI
    MobAPI --> Tun
    Tun -->|"DNS (UDP/53) In-Process Fake-IP"| Tun
    Tun -->|"TCP via Loopback SOCKS5"| Socks
    ShareSrv -->|"SOCKS5 Tunnel"| Socks
    MobAPI --> Socks
    Socks --> Carrier
    Carrier -->|"HTTPS Domain Fronting"| GAS["Google Apps Script → VPS (goose-server)"]
```

---

## Screens & Components

| Screen / Component | Route / Class | Purpose |
| :--- | :--- | :--- |
| **Home** | `home` | Connection toggle, session timer, live download/upload speed & volume, core relay stats (connections, sessions, polls, traffic, account status), and SOCKS5 address |
| **Profiles** | `profiles` | Profile list & CRUD, subscription filter chips & manual refresh, batch link/JSON/clipboard/QR import, share/QR export, and empty state |
| **Logs** | `logs` | Source-filtered (`All` / `Core` / `Android`) 2,000-line log timeline with counters, auto-scroll toggle, share, and clear |
| **Global Settings** | `settings` | Language, Connection Mode (`VPN` / `PROXY`), per-app Split Tunneling, speed notification toggle, LAN Internet Sharing, and clipboard export/import |
| **Profile Settings** | `profile_settings/{profileId}` | Per-profile `debug_timing`, SOCKS5 host/port/auth, `google_host`, `sni`, `script_keys`, `tunnel_key`, `coalesce_step_ms`, `idle_slots_per_bucket`, and file/clipboard import |
| **Info** | `info` | Project overview, upstream & client GitHub links, app version, and bundled engine version |
| **QR Scanner** | `ScannerActivity` | Real-time portrait QR code scanner powered by CameraX + ZXing |
| **QS Tile** | `VpnTileService` | Notification-shade Quick Settings toggle for VPN connect/disconnect |

---

## Download and Install

1. Open the repository [**Releases**](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient/releases) page.
2. Download the signed release APK (`GooseRelayVPN-HN-<version>-<abi>-release.apk`):

| APK Variant | Best For |
| :--- | :--- |
| **`universal`** | **Recommended** for most users — works on all supported Android devices |
| `arm64-v8a` | Modern 64-bit ARM phones and tablets (smaller download) |
| `armeabi-v7a` | Older 32-bit ARM devices |
| `x86_64` | 64-bit emulators and x86_64 Chromebooks/tablets |
| `x86` | Legacy 32-bit emulators |

3. Install the APK on your device. If prompted, enable **Install unknown apps** for your browser or file manager.

> Release builds are also shipped alongside the compiled `GooseRelayVPN-HN-<version>-release.aar` library.

---

## Quick Start

> Before connecting, you need the upstream infrastructure prepared via [kianmhz/GooseRelayVPN](https://github.com/kianmhz/GooseRelayVPN):
> 1. Deploy **`goose-server`** on a VPS with a public IP.
> 2. Deploy **`apps_script/Code.gs`** as a Google Apps Script web app and copy the **Deployment ID**.
> 3. Generate a 64-hex-character **`tunnel_key`** with `scripts/gen-key.sh`.

### Option A — Create a Profile Manually
1. Open the **Profiles** tab and tap **`+`** to add a profile manually.
2. Enter your **`script_keys`** (one per line: `DEPLOYMENT_ID` or `DEPLOYMENT_ID|account`).
3. Enter your 64-character hex **`tunnel_key`** (must match the server).
4. Keep or adjust **`google_host`** (default `216.239.38.120`) and **`sni`** hostnames.
5. Select the profile, return to **Home**, and tap the power button to **Connect**.

### Option B — Import via Link, QR Code, JSON, or Subscription
- **Deep Link / Batch Import:** Paste one or more `goose-relay://` links, bare Base64 JSON, or raw JSON objects (comments with `#`, `//`, or `;` are ignored).
- **Subscription URL:** Add an `http://` or `https://` feed URL in **Profiles** and tap **Refresh** (`↻`) to sync manually.
- **QR Code:** Use the in-app CameraX scanner to scan a shared profile QR code.
- **JSON File:** Open any `.json` config directly with GooseRelayVPN, or import from inside **Profile Settings**.

---

## Configuration Reference

### Profile JSON Example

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

### Profile Fields

| Field | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `name` | string | `"Imported"` | Display name in the Profiles list |
| `debug_timing` | boolean | `false` | Enable timing debug logs |
| `socks_host` | string | `"127.0.0.1"` | Local SOCKS5 bind host |
| `socks_port` | integer | `1080` | Local SOCKS5 port (`1–65535`) |
| `socks_user` | string | `""` | Optional SOCKS5 username (must be paired with `socks_pass`) |
| `socks_pass` | string | `""` | Optional SOCKS5 password (must be paired with `socks_user`) |
| `google_host` | string | `"216.239.38.120"` | Google IP for HTTPS domain fronting |
| `sni` | array / CSV | Google hosts | SNI hostnames for TLS (`www.google.com`, `mail.google.com`, `accounts.google.com`) |
| `script_keys` | array / string | — | Apps Script deployment IDs (`ID`, `ID\|account`, or `{"id":"...","account":"..."}`) |
| `tunnel_key` | string | — | 64-hex-character AES-256-GCM key (must match server) |
| `coalesce_step_ms` | integer | `0` | Adaptive uplink coalescing delay in ms (recommended `20–40` to reduce Apps Script calls; `0` = off) |
| `idle_slots_per_bucket` | integer | `2` | Download concurrency slots per bucket (`1–3`; use `1` for single-deployment accounts) |

### Global Settings Defaults

| Setting | Default | Notes |
| :--- | :--- | :--- |
| **Connection Mode** | `VPN` | `VPN` (gVisor TUN) or `PROXY` (SOCKS5-only) |
| **Split Tunneling** | Off | Modes: `Only these apps` (`INCLUDE`) / `All except these` (`EXCLUDE`) |
| **Notification Speed** | On | Shows live upload/download speed in the foreground notification |
| **LAN Sharing SOCKS5 Port** | `8090` | Enforced range `1025–65535` (non-root Android limit) |
| **LAN Sharing HTTP Port** | `8091` | Enforced range `1025–65535` (non-root Android limit) |
| **LAN Sharing Auth** | Optional | Both Username &amp; Password required when enabled |

### Supported Import Formats & Schemes
- **Profile URI scheme:** `goose-relay://` (Base64-encoded JSON payload)
- **Subscriptions:** `http://` and `https://` URLs (max 2 MB, up to 5 redirects; manual refresh only)
- **Config files:** `.json` profile files (`ACTION_VIEW` intent or file picker)

---

## Build From Source

### Prerequisites
- **JDK 17**
- **Android SDK** compatible with `compileSdk 36` &amp; **Android NDK** (`ANDROID_HOME`, `ANDROID_NDK_HOME`)
- **Go 1.25.0+**
- **`gomobile` &amp; `gobind`** (installed automatically at the pinned version in `android/gomobile.version` by the build scripts)

### 1. Build the Go Mobile AAR

Both scripts build inside an isolated temporary directory so the repository's `go.mod` and `go.sum` are never modified, and output `android/app/libs/gooserelayvpn.aar`. See [android/app/libs/README.md](android/app/libs/README.md) for details.

**Linux / macOS (Bash):**
```bash
bash ./android/build_go_mobile.sh
```
> Copies the working tree via `tar` (excluding `.git`, build folders, `android/app/libs`, and local secret files like `client_config.json`, `server_config.json`, and `*.token`).

**Windows (CMD / PowerShell):**
```bat
android\build_go_mobile.bat
```
> Copies the working tree via `robocopy` and verifies `go.mod` and `go.sum` remain unchanged.

> **AAR Verification Guard:** Every Gradle build runs `:app:verifyMobileAar` before `preBuild`, failing immediately if `android/app/libs/gooserelayvpn.aar` is missing, unreadable, lacks `startTunGvisor` / `isTunGvisorRunning`, or contains legacy markers (`tun2socks`, `FakeDNS`, `startTunBridge`, `stopTunBridge`).

### 2. Build the Debug APK

```bash
cd android
./gradlew :app:assembleDebug
```

Output APKs (split ABIs + universal `GooseRelayVPN.apk`) are generated under `android/app/build/outputs/apk/debug/`.

### 3. Build a Signed Release APK or App Bundle (Local)

Release signing reads the following environment variables in `android/app/build.gradle.kts`:

| Variable | Required | Description |
| :--- | :---: | :--- |
| `ANDROID_SIGNING_ENABLED` | Yes | Set to `true` to sign with the release keystore |
| `ANDROID_KEYSTORE_PATH` | Yes | Absolute path to your `.jks` / keystore file |
| `ANDROID_KEYSTORE_PASSWORD` | Yes | Keystore password |
| `ANDROID_KEY_ALIAS` | Yes | Signing key alias |
| `ANDROID_KEY_PASSWORD` | Yes | Key password |
| `ANDROID_VERSION_NAME` | No | Version name (defaults to `1.7.1`) |
| `ANDROID_VERSION_CODE` | No | Integer version code (defaults to `1`) |

```bash
cd android
./gradlew :app:assembleRelease   # Split + universal APKs
./gradlew :app:bundleRelease     # Play App Bundle (app-release.aab)
```

---

## Testing & Verification

Run the same verification commands enforced by CI:

```bash
# Android JVM unit tests (24 test files) and lint
cd android && ./gradlew :app:testDebugUnitTest :app:lintDebug

# Go core tests (excluding root and top-level gomobile bridge package)
go test -count=1 $(go list ./... | grep -v -e '^github.com/kianmhz/GooseRelayVPN$' -e '^github.com/kianmhz/GooseRelayVPN/mobile')

# gVisor TUN bridge tests (explicitly executed in CI)
go test -count=1 ./mobile/tun/... -v

# Go static analysis & formatting
go vet ./mobile/...
gofmt -l mobile/
```

---

## CI/CD Workflows

| Workflow | Trigger | Actions &amp; Artifacts |
| :--- | :--- | :--- |
| [`.github/workflows/android-ci.yml`](.github/workflows/android-ci.yml) | Push / PR to `main`, `master` | Builds Go AAR, builds Debug APK, runs `:app:testDebugUnitTest` &amp; `:app:lintDebug`, compiles instrumented tests, uploads `goose-relay-android-debug-universal-apk` and `gooserelayvpn-aar` |
| [`.github/workflows/go-test.yml`](.github/workflows/go-test.yml) | Push / PR to `main`, `master` | Runs upstream Go tests and `go test -count=1 ./mobile/tun/... -v` |
| [`.github/workflows/release-manual.yml`](.github/workflows/release-manual.yml) | Manual `workflow_dispatch` | Validates SemVer tag, decodes `ANDROID_KEYSTORE_BASE64`, builds AAR + signed split/universal APKs (`GooseRelayVPN-HN-<ver>-<abi>-release.apk`), publishes GitHub Release |

---

## Repository Structure

```text
GooseRelayVPN/
├── android/                     # Gradle Android app (Kotlin, Compose, Hilt, Room v6, DataStore)
│   ├── app/src/main/java/       # UI screens, navigation, services, repositories, utilities
│   ├── app/src/main/res/        # Localized resources (en, fa, zh-CN, ru) & XML configs
│   ├── app/src/test/            # 24 JVM unit test files
│   ├── app/libs/                # Prebuilt gooserelayvpn.aar (gitignored) & README.md
│   ├── build_go_mobile.sh       # Linux/macOS isolated gomobile AAR builder
│   ├── build_go_mobile.bat      # Windows isolated gomobile AAR builder
│   └── gomobile.version         # Pinned gomobile/gobind version
├── mobile/                      # Go gomobile bridge package
│   ├── mobile.go                # Exported Mobile.* API (client lifecycle, gVisor TUN, bandwidth)
│   └── tun/                     # gVisor userspace TUN bridge, fake-IP DNS & Go tests
├── internal/ & cmd/             # Upstream GooseRelayVPN Go core (treat as read-only)
├── apps_script/                 # Google Apps Script deployment code (Code.gs)
├── scripts/                     # Key generation & server tooling
├── logo/                        # Project branding (logo.png)
├── screenshots/                 # App screenshots (en/, fa/)
├── .github/workflows/           # CI/CD workflows (android-ci, go-test, release-manual)
├── AGENTS.md                    # Repository conventions & contributor guidelines
├── LICENSE                      # MIT License
├── README.md                    # English documentation
├── README_FA.md                 # Persian (RTL) documentation
├── README_ZH.md                 # Simplified Chinese documentation
└── README_RU.md                 # Russian documentation
```

---

## Android Permissions

| Permission | Why It Is Needed |
| :--- | :--- |
| `INTERNET` | Connects to Google Apps Script endpoints and fetches subscriptions |
| `ACCESS_NETWORK_STATE` | Monitors connectivity changes and network availability |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | Keeps the VPN tunnel active reliably in the background (Android 14+ subtype declared) |
| `POST_NOTIFICATIONS` | Displays connection status and optional live speed notification |
| `RECEIVE_BOOT_COMPLETED` | Declared for future boot-time support |
| `WAKE_LOCK` | Prevents active tunnel traffic from stalling while the device sleeps |
| `CAMERA` *(optional)* | Used exclusively for in-app QR code scanning; devices without cameras are still supported |

---

## Security & Privacy Notes

- Download APK files only from official [GitHub Releases](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient/releases) or build them yourself from source.
- Never share your `tunnel_key`, `script_keys`, SOCKS credentials, or raw profile JSON files publicly.
- Redact credentials, deployment IDs, and sensitive IPs before sharing logs or screenshots in bug reports.
- When enabling **LAN Internet Sharing** on untrusted Wi-Fi networks, always set a strong **Username** and **Password**.
- Note: `android/app/src/main/res/xml/network_security_config.xml` currently permits cleartext HTTP globally (e.g., for local or HTTP subscription endpoints), and `android:allowBackup="true"` is enabled in `AndroidManifest.xml`.

---

## Troubleshooting

| Issue | Solution |
| :--- | :--- |
| **App not installed / update failed** | Uninstall any older build signed with a different key (e.g., switching between debug and release APKs), then reinstall. |
| **SOCKS port busy on reconnect** | Disconnect, wait a few seconds, and reconnect. Make sure no other app is using port `1080` (or your configured `socks_port`). |
| **Stuck connecting / no traffic** | Verify `script_keys`, `tunnel_key` (64 hex chars, matching server), VPN permission, and Split Tunnel selection. Check **Logs** (`Core` + `Android`). |
| **Slow throughput or quota hits** | Test different `google_host` IPs, set `coalesce_step_ms` to `20–40` to batch requests, or adjust `idle_slots_per_bucket` (`1` for single-deployment accounts). |
| **Profile / QR / link import fails** | Ensure valid JSON or a `goose-relay://` link with valid Base64 JSON; subscriptions must use `http://` or `https://` and stay under 2 MB. |
| **LAN Sharing port error** | Use ports in `1025–65535` (Android blocks privileged ports `< 1025`). Ensure SOCKS5 and HTTP ports differ and credentials match if auth is enabled. |
| **Build fails: `verifyMobileAar`** | Run `bash ./android/build_go_mobile.sh` (Linux/macOS) or `android\build_go_mobile.bat` (Windows) to generate a fresh `android/app/libs/gooserelayvpn.aar`. |
| **NDK or `gomobile` error** | Confirm Go `1.25.0+` is installed, install Android NDK via SDK Manager, and verify `ANDROID_HOME` and `ANDROID_NDK_HOME`. |

---

## Contributing

Contributions are welcome! Please follow the conventions in [AGENTS.md](AGENTS.md):
- Use **conventional commits** (`feat(ui):`, `fix(android):`, `chore(mobile):`, `docs(readme):`).
- Do not modify `go.mod`, `go.sum`, or upstream `internal/` code during Android-side work.
- Run `./gradlew :app:testDebugUnitTest :app:lintDebug` (and `go vet ./mobile/...` for Go changes) before opening a PR.
- Reuse `MdvTokens` and `ui/components/mdv/` primitives in Compose UI, and keep translations synced across `en`, `fa`, `zh-CN`, and `ru`.

---

## Disclaimer

This tool is provided for educational, research, and authorized network use only. Users are solely responsible for complying with local laws, network administrator policies, and infrastructure terms of service. Developers are not liable for misuse or damages.

## License

Released under the **MIT License**. See [LICENSE](LICENSE) for full terms.

## Credits

- **Upstream Core:** [GooseRelayVPN](https://github.com/kianmhz/GooseRelayVPN) by [kianmhz](https://github.com/kianmhz) and contributors
- **Android Client:** [Hidden-Node/GooseRelayVPN-AndroidClient](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient) maintainers and community testers
- **Inspiration:** [MasterHttpRelayVPN](https://github.com/masterking32/MasterHttpRelayVPN)
- **Key Open-Source Libraries:** gVisor, Jetpack Compose, Material 3, Hilt, Room, DataStore, CameraX, ZXing, Gson, `go-socks5`, and `gomobile`
