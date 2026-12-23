<div align="center">
  <img src="logo/logo.png" alt="Логотип GooseRelayVPN" width="112" height="112" />

  <h1>Android-клиент GooseRelayVPN</h1>
  <p><strong>Редакция GooseRelay-HN</strong> — современный Android-клиент на Kotlin и Jetpack Compose поверх Go-ядра GooseRelayVPN со встроенным мостом gVisor TUN.</p>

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
    <img src="https://img.shields.io/badge/Version-v1.7.1-0EA5E9" alt="Версия приложения и ядра" />
    <img src="https://img.shields.io/badge/Locales-EN%20%7C%20FA%20%7C%20ZH--CN%20%7C%20RU-6366F1" alt="Поддерживаемые языки" />
  </p>

  <p>
    <a href="README.md">English</a> | <a href="README_FA.md">فارسی</a> | <a href="README_ZH.md">简体中文</a> | <strong>Русский</strong>
  </p>

  <p>
    <a href="#скриншоты">Скриншоты</a> •
    <a href="#возможности">Возможности</a> •
    <a href="#архитектура">Архитектура</a> •
    <a href="#скачивание-и-установка">Скачать</a> •
    <a href="#быстрый-старт">Быстрый старт</a> •
    <a href="#справочник-конфигурации">Конфигурация</a> •
    <a href="#сборка-из-исходного-кода">Сборка</a> •
    <a href="#устранение-неполадок">Устранение неполадок</a>
  </p>
</div>

---

## Обзор

