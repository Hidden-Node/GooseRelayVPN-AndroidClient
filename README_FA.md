<div align="center">
  <img src="logo/logo.png" alt="لوگوی GooseRelayVPN" width="112" height="112" />

  <h1>کلاینت اندروید GooseRelayVPN</h1>
  <p><strong>نسخه GooseRelay-HN</strong> — کلاینت مدرن اندرویدی ساخته‌شده با Kotlin و Jetpack Compose بر پایه هسته Go پروژه اصلی GooseRelayVPN و پل داخلی gVisor TUN.</p>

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
    <img src="https://img.shields.io/badge/Version-v1.7.1-0EA5E9" alt="نسخه اپ و هسته" />
    <img src="https://img.shields.io/badge/Locales-EN%20%7C%20FA%20%7C%20ZH--CN%20%7C%20RU-6366F1" alt="زبان‌های پشتیبانی‌شده" />
  </p>

  <p>
    <a href="README.md">English</a> | <strong>فارسی</strong> | <a href="README_ZH.md">简体中文</a> | <a href="README_RU.md">Русский</a>
  </p>

  <p>
    <a href="#تصاویر-برنامه">تصاویر برنامه</a> •
    <a href="#قابلیت‌ها">قابلیت‌ها</a> •
    <a href="#معماری-پروژه">معماری</a> •
    <a href="#دانلود-و-نصب">دانلود</a> •
    <a href="#شروع-سریع">شروع سریع</a> •
    <a href="#مرجع-تنظیمات">تنظیمات</a> •
    <a href="#ساخت-از-سورس">ساخت از سورس</a> •
    <a href="#عیب‌یابی">عیب‌یابی</a>
  </p>
</div>

---

<div dir="rtl">

## معرفی پروژه

