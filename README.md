Wallhaven Walls — Android wallpaper downloader for Wallhaven
Unofficial Android app (Kotlin, Jetpack Compose) to search wallhaven.cc and save wallpapers to your phone gallery, cropped to your screen's aspect ratio.

Неофициальное Android-приложение для поиска обоев на Wallhaven и сохранения их в галерею телефона с подгонкой под пропорции вашего экрана.

Not affiliated with or endorsed by Wallhaven. Wallpapers belong to their authors; follow the Wallhaven terms of use and the licenses of individual images.

Features / Возможности
Search by Wallhaven tags and queries: +cat -car "exact phrase" id:37 / поиск по тегам и запросам сайта

Resolution filter: exact or "at least", presets including your screen's native resolution / фильтр по разрешению: точное или «не меньше»

Screen-aware: detects your phone's aspect ratio, shows tiles in that shape, filters wallpapers that fit (exact / close / any) / подгонка под пропорции экрана

Save the original or a center-cropped copy matched to your screen / сохранение оригинала или копии, обрезанной под экран

Saves to Pictures/Wallhaven through MediaStore, no storage permission needed (Android 10+) / без разрешения на хранилище

Fullscreen viewer: swipe between wallpapers, pinch-zoom, drag, double-tap zoom, tap to hide the interface / полноэкранный просмотр со свайпами, масштабом и скрытием интерфейса

Random wallpapers button with endless swiping / случайные обои

Loads 6 wallpapers at a time, "Show 6 more" button / подгрузка по 6 штук

Multi-select (long press) and batch download, "downloaded" badges / множественный выбор и пакетное скачивание

Category and purity filters, optional Wallhaven API key (needed for NSFW) / категории, purity, API-ключ

Light and dark theme in a HyperOS-like (Xiaomi) style / светлая и тёмная тема в стиле HyperOS

Install / Установка
Open the Actions tab, choose Build APK, press Run workflow.

When the run turns green, download the WallhavenWalls-apk artifact and unzip it.

Copy app-debug.apk to your phone and install it (allow installs from this source).

Requirements: Android 10 (API 29) or newer.

Build locally / Сборка
text
gradle assembleDebug
JDK 17, Android SDK 34, Gradle 8.9. The APK appears in app/build/outputs/apk/debug/.

Tech / Технологии
Kotlin, Jetpack Compose (Material 3), Coil, Wallhaven API v1 (/search, /w/{id}), MediaStore, GitHub Actions.

License
MIT — see LICENSE.
