Wallhaven Walls — Android wallpaper downloader for Wallhaven
Unofficial Android app (Kotlin, Jetpack Compose) to search wallhaven.cc and save wallpapers to your phone gallery, cropped to your screen's aspect ratio.

Неофициальное Android-приложение для поиска обоев на Wallhaven и сохранения их в галерею телефона с подгонкой под пропорции вашего экрана.

Not affiliated with or endorsed by Wallhaven. Wallpapers belong to their authors; follow the Wallhaven terms of use and the licenses of individual images.

Features / Возможности
Search by Wallhaven tags and queries: +cat -car "exact phrase" id:37 / поиск по тегам и запросам сайта

Resolution filter: exact or "at least", presets including your screen's native resolution / фильтр по разрешению

Screen-aware: detects your phone's aspect ratio, shows tiles in that shape, filters wallpapers that fit (strict / close / any) / подгонка под пропорции экрана

Save the original or a center-cropped copy matched to your screen / сохранение оригинала или копии, обрезанной под экран

Saves to Pictures/Wallhaven through MediaStore, no storage permission needed (Android 10+) / без разрешения на хранилище

Fullscreen viewer: swipe between wallpapers, pinch-zoom, drag, double-tap zoom, "whole image" mode, tap to hide the interface / полноэкранный просмотр со свайпами, масштабом и скрытием интерфейса

Random wallpapers button with endless swiping / случайные обои

Loads 6 wallpapers at a time, "Show 6 more" button / подгрузка по 6 штук

Multi-select (long press) and batch download, "saved" badges / множественный выбор и пакетное скачивание

Category and purity filters, optional Wallhaven API key (needed for NSFW) / категории, purity, API-ключ

Light, dark and system theme with a quick toggle / светлая, тёмная и системная тема

Interface languages: Русский, English, Deutsch, Français, 中文 / язык интерфейса: русский, английский, немецкий, французский, китайский

HyperOS-like (Xiaomi) Material design / оформление в стиле HyperOS

Install / Установка
Open the Releases page and download app-debug.apk from the latest release, or open the Actions tab, choose Build APK, press Run workflow and download the WallhavenWalls-apk artifact.

Copy the APK to your phone and install it (allow installs from this source).

Requirements: Android 10 (API 29) or newer.

Build locally / Сборка
text
gradle assembleDebug
JDK 17, Android SDK 34, Gradle 8.9. The APK appears in app/build/outputs/apk/debug/.

Changelog

**2.2.1** — "Fit to screen" now saves the fragment you selected in the preview, not the center crop.

**2.2** — fixed the fullscreen preview showing only part of the image; added light/dark theme switch; added 5 interface languages.

**2.1** — 6 wallpapers per page; fullscreen viewer with swipe, zoom and hide-UI tap; random wallpapers.

**2.0** — download-only concept, screen-aware filtering, HyperOS-style design.

Tech / Технологии
Kotlin, Jetpack Compose (Material 3), Coil, Wallhaven API v1 (/search, /w/{id}), MediaStore, GitHub Actions.

License
MIT — see LICENSE.