**کلاینت اندروید GooseRelayVPN (نسخه GooseRelay-HN)** اکوسیستم تانلینگ [GooseRelayVPN](https://github.com/kianmhz/GooseRelayVPN) را با یک رابط کاربری مدرن، واکنش‌گرا و دسترس‌پذیر (**Material 3 / Jetpack Compose**) به اندروید می‌آورد. این اپلیکیشن آمار زنده رله را نمایش می‌دهد و امکاناتی مانند مدیریت چند پروفایل و اشتراک (Subscription)، ایمپورت/اکسپورت JSON، لینک `goose-relay://` و QR کد، اشتراک‌گذاری اینترنت در شبکه محلی (LAN) و پشتیبانی بومی از ۴ زبان (از جمله فارسی راست‌به‌چپ کامل) را ارائه می‌دهد.

ترافیک محلی وارد یک SOCKS5 روی دستگاه می‌شود، با **AES-256-GCM** و کلید `tunnel_key` پروفایل رمزنگاری می‌گردد، از طریق HTTPS و دیپلوی‌منت‌های **Google Apps Script** (با تکنیک Domain Fronting) عبور می‌کند و در نهایت از **VPS** شما (با اجرای `goose-server`) به مقصد خارج می‌شود.

### محدوده پروژه و ریپوی بالادستی

| بخش | توضیحات |
| :--- | :--- |
| **پروژه اصلی (Upstream)** | [`kianmhz/GooseRelayVPN`](https://github.com/kianmhz/GooseRelayVPN) (نسخه هسته همراه اپ: `v1.7.1`) |
| **ریپوزیتوری کلاینت اندروید** | [`Hidden-Node/GooseRelayVPN-AndroidClient`](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient) |
| **نحوه یکپارچه‌سازی هسته** | هسته Go + پشته `gVisor` با ابزار `gomobile` به فایل `android/app/libs/gooserelayvpn.aar` کامپایل می‌شوند |
| **شناسه بسته (Application ID)** | `com.gooserelay.gooserelayvpn` |

> **نکته:** تمرکز این ریپوزیتوری روی اپلیکیشن اندروید (`android/`) و پل ارتباطی `gomobile` (`mobile/`) است. هسته اصلی Go (`internal/`) باید هنگام تغییرات سمت اندروید فقط‌خواندنی باقی بماند و اسکریپت‌های بیلد اندروید اجازه تغییر فایل‌های `go.mod` و `go.sum` را ندارند.

---

## تصاویر برنامه

### رابط فارسی بومی (RTL)

| صفحه اصلی (متصل) | پروفایل‌ها | لاگ‌ها | تنظیمات سراسری |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/fa/fa_01_home_connected.png" width="210" alt="صفحه اصلی متصل فارسی" /> | <img src="screenshots/fa/fa_02_profiles_list.png" width="210" alt="لیست پروفایل‌ها فارسی" /> | <img src="screenshots/fa/fa_03_logs_populated.png" width="210" alt="لاگ‌های فارسی" /> | <img src="screenshots/fa/fa_04_global_settings.png" width="210" alt="تنظیمات سراسری فارسی" /> |

<details>
  <summary><strong>تصاویر کامل رابط انگلیسی (وضعیت‌های اتصال، تنظیمات پروفایل و اطلاعات)</strong></summary>
  <br />

| قطع‌شده | در حال اتصال | متصل (تله‌متری زنده) | وضعیت خطا |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/en/01_home_disconnected.png" width="200" alt="Home Disconnected" /> | <img src="screenshots/en/02_home_connecting.png" width="200" alt="Home Connecting" /> | <img src="screenshots/en/03_home_connected.png" width="200" alt="Home Connected" /> | <img src="screenshots/en/04_home_error.png" width="200" alt="Home Error" /> |

| پروفایل‌ها | لاگ‌ها | تنظیمات سراسری | تنظیمات پروفایل |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/en/05_profiles_list.png" width="200" alt="Profiles" /> | <img src="screenshots/en/07_logs_populated.png" width="200" alt="Logs" /> | <img src="screenshots/en/09_global_settings.png" width="200" alt="Global Settings" /> | <img src="screenshots/en/10_profile_settings.png" width="200" alt="Profile Settings" /> |

| اطلاعات | پروفایل‌ها (خالی) | لاگ‌ها (خالی) |
| :---: | :---: | :---: |
| <img src="screenshots/en/11_info_screen.png" width="200" alt="Info" /> | <img src="screenshots/en/06_profiles_empty.png" width="200" alt="Profiles Empty" /> | <img src="screenshots/en/08_logs_empty.png" width="200" alt="Logs Empty" /> |

</details>

---

## قابلیت‌ها

### اتصال و مسیریابی
- **دو حالت اتصال:** حالت **VPN** کامل دستگاه (`VpnService` + پل gVisor) یا حالت **PROXY** (فقط شنونده محلی SOCKS5).
- **پل gVisor TUN:** پشته TCP/IP خالص Go در فضای کاربر (`mobile/tun/gvisor_bridge.go`)؛ موتور قدیمی `tun2socks` / FakeDNS به‌طور کامل حذف شده است. درخواست‌های DNS (UDP/53) به‌صورت **داخلی** با fake-IP (`240.0.0.0/4`، آدرس peer برابر `198.18.0.2`) پاسخ داده می‌شوند و اتصال‌های TCP برای حل دامنه ریموت در سرور خروجی از طریق SOCKS5 محلی عبور می‌کنند.
- **رمزنگاری تونل AES-256-GCM:** کلید اختصاصی `tunnel_key` برای هر پروفایل با Domain Fronting روی HTTPS و تنظیم دلخواه `google_host` و لیست SNI.
- **تفکیک تونل برای اپ‌ها (Split Tunneling):** مسیریابی **فقط اپ‌های انتخاب‌شده** (`INCLUDE`) یا **همه اپ‌ها به‌جز موارد انتخاب‌شده** (`EXCLUDE`).
- **اشتراک‌گذاری اینترنت در شبکه محلی (LAN):** سرور داخلی **SOCKS5** (پورت پیش‌فرض `8090`) و **HTTP** (پورت پیش‌فرض `8091`) با امکان فعال‌سازی نام کاربری و رمز عبور (RFC 1929 / HTTP Basic با مقایسه زمان‌ثابت).
- **تایل تنظیمات سریع (Quick Settings Tile):** اتصال و قطع اتصال سریع از پنل اعلان‌های اندروید (`VpnTileService`).
- **اعلان دائمی:** نمایش اختیاری سرعت لحظه‌ای آپلود و دانلود در نوار اعلان.

### پروفایل‌ها، اشتراک‌ها و ایمپورت/اکسپورت
- **مدیریت چند پروفایل:** ساخت، انتخاب، ویرایش، اشتراک‌گذاری و حذف پروفایل‌ها در **دیتابیس Room نسخه ۶** همراه با مهاجرت‌های خودکار (`4 → 5 → 6`).
- **گروه‌های اشتراک (Subscription):** ایمپورت لینک‌های `http://` و `https://` (حداکثر ۲ مگابایت و تا ۵ ریدایرکت)، فیلتر کردن پروفایل‌ها با چیپ اشتراک و به‌روزرسانی دستی با یک لمس.
- **لینک اشتراک و ایمپورت دسته‌ای:** ایمپورت تکی یا چندخطی لینک‌های Base64 با فرمت `goose-relay://`، Base64 خام یا JSON (از طریق کلیپ‌بورد، فایل یا Intent).
- **پشتیبانی از QR کد:** تولید QR کد پروفایل (ZXing) و اسکن زنده با دوربین داخل برنامه (CameraX / `ScannerActivity`).
- **فایل JSON و کلیپ‌بورد:** ایمپورت/اکسپورت پروفایل با فایل `.json` (همراه با پشتیبانی `ACTION_VIEW`) و خروجی/ورودی کلیپ‌بورد برای تنظیمات سراسری (بدون اطلاعات احراز هویت اشتراک‌گذاری).
- **ذخیره خودکار (Auto-Save):** تغییرات پروفایل و تنظیمات سراسری به‌صورت خودکار ذخیره می‌شوند.

### تله‌متری زنده و عیب‌یابی
- **داشبورد آمار رله در صفحه اصلی:** زمان نشست، سرعت و حجم لحظه‌ای دانلود/آپلود، اتصالات فعال، نشست‌ها (باز/بسته)، درخواست‌ها (موفق/ناموفق)، ترافیک هسته (ارسال/دریافت)، وضعیت اکانت‌ها (`acc#1:ok` و ...) و آدرس SOCKS5 فعال.
- **نمایشگر لاگ ساخت‌یافته:** فیلترهای `همه` / `هسته` / `اندروید` با بافر چرخشی ۲٬۰۰۰ خطی، شمارنده‌های `ورودی` / `خطا` / `هشدار`، برچسب‌های سطح (`INFO`، `WARN`، `ERROR`)، پیمایش خودکار، اشتراک‌گذاری و پاک‌سازی.

### بومی‌سازی، دسترس‌پذیری و سازگاری
- **پشتیبانی از ۴ زبان:** انگلیسی (`en`)، فارسی (`fa` با راست‌به‌چپ کامل)، چینی ساده‌شده (`zh-CN`) و روسی (`ru`) با تغییر زبان درون‌برنامه‌ای (`AppLocalesMetadataHolderService` و `locales_config.xml`).
- **دسترس‌پذیری TalkBack:** برچسب‌ها، عنوان‌ها و نقش‌های معنایی بومی‌شده در صفحات Compose.
- **سیستم طراحی واکنش‌گرا:** طراحی تاریک‌محور Material 3 با توکن‌های اختصاصی `MdvTokens` برای نمایشگرهای عمودی و عریض.
- **سازگاری گسترده:** پشتیبانی از **اندروید 5.0+ (API 21)** تا **اندروید 16 (compileSdk/targetSdk 36)** روی معماری‌های `arm64-v8a`، `armeabi-v7a`، `x86_64` و `x86`.

---

## معماری پروژه

```mermaid
flowchart TB
    subgraph UI["اپلیکیشن اندروید (Kotlin · Jetpack Compose · Material 3 · Hilt)"]
        Screens["خانه · پروفایل‌ها · لاگ‌ها · تنظیمات · اطلاعات"]
        QR["ScannerActivity (CameraX + ZXing)"]
        Tile["تایل تنظیمات سریع (VpnTileService)"]
        DB["Room DB v6 (پروفایل‌ها و اشتراک‌ها) + DataStore"]
    end

    subgraph SVC["سرویس‌های اندروید"]
        VpnSvc["GooseRelayVpnService (VpnService · Foreground SpecialUse)"]
        ShareSrv["SharingServer (LAN SOCKS5 :8090 / HTTP :8091)"]
    end

    subgraph BRIDGE["پل Go Mobile (gooserelayvpn.aar از طریق gomobile)"]
        MobAPI["mobile/mobile.go (StartClient · StopClient · StartTunGvisor · GetTunBandwidth)"]
        Tun["mobile/tun/gvisor_bridge.go (پشته TCP/IP فضای کاربر gVisor)"]
    end

    subgraph CORE["هسته Go پروژه اصلی GooseRelayVPN (internal/)"]
        Carrier["Carrier · فریم‌بندی AES-256-GCM · Coalescing · باکت‌های سهمیه"]
        Socks["شنونده محلی SOCKS5 (RFC 1928 / RFC 1929 اختیاری)"]
    end

    Screens --> DB
    Screens --> VpnSvc
    QR --> DB
    Tile --> VpnSvc
    VpnSvc --> ShareSrv
    VpnSvc -->|"TUN FD + Config"| MobAPI
    MobAPI --> Tun
    Tun -->|"DNS (UDP/53) داخلی Fake-IP"| Tun
    Tun -->|"TCP از طریق SOCKS5 محلی"| Socks
    ShareSrv -->|"تونل SOCKS5"| Socks
    MobAPI --> Socks
    Socks --> Carrier
    Carrier -->|"HTTPS Domain Fronting"| GAS["Google Apps Script → VPS (goose-server)"]
```

---

## صفحات و اجزای برنامه

| صفحه / کامپوننت | مسیر / کلاس | کاربرد |
| :--- | :--- | :--- |
| **خانه (Home)** | `home` | دکمه اتصال، تایمر نشست، سرعت و حجم لحظه‌ای دانلود/آپلود، آمار هسته رله (اتصالات، نشست‌ها، درخواست‌ها، ترافیک، وضعیت اکانت‌ها) و آدرس SOCKS5 |
| **پروفایل‌ها (Profiles)** | `profiles` | لیست و مدیریت پروفایل‌ها، فیلتر اشتراک و رفرش دستی، ایمپورت دسته‌ای لینک/JSON/کلیپ‌بورد/QR، اشتراک‌گذاری و وضعیت خالی |
| **لاگ‌ها (Logs)** | `logs` | تایم‌لاین ۲٬۰۰۰ خطی با فیلتر `All` / `Core` / `Android`، شمارنده‌ها، پیمایش خودکار، اشتراک‌گذاری و پاک‌سازی |
| **تنظیمات سراسری** | `settings` | زبان، حالت اتصال (`VPN` / `PROXY`)، تفکیک تونل اپ‌ها، نمایش سرعت در اعلان، اشتراک‌گذاری اینترنت LAN و کلیپ‌بورد |
| **تنظیمات پروفایل** | `profile_settings/{profileId}` | تنظیمات `debug_timing`، میزبان/پورت/احراز هویت SOCKS5، `google_host`، `sni`، `script_keys`، `tunnel_key`، `coalesce_step_ms`، `idle_slots_per_bucket` و ایمپورت از فایل/کلیپ‌بورد |
| **اطلاعات (Info)** | `info` | معرفی پروژه، لینک‌های گیت‌هاب هسته و کلاینت اندروید، نسخه اپ و نسخه هسته |
| **اسکنر QR** | `ScannerActivity` | اسکنر زنده عمودی QR کد با CameraX + ZXing |
| **تایل سریع (QS Tile)** | `VpnTileService` | کلید اتصال/قطع سریع VPN در پنل اعلان‌ها |

---

## دانلود و نصب

1. وارد صفحه [**Releases**](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient/releases) مخزن شوید.
2. فایل APK امضاشده مناسب دستگاه خود (`GooseRelayVPN-HN-<version>-<abi>-release.apk`) را دانلود کنید:

| نسخه APK | مناسب برای |
| :--- | :--- |
| **`universal`** | **پیشنهادی** برای اکثر کاربران — قابل نصب روی تمام معماری‌های پشتیبانی‌شده |
| `arm64-v8a` | گوشی‌ها و تبلت‌های جدید ۶۴ بیتی ARM (حجم کمتر) |
| `armeabi-v7a` | دستگاه‌های قدیمی‌تر ۳۲ بیتی ARM |
| `x86_64` | شبیه‌سازهای ۶۴ بیتی و تبلت/کروم‌بوک‌های x86_64 |
| `x86` | شبیه‌سازهای قدیمی ۳۲ بیتی |

3. فایل APK را نصب کنید و در صورت درخواست، مجوز **نصب از منابع ناشناس** را فعال نمایید.

> در هر انتشار، کتابخانه کامپایل‌شده `GooseRelayVPN-HN-<version>-release.aar` نیز همراه فایل‌های APK قرار می‌گیرد.

---

## شروع سریع

> پیش از اتصال، زیرساخت اصلی باید از طریق [kianmhz/GooseRelayVPN](https://github.com/kianmhz/GooseRelayVPN) آماده شده باشد:
> 1. اجرای **`goose-server`** روی یک VPS با IP عمومی.
> 2. دیپلوی **`apps_script/Code.gs`** در Google Apps Script و کپی کردن **Deployment ID**.
> 3. ساخت کلید ۶۴ کاراکتری hex با نام **`tunnel_key`** از طریق `scripts/gen-key.sh`.

### روش اول — ساخت دستی پروفایل
1. در تب **پروفایل‌ها** روی **`+`** بزنید و افزودن دستی را انتخاب کنید.
2. مقدار **`script_keys`** را خط‌به‌خط وارد کنید (`DEPLOYMENT_ID` یا `DEPLOYMENT_ID|account`).
3. کلید ۶۴ کاراکتری hex را در فیلد **`tunnel_key`** وارد کنید (باید با سرور یکی باشد).
4. در صورت نیاز **`google_host`** (پیش‌فرض `216.239.38.120`) و لیست **`sni`** را ویرایش کنید.
5. پروفایل را انتخاب کنید، به صفحه **خانه** برگردید و دکمه اتصال را لمس کنید.

### روش دوم — ایمپورت با لینک، QR کد، فایل JSON یا اشتراک
- **لینک اشتراک / ایمپورت دسته‌ای:** یک یا چند لینک `goose-relay://`، Base64 JSON یا JSON خام را از کلیپ‌بورد وارد کنید (خطوط شروع‌شده با `#`، `//` یا `;` نادیده گرفته می‌شوند).
- **لینک سابسکریپشن:** نشانی `http://` یا `https://` را در **پروفایل‌ها** اضافه کنید و با دکمه **Refresh** (`↻`) به‌صورت دستی همگام‌سازی کنید.
- **QR کد:** با اسکنر داخلی CameraX کد QR پروفایل را اسکن کنید.
- **فایل JSON:** فایل `.json` را مستقیماً با GooseRelayVPN باز کنید یا از داخل **تنظیمات پروفایل** ایمپورت نمایید.

---

## مرجع تنظیمات

### نمونه فایل JSON پروفایل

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

### فیلدهای پروفایل

| فیلد | نوع | پیش‌فرض | توضیحات |
| :--- | :--- | :--- | :--- |
| `name` | string | `"Imported"` | نام نمایشی پروفایل |
| `debug_timing` | boolean | `false` | فعال‌سازی لاگ‌های زمان‌بندی |
| `socks_host` | string | `"127.0.0.1"` | آدرس محلی SOCKS5 |
| `socks_port` | integer | `1080` | پورت محلی SOCKS5 (بازه `1–65535`) |
| `socks_user` | string | `""` | نام کاربری اختیاری SOCKS5 (همراه با `socks_pass`) |
| `socks_pass` | string | `""` | رمز عبور اختیاری SOCKS5 (همراه با `socks_user`) |
| `google_host` | string | `"216.239.38.120"` | IP گوگل برای Domain Fronting روی HTTPS |
| `sni` | array / CSV | دامنه‌های گوگل | لیست SNI برای TLS (`www.google.com`, `mail.google.com`, `accounts.google.com`) |
| `script_keys` | array / string | — | شناسه‌های دیپلوی‌منت Apps Script (`ID`، `ID\|account` یا `{"id":"...","account":"..."}`) |
| `tunnel_key` | string | — | کلید ۶۴ کاراکتری hex رمزنگاری AES-256-GCM (همسان با سرور) |
| `coalesce_step_ms` | integer | `0` | تأخیر تجمیع بسته‌های ارسالی به میلی‌ثانیه (`20–40` برای کاهش درخواست Apps Script؛ `0` = خاموش) |
| `idle_slots_per_bucket` | integer | `2` | اسلات‌های هم‌زمانی دانلود در هر باکت (`1–3`؛ برای حساب‌های تک‌دیپلوی مقدار `1` مناسب‌تر است) |

### مقادیر پیش‌فرض تنظیمات سراسری

| تنظیم | پیش‌فرض | توضیحات |
| :--- | :--- | :--- |
| **حالت اتصال** | `VPN` | `VPN` (تونل gVisor) یا `PROXY` (فقط SOCKS5) |
| **تفکیک تونل (Split Tunneling)** | خاموش | حالت‌ها: `فقط این برنامه‌ها` (`INCLUDE`) / `همه به‌جز این‌ها` (`EXCLUDE`) |
| **سرعت در اعلان** | روشن | نمایش سرعت لحظه‌ای آپلود و دانلود در اعلان پیش‌زمینه |
| **پورت SOCKS5 اشتراک اینترنت** | `8090` | بازه مجاز `1025–65535` (محدودیت غیرروت اندروید) |
| **پورت HTTP اشتراک اینترنت** | `8091` | بازه مجاز `1025–65535` (محدودیت غیرروت اندروید) |
| **احراز هویت اشتراک اینترنت** | اختیاری | در صورت فعال‌سازی، پر کردن هر دو فیلد نام کاربری و رمز الزامی است |

### فرمت‌ها و لینک‌های پشتیبانی‌شده
- **پروتکل URI پروفایل:** `goose-relay://` (داده JSON کدگذاری‌شده با Base64)
- **اشتراک (Subscription):** لینک‌های `http://` و `https://` (حداکثر ۲ مگابایت، تا ۵ ریدایرکت؛ فقط به‌روزرسانی دستی)
- **فایل پیکربندی:** فایل‌های `.json` (باز کردن مستقیم با `ACTION_VIEW` یا انتخابگر فایل)

---

## ساخت از سورس

### پیش‌نیازها
- **JDK 17**
- **Android SDK** سازگار با `compileSdk 36` و **Android NDK** (`ANDROID_HOME`، `ANDROID_NDK_HOME`)
- **Go 1.25.0+**
- ابزارهای **`gomobile` و `gobind`** (نسخه پین‌شده در `android/gomobile.version` به‌صورت خودکار توسط اسکریپت‌ها نصب می‌شود)

### ۱. ساخت فایل AAR پل Go Mobile

هر دو اسکریپت داخل یک پوشه موقت ایزوله اجرا می‌شوند تا فایل‌های `go.mod` و `go.sum` مخزن تغییر نکنند و خروجی `android/app/libs/gooserelayvpn.aar` تولید می‌شود. جزئیات بیشتر در [android/app/libs/README.md](android/app/libs/README.md).

**لینوکس / macOS (Bash):**
```bash
bash ./android/build_go_mobile.sh
```
> سورس جاری را با `tar` کپی می‌کند (به‌جز `.git`، پوشه‌های بیلد، `android/app/libs` و فایل‌های محرمانه محلی مثل `client_config.json`، `server_config.json` و `*.token`).

**ویندوز (CMD / PowerShell):**
```bat
android\build_go_mobile.bat
```
> سورس را با `robocopy` کپی می‌کند و دست‌نخورده ماندن `go.mod` و `go.sum` را بررسی می‌نماید.

> **بررسی خودکار AAR:** در ابتدای هر بیلد Gradle، تسک `:app:verifyMobileAar` اجرا می‌شود و در صورت نبودن، خراب بودن یا قدیمی بودن `android/app/libs/gooserelayvpn.aar` (نبود `startTunGvisor`/`isTunGvisorRunning` یا وجود نمادهای قدیمی `tun2socks`/`FakeDNS`/`startTunBridge`/`stopTunBridge`) بیلد را متوقف می‌کند.

### ۲. ساخت APK دیباگ

```bash
cd android
./gradlew :app:assembleDebug
```

فایل‌های APK خروجی (نسخه‌های ABI و فایل عمومی `GooseRelayVPN.apk`) در مسیر `android/app/build/outputs/apk/debug/` قرار می‌گیرند.

### ۳. ساخت نسخه ریلیز امضاشده (محلی)

تنظیمات امضا از متغیرهای محیطی زیر در `android/app/build.gradle.kts` خوانده می‌شوند:

| متغیر | الزامی | توضیحات |
| :--- | :---: | :--- |
| `ANDROID_SIGNING_ENABLED` | بله | برای امضا با کلید ریلیز باید برابر `true` باشد |
| `ANDROID_KEYSTORE_PATH` | بله | مسیر مطلق فایل keystore (`.jks`) |
| `ANDROID_KEYSTORE_PASSWORD` | بله | رمز keystore |
| `ANDROID_KEY_ALIAS` | بله | نام مستعار کلید امضا |
| `ANDROID_KEY_PASSWORD` | بله | رمز کلید |
| `ANDROID_VERSION_NAME` | خیر | نام نسخه (پیش‌فرض: `1.7.1`) |
| `ANDROID_VERSION_CODE` | خیر | کد عددی نسخه (پیش‌فرض: `1`) |

```bash
cd android
./gradlew :app:assembleRelease   # فایل‌های APK (split + universal)
./gradlew :app:bundleRelease     # باندل گوگل پلی (app-release.aab)
```

---

## تست و اعتبارسنجی

دستورات بررسی همان مواردی هستند که در CI اجرا می‌شوند:

```bash
# تست‌های واحد اندروید (۲۴ فایل تست JVM) و lint
cd android && ./gradlew :app:testDebugUnitTest :app:lintDebug

# تست‌های هسته Go (به‌جز ریشه و پکیج سطح بالای mobile)
go test -count=1 $(go list ./... | grep -v -e '^github.com/kianmhz/GooseRelayVPN$' -e '^github.com/kianmhz/GooseRelayVPN/mobile')

# تست‌های پل gVisor TUN (اجرا‌شده در CI)
go test -count=1 ./mobile/tun/... -v

# بررسی استاتیک و فرمت کد Go
go vet ./mobile/...
gofmt -l mobile/
```

---

## ورکفلوهای CI/CD

| ورکفلو | محرک | اقدامات و خروجی‌ها |
| :--- | :--- | :--- |
| [`.github/workflows/android-ci.yml`](.github/workflows/android-ci.yml) | Push / PR روی `main` و `master` | ساخت AAR، ساخت Debug APK، اجرای `:app:testDebugUnitTest` و `:app:lintDebug`، کامپایل تست‌های instrumented و آپلود `goose-relay-android-debug-universal-apk` و `gooserelayvpn-aar` |
| [`.github/workflows/go-test.yml`](.github/workflows/go-test.yml) | Push / PR روی `main` و `master` | اجرای تست‌های Go هسته و `go test -count=1 ./mobile/tun/... -v` |
| [`.github/workflows/release-manual.yml`](.github/workflows/release-manual.yml) | اجرای دستی (`workflow_dispatch`) | اعتبارسنجی تگ SemVer، دیکد `ANDROID_KEYSTORE_BASE64`، ساخت AAR و APKهای امضاشده (`GooseRelayVPN-HN-<ver>-<abi>-release.apk`) و انتشار GitHub Release |

---

## ساختار مخزن

```text
GooseRelayVPN/
├── android/                     # پروژه اندروید Gradle (Kotlin, Compose, Hilt, Room v6, DataStore)
│   ├── app/src/main/java/       # صفحات UI، ناوبری، سرویس‌ها، مخازن داده و ابزارها
│   ├── app/src/main/res/        # منابع چندزبانه (en, fa, zh-CN, ru) و تنظیمات XML
│   ├── app/src/test/            # ۲۴ فایل تست واحد JVM
│   ├── app/libs/                # فایل gooserelayvpn.aar (خارج از گیت) و README.md
│   ├── build_go_mobile.sh       # اسکریپت ساخت ایزوله AAR در لینوکس/macOS
│   ├── build_go_mobile.bat      # اسکریپت ساخت ایزوله AAR در ویندوز
│   └── gomobile.version         # نسخه پین‌شده gomobile/gobind
├── mobile/                      # پکیج پل ارتباطی gomobile
│   ├── mobile.go                # API خروجی Mobile.* (چرخه حیات کلاینت، gVisor TUN، پهنای باند)
│   └── tun/                     # پل gVisor TUN، نگاشت Fake-IP DNS و تست‌های Go
├── internal/ & cmd/             # هسته Go بالادستی GooseRelayVPN (فقط‌خواندنی)
├── apps_script/                 # کد Google Apps Script برای دیپلوی (Code.gs)
├── scripts/                     # ابزارهای تولید کلید و راه‌اندازی سرور
├── logo/                        # لوگو پروژه (logo.png)
├── screenshots/                 # تصاویر برنامه (en/, fa/)
├── .github/workflows/           # ورکفلوهای CI/CD
├── AGENTS.md                    # قراردادها و راهنمای مشارکت در مخزن
├── LICENSE                      # لایسنس MIT
├── README.md                    # مستندات انگلیسی
├── README_FA.md                 # مستندات فارسی (RTL)
├── README_ZH.md                 # مستندات چینی ساده‌شده
└── README_RU.md                 # مستندات روسی
```

---

## مجوزهای اندروید

| مجوز | دلیل استفاده |
| :--- | :--- |
| `INTERNET` | برقراری ارتباط با endpointهای Google Apps Script و دریافت لینک‌های اشتراک |
| `ACCESS_NETWORK_STATE` | پایش وضعیت و تغییرات اتصال شبکه |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | حفظ پایداری تونل VPN در پس‌زمینه (سازگار با اندروید ۱۴+) |
| `POST_NOTIFICATIONS` | نمایش وضعیت اتصال و سرعت لحظه‌ای در نوار اعلان |
| `RECEIVE_BOOT_COMPLETED` | تعریف‌شده برای پشتیبانی احتمالی اجرا هنگام راه‌اندازی دستگاه |
| `WAKE_LOCK` | جلوگیری از متوقف شدن ترافیک تونل هنگام خاموش بودن صفحه |
| `CAMERA` *(اختیاری)* | فقط برای اسکن QR کد درون‌برنامه‌ای؛ دستگاه‌های بدون دوربین هم پشتیبانی می‌شوند |

---

## نکات امنیتی و حریم خصوصی

- فایل‌های APK را فقط از بخش رسمی [GitHub Releases](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient/releases) دریافت کنید یا خودتان از سورس بیلد بگیرید.
- هیچ‌گاه `tunnel_key`، `script_keys`، اطلاعات احراز هویت SOCKS یا فایل JSON کامل پروفایل را به‌صورت عمومی منتشر نکنید.
- پیش از ارسال لاگ یا اسکرین‌شات در گزارش باگ، شناسه‌ها، کلیدها و IPهای حساس را مخفی کنید.
- هنگام فعال کردن **اشتراک‌گذاری اینترنت (LAN Sharing)** در شبکه‌های Wi-Fi نامطمئن، حتماً نام کاربری و رمز عبور قوی تنظیم نمایید.
- توجه: فایل `android/app/src/main/res/xml/network_security_config.xml` در حال حاضر ترافیک HTTP غیررمزگذاری‌شده را به‌صورت سراسری مجاز می‌کند (مثلاً برای لینک‌های اشتراک HTTP)، و `android:allowBackup="true"` در `AndroidManifest.xml` فعال است.

---

## عیب‌یابی

| مشکل | راه‌حل |
| :--- | :--- |
| **خطای نصب / آپدیت انجام نمی‌شود** | اگر نسخه قبلی با کلید امضای متفاوت (مثلاً دیباگ یا ریلیز دیگر) نصب است، ابتدا آن را حذف کرده و دوباره نصب کنید. |
| **خطای اشغال بودن پورت SOCKS** | اتصال را قطع کنید، چند ثانیه صبر نمایید و دوباره متصل شوید؛ مطمئن شوید اپ دیگری روی پورت `1080` (یا پورت تنظیم‌شده) اجرا نیست. |
| **در حال آماده‌سازی می‌ماند یا ترافیک عبور نمی‌کند** | `script_keys`، کلید ۶۴ کاراکتری `tunnel_key` (همسان با سرور)، مجوز VPN و تنظیمات Split Tunnel را بررسی کنید و تب **لاگ‌ها** (`Core` و `Android`) را ببینید. |
| **سرعت پایین یا اتمام سهمیه** | مقادیر مختلف `google_host` را امتحان کنید، `coalesce_step_ms` را روی `20–40` بگذارید یا `idle_slots_per_bucket` را تنظیم کنید (`1` برای حساب‌های تک‌دیپلوی). |
| **خطای ایمپورت پروفایل / QR / لینک** | از معتبر بودن JSON یا لینک `goose-relay://` با Base64 صحیح مطمئن شوید؛ لینک اشتراک باید `http://` یا `https://` و زیر ۲ مگابایت باشد. |
| **خطای پورت در اشتراک‌گذاری اینترنت** | پورت‌ها باید در بازه `1025–65535` و متفاوت از هم باشند؛ در صورت فعال بودن احراز هویت، نام کاربری و رمز باید دقیقاً مطابقت داشته باشند. |
| **خطای بیلد `verifyMobileAar`** | اسکریپت `bash ./android/build_go_mobile.sh` (لینوکس/macOS) یا `android\build_go_mobile.bat` (ویندوز) را اجرا کنید تا AAR جدید ساخته شود. |
| **خطای NDK یا `gomobile`** | از نصب Go نسخه `1.25.0+` و Android NDK مطمئن شوید و متغیرهای `ANDROID_HOME` و `ANDROID_NDK_HOME` را بررسی کنید. |

---

## مشارکت در توسعه

از مشارکت شما استقبال می‌کنیم! لطفاً قراردادهای فایل [AGENTS.md](AGENTS.md) را رعایت کنید:
- از استاندارد **Conventional Commits** استفاده کنید (`feat(ui):`، `fix(android):`، `chore(mobile):`، `docs(readme):`).
- در تغییرات سمت اندروید به `go.mod`، `go.sum` و هسته `internal/` دست نزنید.
- پیش از ارسال PR، دستور `./gradlew :app:testDebugUnitTest :app:lintDebug` (و برای تغییرات Go دستور `go vet ./mobile/...`) را اجرا کنید.
- در رابط کاربری Compose از توکن‌های `MdvTokens` و کامپوننت‌های `ui/components/mdv/` استفاده کنید و ترجمه‌ها را در تمام زبان‌های `en`، `fa`، `zh-CN` و `ru` همگام نگه دارید.

---

## سلب مسئولیت

این ابزار صرفاً برای استفاده‌های آموزشی، پژوهشی و مجاز شبکه ارائه شده است. مسئولیت رعایت قوانین محلی، سیاست‌های مدیر شبکه و شرایط استفاده از سرویس‌های زیرساخت بر عهده کاربر است و توسعه‌دهندگان هیچ مسئولیتی در قبال سوءاستفاده یا خسارت ندارند.

## لایسنس

این پروژه تحت **لایسنس MIT** منتشر شده است. متن کامل در فایل [LICENSE](LICENSE) موجود است.

## قدردانی

- **هسته اصلی:** پروژه [GooseRelayVPN](https://github.com/kianmhz/GooseRelayVPN) اثر [kianmhz](https://github.com/kianmhz) و مشارکت‌کنندگان آن
- **کلاینت اندروید:** توسعه‌دهندگان و تسترهای جامعه [Hidden-Node/GooseRelayVPN-AndroidClient](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient)
- **الهام گرفته از:** [MasterHttpRelayVPN](https://github.com/masterking32/MasterHttpRelayVPN)
- **کتابخانه‌های متن‌باز کلیدی:** gVisor، Jetpack Compose، Material 3، Hilt، Room، DataStore، CameraX، ZXing، Gson، `go-socks5` و `gomobile`

</div>
