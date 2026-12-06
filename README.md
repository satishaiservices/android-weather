# Vātāvaraṇam

A 100% standalone, serverless native Android weather application built with Kotlin, Jetpack Compose (Material 3), and MVVM + Clean Architecture.

## Highlights

- **Serverless Open-Meteo Architecture**: Direct device-to-Open-Meteo HTTPS REST calls (`api.open-meteo.com` & `geocoding-api.open-meteo.com`) via Retrofit 2.11 + OkHttp + Kotlinx Serialization, backed by Room 2.7.1 caching, Jetpack DataStore Preferences, and WorkManager background sync.
- **5-Family Paired Day/Night Theme Engine**:
  - **Coffee** *(Default)*: Latte / Espresso
  - **Aquatic Blue**: Mist / Abyss
  - **Lavender**: Lilac / Velvet
  - **Emerald Sage**: Mint / Forest
  - **Crimson Slate**: Alabaster / Obsidian
  - Automatic 06:00 AM / 06:00 PM clock-boundary switching via `DayNightScheduler` + `BroadcastReceiver` (`ACTION_TIME_CHANGED`, `ACTION_TIMEZONE_CHANGED`, `ACTION_DATE_CHANGED`), or manual `Daylight` / `Night` overrides.
- **Home Screen Widget**: Jetpack Glance 1.2.0 responsive widget (`VatavaranamGlanceWidget`).
- **Zero Local SDK Cloud Build Ready**: Configured for Gradle 9.3.1, AGP 9.1.0 (built-in Kotlin), Kotlin 2.4.20, KSP 2.3.14, JVM Target 21, `minSdk = 29`, `targetSdk = 36`, `compileSdk = 37`, plus GitHub Actions QA & APK pipeline ([build-apk.yml](.github/workflows/build-apk.yml)).

## Repository

- Package ID: `in.satishyadav.vatavaranam`
- Version: `1.0.0` (`versionCode = 1`)
- Remote: `https://github.com/satishaiservices/android-weather.git`