**Android-клиент GooseRelayVPN (редакция GooseRelay-HN)** переносит экосистему туннелирования [GooseRelayVPN](https://github.com/kianmhz/GooseRelayVPN) на Android с адаптивным и доступным интерфейсом **Material 3 / Jetpack Compose**. Приложение отображает статистику релея в реальном времени, поддерживает управление профилями и подписками, работу с QR-кодами/JSON/ссылками, раздачу интернета в локальной сети (LAN) и локализацию на четыре языка (включая нативный RTL для персидского).

Трафик проходит через локальный SOCKS5-прокси, шифруется по алгоритму **AES-256-GCM** ключом `tunnel_key` из профиля, передаётся по HTTPS через развёртывания **Google Apps Script** (domain fronting) и выходит в интернет через ваш **VPS** с запущенным `goose-server`.

### Апстрим и область ответственности репозитория

| Компонент | Описание |
| :--- | :--- |
| **Апстрим-ядро** | [`kianmhz/GooseRelayVPN`](https://github.com/kianmhz/GooseRelayVPN) (встроенное ядро `v1.7.1`) |
| **Репозиторий Android-клиента** | [`Hidden-Node/GooseRelayVPN-AndroidClient`](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient) |
| **Интеграция моста** | Go-ядро + стек `gVisor`, скомпилированные через `gomobile` в `android/app/libs/gooserelayvpn.aar` |
| **Application ID** | `com.gooserelay.gooserelayvpn` |

> **Примечание:** Этот репозиторий сосредоточен на Android-приложении (`android/`) и мосте `gomobile` (`mobile/`). Апстрим-ядро Go (`internal/`) следует рассматривать как код только для чтения при изменениях со стороны Android; скрипты сборки Android не изменяют `go.mod` / `go.sum`.

---

## Скриншоты

### Главный экран — жизненный цикл подключения

| Отключено | Подключение | Подключено (телеметрия) | Ошибка |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/en/01_home_disconnected.png" width="210" alt="Отключено" /> | <img src="screenshots/en/02_home_connecting.png" width="210" alt="Подключение" /> | <img src="screenshots/en/03_home_connected.png" width="210" alt="Подключено" /> | <img src="screenshots/en/04_home_error.png" width="210" alt="Ошибка" /> |

### Основные экраны

| Профили | Структурированные логи | Общие настройки | Настройки профиля |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/en/05_profiles_list.png" width="210" alt="Список профилей" /> | <img src="screenshots/en/07_logs_populated.png" width="210" alt="Логи" /> | <img src="screenshots/en/09_global_settings.png" width="210" alt="Общие настройки" /> | <img src="screenshots/en/10_profile_settings.png" width="210" alt="Настройки профиля" /> |

<details>
  <summary><strong>Ещё экраны (О приложении и пустые состояния)</strong></summary>
  <br />

| О приложении | Профили (пусто) | Логи (пусто) |
| :---: | :---: | :---: |
| <img src="screenshots/en/11_info_screen.png" width="200" alt="О приложении" /> | <img src="screenshots/en/06_profiles_empty.png" width="200" alt="Пустой список профилей" /> | <img src="screenshots/en/08_logs_empty.png" width="200" alt="Пустые логи" /> |

</details>

<details>
  <summary><strong>Нативный RTL-предпросмотр (персидский / فارسی)</strong></summary>
  <br />

| Главный (подключено) | Профили | Логи | Общие настройки |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/fa/fa_01_home_connected.png" width="200" alt="Персидский главный экран" /> | <img src="screenshots/fa/fa_02_profiles_list.png" width="200" alt="Персидский список профилей" /> | <img src="screenshots/fa/fa_03_logs_populated.png" width="200" alt="Персидские логи" /> | <img src="screenshots/fa/fa_04_global_settings.png" width="200" alt="Персидские настройки" /> |

</details>

---

## Возможности

### Подключение и маршрутизация
- **Два режима подключения:** системный **VPN** (`VpnService` + стек gVisor) или режим **PROXY** (только локальный SOCKS5).
- **Мост gVisor TUN:** пользовательский TCP/IP-стек на чистом Go (`mobile/tun/gvisor_bridge.go`) — устаревший движок `tun2socks` / FakeDNS полностью удалён. DNS (UDP/53) обрабатывается **внутри процесса** с fake-IP (`240.0.0.0/4`, адрес peer `198.18.0.2`), а TCP-соединения пересылаются через локальный SOCKS5 для удалённого разрешения доменов на выходном узле.
- **Шифрование туннеля AES-256-GCM:** индивидуальный ключ `tunnel_key` для каждого профиля, HTTPS domain fronting с настраиваемым `google_host` и списком SNI.
- **Раздельное туннелирование (Split Tunneling):** маршрутизация **только выбранных приложений** (`INCLUDE`) или **всех, кроме выбранных** (`EXCLUDE`).
- **Раздача интернета по LAN:** встроенные локальные прокси **SOCKS5** (по умолчанию порт `8090`) и **HTTP** (по умолчанию порт `8091`) с опциональной аутентификацией по логину и паролю (RFC 1929 / HTTP Basic со сравнением за постоянное время).
- **Плитка быстрых настроек:** подключение и отключение прямо из шторки уведомлений Android (`VpnTileService`).
- **Постоянное уведомление:** опциональное отображение текущей скорости загрузки и выгрузки.

### Профили, подписки и импорт/экспорт
- **Управление профилями:** создание, выбор, редактирование, экспорт и удаление профилей в **Room Database v6** с автоматическими миграциями (`4 → 5 → 6`).
- **Группы подписок:** импорт URL-подписок `http://` и `https://` (до 2 МБ, не более 5 перенаправлений), фильтрация профилей по чипам подписок и ручное обновление в одно нажатие.
- **Ссылки и пакетный импорт:** импорт одиночных или многострочных наборов ссылок `goose-relay://` (Base64), «голого» Base64 JSON или обычного JSON (через буфер обмена, Intent или файл).
- **Работа с QR-кодами:** генерация QR-кодов (ZXing) и сканирование в реальном времени встроенным сканером CameraX (`ScannerActivity`).
- **JSON и буфер обмена:** импорт/экспорт файлов `.json` (включая системный `ACTION_VIEW`) и экспорт/импорт общих настроек через буфер обмена (учётные данные раздачи исключаются).
- **Автосохранение:** изменения профилей и общих настроек сохраняются автоматически.

### Телеметрия и диагностика
- **Дашборд телеметрии на главном экране:** таймер сессии, скорость и объём загрузки/выгрузки, активные соединения, сессии (открытые/закрытые), запросы (успешные/неуспешные), трафик ядра (исх./вх.), статус аккаунтов (`acc#1:ok` и т. д.) и адрес SOCKS5.
- **Структурированный просмотр логов:** кольцевой буфер на 2 000 строк, фильтры `All` / `Core` / `Android`, счётчики `Entries` / `Errors` / `Warnings`, метки уровней (`INFO`, `WARN`, `ERROR`), автопрокрутка, отправка и очистка.

### Локализация, доступность и совместимость
- **4 языка интерфейса:** английский (`en`), персидский (`fa`, полный RTL), упрощённый китайский (`zh-CN`) и русский (`ru`) со встроенным переключателем языка (`AppLocalesMetadataHolderService` + `locales_config.xml`).
- **Поддержка TalkBack:** семантические заголовки, роли и локализованные описания доступности на экранах Compose.
- **Адаптивный дизайн:** тёмная дизайн-система Material 3 на базе `MdvTokens` для портретной и широкой ориентации.
- **Широкая совместимость:** **Android 5.0+ (API 21)** — **Android 16 (compileSdk/targetSdk 36)**, архитектуры `arm64-v8a`, `armeabi-v7a`, `x86_64` и `x86`.

---

## Архитектура

```mermaid
flowchart TB
    subgraph UI["Android-приложение (Kotlin · Jetpack Compose · Material 3 · Hilt)"]
        Screens["Главная · Профили · Логи · Настройки · О приложении"]
        QR["ScannerActivity (CameraX + ZXing)"]
        Tile["Плитка быстрых настроек (VpnTileService)"]
        DB["Room DB v6 (Профили и подписки) + DataStore"]
    end

    subgraph SVC["Сервисы Android"]
        VpnSvc["GooseRelayVpnService (VpnService · Foreground SpecialUse)"]
        ShareSrv["SharingServer (LAN SOCKS5 :8090 / HTTP :8091)"]
    end

    subgraph BRIDGE["Мост Go Mobile (gooserelayvpn.aar через gomobile)"]
        MobAPI["mobile/mobile.go (StartClient · StopClient · StartTunGvisor · GetTunBandwidth)"]
        Tun["mobile/tun/gvisor_bridge.go (пользовательский TCP/IP-стек gVisor)"]
    end

    subgraph CORE["Апстрим-ядро Go GooseRelayVPN (internal/)"]
        Carrier["Carrier · AES-256-GCM фрейминг · coalescing · бакеты квот"]
        Socks["Локальный SOCKS5-сервер (RFC 1928 / опционально RFC 1929)"]
    end

    Screens --> DB
    Screens --> VpnSvc
    QR --> DB
    Tile --> VpnSvc
    VpnSvc --> ShareSrv
    VpnSvc -->|"TUN FD + конфиг"| MobAPI
    MobAPI --> Tun
    Tun -->|"DNS (UDP/53) внутри процесса Fake-IP"| Tun
    Tun -->|"TCP через loopback SOCKS5"| Socks
    ShareSrv -->|"SOCKS5-туннель"| Socks
    MobAPI --> Socks
    Socks --> Carrier
    Carrier -->|"HTTPS Domain Fronting"| GAS["Google Apps Script → VPS (goose-server)"]
```

---

## Экраны и компоненты

| Экран / компонент | Маршрут / класс | Назначение |
| :--- | :--- | :--- |
| **Главная (Home)** | `home` | Кнопка подключения, таймер сессии, скорость и объём трафика, статистика ядра релея (соединения, сессии, запросы, трафик, аккаунты) и адрес SOCKS5 |
| **Профили (Profiles)** | `profiles` | Список и CRUD профилей, чипы подписок и ручное обновление, пакетный импорт ссылок/JSON/буфера/QR, экспорт и пустое состояние |
| **Логи (Logs)** | `logs` | Лента на 2 000 строк с фильтрами `All` / `Core` / `Android`, счётчиками, автопрокруткой, отправкой и очисткой |
| **Общие настройки** | `settings` | Язык, режим подключения (`VPN` / `PROXY`), раздельное туннелирование, скорость в уведомлении, раздача по LAN и буфер обмена |
| **Настройки профиля** | `profile_settings/{profileId}` | `debug_timing`, хост/порт/авторизация SOCKS5, `google_host`, `sni`, `script_keys`, `tunnel_key`, `coalesce_step_ms`, `idle_slots_per_bucket` и импорт из файла/буфера |
| **О приложении (Info)** | `info` | Описание проекта, ссылки на GitHub ядра и клиента, версии приложения и движка |
| **Сканер QR** | `ScannerActivity` | Вертикальный сканер QR-кодов в реальном времени (CameraX + ZXing) |
| **Плитка QS** | `VpnTileService` | Быстрый переключатель VPN в шторке уведомлений |

---

## Скачивание и установка

1. Откройте страницу [**Releases**](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient/releases) репозитория.
2. Скачайте подписанный APK (`GooseRelayVPN-HN-<version>-<abi>-release.apk`):

| Вариант APK | Для каких устройств |
| :--- | :--- |
| **`universal`** | **Рекомендуется** большинству пользователей — подходит для всех поддерживаемых устройств |
| `arm64-v8a` | Современные 64-битные ARM-смартфоны и планшеты (меньший размер) |
| `armeabi-v7a` | Более старые 32-битные ARM-устройства |
| `x86_64` | 64-битные эмуляторы и планшеты/Chromebook на x86_64 |
| `x86` | Старые 32-битные эмуляторы |

3. Установите APK. При необходимости разрешите **установку из неизвестных источников** для браузера или файлового менеджера.

> Вместе с APK в релизах также публикуется скомпилированная библиотека `GooseRelayVPN-HN-<version>-release.aar`.

---

## Быстрый старт

> Перед подключением необходимо развернуть серверную инфраструктуру по инструкции [kianmhz/GooseRelayVPN](https://github.com/kianmhz/GooseRelayVPN):
> 1. Запустить **`goose-server`** на VPS с публичным IP.
> 2. Развернуть **`apps_script/Code.gs`** как веб-приложение Google Apps Script и сохранить **Deployment ID**.
> 3. Сгенерировать 64-символьный hex-ключ **`tunnel_key`** с помощью `scripts/gen-key.sh`.

### Вариант A — создание профиля вручную
1. Откройте вкладку **Профили** и нажмите **`+`** для ручного добавления.
2. Укажите **`script_keys`** (по одному на строку: `DEPLOYMENT_ID` или `DEPLOYMENT_ID|account`).
3. Введите 64-символьный hex-ключ **`tunnel_key`** (должен совпадать с сервером).
4. При необходимости измените **`google_host`** (по умолчанию `216.239.38.120`) и список **`sni`**.
5. Выберите профиль, вернитесь на **Главную** и нажмите кнопку питания для **подключения**.

### Вариант B — импорт по ссылке, QR-коду, JSON или подписке
- **Deep Link / пакетный импорт:** вставьте одну или несколько ссылок `goose-relay://`, «голый» Base64 JSON или обычный JSON (строки с `#`, `//` и `;` игнорируются как комментарии).
- **URL подписки:** добавьте ссылку `http://` или `https://` в разделе **Профили** и нажмите кнопку обновления (`↻`).
- **QR-код:** отсканируйте QR-код профиля встроенным сканером CameraX.
- **JSON-файл:** откройте файл `.json` напрямую в GooseRelayVPN или импортируйте из **Настроек профиля**.

---

## Справочник конфигурации

### Пример JSON профиля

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

### Поля профиля

| Поле | Тип | По умолчанию | Описание |
| :--- | :--- | :--- | :--- |
| `name` | string | `"Imported"` | Отображаемое имя профиля |
| `debug_timing` | boolean | `false` | Включить отладочные логи таймингов |
| `socks_host` | string | `"127.0.0.1"` | Локальный адрес SOCKS5 |
| `socks_port` | integer | `1080` | Локальный порт SOCKS5 (`1–65535`) |
| `socks_user` | string | `""` | Опциональный логин SOCKS5 (задаётся в паре с `socks_pass`) |
| `socks_pass` | string | `""` | Опциональный пароль SOCKS5 (задаётся в паре с `socks_user`) |
| `google_host` | string | `"216.239.38.120"` | IP Google для HTTPS domain fronting |
| `sni` | array / CSV | домены Google | Имена хостов SNI для TLS (`www.google.com`, `mail.google.com`, `accounts.google.com`) |
| `script_keys` | array / string | — | Идентификаторы развёртываний Apps Script (`ID`, `ID\|account` или `{"id":"...","account":"..."}`) |
| `tunnel_key` | string | — | 64-символьный hex-ключ AES-256-GCM (должен совпадать с сервером) |
| `coalesce_step_ms` | integer | `0` | Адаптивная задержка объединения исходящих запросов в мс (рекомендуется `20–40` для снижения числа вызовов Apps Script; `0` = выкл.) |
| `idle_slots_per_bucket` | integer | `2` | Число слотов параллельной загрузки на бакет (`1–3`; для аккаунтов с одним развёртыванием используйте `1`) |

### Значения по умолчанию в общих настройках

| Параметр | По умолчанию | Примечание |
| :--- | :--- | :--- |
| **Режим подключения** | `VPN` | `VPN` (gVisor TUN) или `PROXY` (только SOCKS5) |
| **Раздельное туннелирование** | Выкл. | Режимы: `Только эти приложения` (`INCLUDE`) / `Все, кроме этих` (`EXCLUDE`) |
| **Скорость в уведомлении** | Вкл. | Отображает текущую скорость загрузки и выгрузки |
| **Порт SOCKS5 раздачи LAN** | `8090` | Допустимый диапазон `1025–65535` (ограничение Android без root) |
| **Порт HTTP раздачи LAN** | `8091` | Допустимый диапазон `1025–65535` (ограничение Android без root) |
| **Авторизация LAN** | Опционально | При включении требуются и логин, и пароль |

### Поддерживаемые форматы импорта и схемы
- **URI-схема профиля:** `goose-relay://` (JSON в кодировке Base64)
- **Подписки:** ссылки `http://` и `https://` (до 2 МБ, до 5 перенаправлений; только ручное обновление)
- **Файлы конфигурации:** `.json` (системный `ACTION_VIEW` или выбор файла)

---

## Сборка из исходного кода

### Требования
- **JDK 17**
- **Android SDK** для `compileSdk 36` и **Android NDK** (`ANDROID_HOME`, `ANDROID_NDK_HOME`)
- **Go 1.25.0+**
- **`gomobile` и `gobind`** (автоматически устанавливаются скриптами сборки в версии из `android/gomobile.version`)

### 1. Сборка Go Mobile AAR

Оба скрипта работают в изолированной временной директории, поэтому `go.mod` и `go.sum` в репозитории не затрагиваются. Результат сохраняется в `android/app/libs/gooserelayvpn.aar`. Подробнее: [android/app/libs/README.md](android/app/libs/README.md).

**Linux / macOS (Bash):**
```bash
bash ./android/build_go_mobile.sh
```
> Копирует рабочее дерево через `tar` (исключая `.git`, каталоги сборки, `android/app/libs` и локальные секреты: `client_config.json`, `server_config.json`, `*.token`).

**Windows (CMD / PowerShell):**
```bat
android\build_go_mobile.bat
```
> Копирует рабочее дерево через `robocopy` и проверяет неизменность `go.mod` и `go.sum`.

> **Проверка AAR:** перед `preBuild` выполняется задача `:app:verifyMobileAar`, которая прерывает сборку, если `android/app/libs/gooserelayvpn.aar` отсутствует, повреждён, не содержит `startTunGvisor`/`isTunGvisorRunning` либо включает устаревшие маркеры (`tun2socks`, `FakeDNS`, `startTunBridge`, `stopTunBridge`).

### 2. Сборка Debug APK

```bash
cd android
./gradlew :app:assembleDebug
```

Готовые APK (разделённые по ABI и универсальный `GooseRelayVPN.apk`) появляются в `android/app/build/outputs/apk/debug/`.

### 3. Сборка подписанного Release APK или App Bundle (локально)

Параметры подписи читаются из переменных окружения в `android/app/build.gradle.kts`:

| Переменная | Обязательна | Описание |
| :--- | :---: | :--- |
| `ANDROID_SIGNING_ENABLED` | Да | Установите `true` для подписи релизным ключом |
| `ANDROID_KEYSTORE_PATH` | Да | Абсолютный путь к файлу keystore (`.jks`) |
| `ANDROID_KEYSTORE_PASSWORD` | Да | Пароль keystore |
| `ANDROID_KEY_ALIAS` | Да | Алиас ключа подписи |
| `ANDROID_KEY_PASSWORD` | Да | Пароль ключа |
| `ANDROID_VERSION_NAME` | Нет | Имя версии (по умолчанию `1.7.1`) |
| `ANDROID_VERSION_CODE` | Нет | Целочисленный код версии (по умолчанию `1`) |

```bash
cd android
./gradlew :app:assembleRelease   # Split + universal APK
./gradlew :app:bundleRelease     # Play App Bundle (app-release.aab)
```

---

## Тестирование и проверка

Запуск тех же проверок, что выполняются в CI:

```bash
# Модульные тесты Android (24 файла JVM-тестов) и lint
cd android && ./gradlew :app:testDebugUnitTest :app:lintDebug

# Тесты Go-ядра (кроме корневого и верхнеуровневого пакета mobile)
go test -count=1 $(go list ./... | grep -v -e '^github.com/kianmhz/GooseRelayVPN$' -e '^github.com/kianmhz/GooseRelayVPN/mobile')

# Тесты моста gVisor TUN (выполняются в CI)
go test -count=1 ./mobile/tun/... -v

# Статический анализ и проверка форматирования Go
go vet ./mobile/...
gofmt -l mobile/
```

---

## Рабочие процессы CI/CD

| Workflow | Триггер | Действия и артефакты |
| :--- | :--- | :--- |
| [`.github/workflows/android-ci.yml`](.github/workflows/android-ci.yml) | Push / PR в `main`, `master` | Сборка Go AAR, Debug APK, запуск `:app:testDebugUnitTest` и `:app:lintDebug`, компиляция инструментальных тестов, загрузка `goose-relay-android-debug-universal-apk` и `gooserelayvpn-aar` |
| [`.github/workflows/go-test.yml`](.github/workflows/go-test.yml) | Push / PR в `main`, `master` | Запуск тестов Go-ядра и `go test -count=1 ./mobile/tun/... -v` |
| [`.github/workflows/release-manual.yml`](.github/workflows/release-manual.yml) | Ручной `workflow_dispatch` | Проверка SemVer-тега, декодирование `ANDROID_KEYSTORE_BASE64`, сборка AAR и подписанных split/universal APK (`GooseRelayVPN-HN-<ver>-<abi>-release.apk`), публикация GitHub Release |

---

## Структура репозитория

```text
GooseRelayVPN/
├── android/                     # Android-проект Gradle (Kotlin, Compose, Hilt, Room v6, DataStore)
│   ├── app/src/main/java/       # Экраны UI, навигация, сервисы, репозитории и утилиты
│   ├── app/src/main/res/        # Локализованные ресурсы (en, fa, zh-CN, ru) и XML-конфиги
│   ├── app/src/test/            # 24 файла JVM-тестов
│   ├── app/libs/                # Собранный gooserelayvpn.aar (в .gitignore) и README.md
│   ├── build_go_mobile.sh       # Изолированная сборка gomobile AAR (Linux/macOS)
│   ├── build_go_mobile.bat      # Изолированная сборка gomobile AAR (Windows)
│   └── gomobile.version         # Зафиксированная версия gomobile/gobind
├── mobile/                      # Go-пакет моста gomobile
│   ├── mobile.go                # Экспортируемый API Mobile.* (клиент, gVisor TUN, трафик)
│   └── tun/                     # Мост gVisor TUN, fake-IP DNS и Go-тесты
├── internal/ & cmd/             # Апстрим-ядро Go GooseRelayVPN (только чтение)
├── apps_script/                 # Код Google Apps Script (Code.gs)
├── scripts/                     # Генерация ключей и серверные скрипты
├── logo/                        # Логотип проекта (logo.png)
├── screenshots/                 # Скриншоты приложения (en/, fa/)
├── .github/workflows/           # CI/CD workflows
├── AGENTS.md                    # Соглашения репозитория и правила для контрибьюторов
├── LICENSE                      # Лицензия MIT
├── README.md                    # Документация на английском
├── README_FA.md                 # Документация на персидском (RTL)
├── README_ZH.md                 # Документация на упрощённом китайском
└── README_RU.md                 # Документация на русском
```

---

## Разрешения Android

| Разрешение | Назначение |
| :--- | :--- |
| `INTERNET` | Подключение к конечным точкам Google Apps Script и загрузка подписок |
| `ACCESS_NETWORK_STATE` | Отслеживание состояния и доступности сети |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | Стабильная работа VPN-туннеля в фоне (совместимо с Android 14+) |
| `POST_NOTIFICATIONS` | Отображение статуса подключения и опциональной скорости трафика |
| `RECEIVE_BOOT_COMPLETED` | Заявлено для возможной поддержки автозапуска в будущем |
| `WAKE_LOCK` | Предотвращение остановки активного туннеля во время сна устройства |
| `CAMERA` *(опционально)* | Используется только для встроенного сканирования QR-кодов; устройства без камеры поддерживаются |

---

## Безопасность и конфиденциальность

- Скачивайте APK только из официальных [GitHub Releases](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient/releases) или собирайте их самостоятельно из исходного кода.
- Никогда не публикуйте `tunnel_key`, `script_keys`, учётные данные SOCKS или необработанные JSON-файлы профилей.
- Перед отправкой логов или скриншотов в отчётах об ошибках скрывайте ключи, ID развёртываний и чувствительные IP-адреса.
- При включении **раздачи интернета по LAN** в недоверенных Wi-Fi сетях всегда задавайте надёжные **логин** и **пароль**.
- Примечание: файл `android/app/src/main/res/xml/network_security_config.xml` сейчас разрешает cleartext HTTP глобально (например, для локальных или HTTP-подписок), а в `AndroidManifest.xml` установлено `android:allowBackup="true"`.

---

## Устранение неполадок

| Проблема | Решение |
| :--- | :--- |
| **Приложение не установлено / ошибка обновления** | Удалите предыдущую сборку с другой подписью (например, при переходе между debug и release APK) и установите заново. |
| **Порт SOCKS занят при переподключении** | Отключитесь, подождите несколько секунд и подключитесь снова. Убедитесь, что порт `1080` (или ваш `socks_port`) не занят другим приложением. |
| **Зависает при подключении / нет трафика** | Проверьте `script_keys`, 64-символьный hex-ключ `tunnel_key` (должен совпадать с сервером), разрешение VPN и настройки Split Tunnel; изучите **Логи** (`Core` и `Android`). |
| **Низкая скорость или лимит квоты** | Попробуйте другие `google_host`, задайте `coalesce_step_ms` в диапазоне `20–40` для объединения запросов или настройте `idle_slots_per_bucket` (`1` для одного развёртывания на аккаунт). |
| **Ошибка импорта профиля / QR / ссылки** | Проверьте валидность JSON или ссылки `goose-relay://` с корректным Base64 JSON; подписки должны использовать `http://` или `https://` и не превышать 2 МБ. |
| **Ошибка порта при раздаче LAN** | Используйте порты в диапазоне `1025–65535` (Android запрещает привилегированные порты `< 1025`). Порты SOCKS5 и HTTP должны различаться, а при включённой авторизации — совпадать учётные данные. |
| **Ошибка сборки `verifyMobileAar`** | Запустите `bash ./android/build_go_mobile.sh` (Linux/macOS) или `android\build_go_mobile.bat` (Windows) для пересборки `android/app/libs/gooserelayvpn.aar`. |
| **Ошибка NDK или `gomobile`** | Убедитесь, что установлены Go `1.25.0+` и Android NDK, а также верно заданы `ANDROID_HOME` и `ANDROID_NDK_HOME`. |

---

## Участие в разработке

Мы рады любому вкладу! Пожалуйста, соблюдайте соглашения из [AGENTS.md](AGENTS.md):
- Используйте **Conventional Commits** (`feat(ui):`, `fix(android):`, `chore(mobile):`, `docs(readme):`).
- При изменениях на стороне Android не трогайте `go.mod`, `go.sum` и апстрим-ядро `internal/`.
- Перед открытием PR запустите `./gradlew :app:testDebugUnitTest :app:lintDebug` (и `go vet ./mobile/...` для изменений в Go).
- В Compose UI переиспользуйте токены `MdvTokens` и компоненты из `ui/components/mdv/`, поддерживая синхронность переводов для `en`, `fa`, `zh-CN` и `ru`.

---

## Отказ от ответственности

Этот инструмент предназначен исключительно для образовательных, исследовательских и авторизованных сетевых задач. Пользователи несут полную ответственность за соблюдение местных законов, политик администраторов сети и условий использования инфраструктуры. Разработчики не несут ответственности за неправомерное использование или ущерб.

## Лицензия

Проект распространяется под **лицензией MIT**. Полный текст см. в файле [LICENSE](LICENSE).

## Благодарности

- **Апстрим-ядро:** [GooseRelayVPN](https://github.com/kianmhz/GooseRelayVPN) от [kianmhz](https://github.com/kianmhz) и контрибьюторов
- **Android-клиент:** мейнтейнеры и тестировщики сообщества [Hidden-Node/GooseRelayVPN-AndroidClient](https://github.com/Hidden-Node/GooseRelayVPN-AndroidClient)
- **Вдохновение:** [MasterHttpRelayVPN](https://github.com/masterking32/MasterHttpRelayVPN)
- **Ключевые open-source библиотеки:** gVisor, Jetpack Compose, Material 3, Hilt, Room, DataStore, CameraX, ZXing, Gson, `go-socks5` и `gomobile`
