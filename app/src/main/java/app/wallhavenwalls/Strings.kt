package app.wallhavenwalls

import java.util.Locale

val LANGS = listOf("ru", "en", "de", "fr", "zh")

private val TABLE: Map<String, List<String>> = mapOf(
    "title" to listOf("Обои", "Wallpapers", "Hintergründe", "Fonds d'écran", "壁纸"),
    "screen_info" to listOf("Экран %s×%s · пропорции 1:%s", "Screen %s×%s · aspect 1:%s", "Bildschirm %s×%s · Seitenverhältnis 1:%s", "Écran %s×%s · proportions 1:%s", "屏幕 %s×%s · 比例 1:%s"),
    "hint_q" to listOf("Теги: +кот -машина \"фраза\" id:37", "Tags: +cat -car \"phrase\" id:37", "Tags: +Katze -Auto \"Phrase\" id:37", "Tags : +chat -voiture \"phrase\" id:37", "标签：+猫 -汽车 \"短语\" id:37"),
    "find" to listOf("Найти", "Search", "Suchen", "Rechercher", "搜索"),
    "random" to listOf("Случайные", "Random", "Zufall", "Aléatoire", "随机"),
    "filters" to listOf("Фильтры", "Filters", "Filter", "Filtres", "筛选"),
    "settings" to listOf("Настройки", "Settings", "Einstellungen", "Paramètres", "设置"),
    "g_res" to listOf("Разрешение", "Resolution", "Auflösung", "Résolution", "分辨率"),
    "atleast" to listOf("Не меньше", "At least", "Mindestens", "Au moins", "不小于"),
    "exact" to listOf("Точно", "Exactly", "Genau", "Exactement", "精确"),
    "wxh" to listOf("Ширина x высота", "Width x height", "Breite x Höhe", "Largeur x hauteur", "宽 x 高"),
    "like_screen" to listOf("Как экран %s", "Like screen %s", "Wie Bildschirm %s", "Comme l'écran %s", "同屏幕 %s"),
    "any_res" to listOf("Любое", "Any", "Beliebig", "Peu importe", "不限"),
    "g_ratio" to listOf("Пропорции", "Aspect ratio", "Seitenverhältnis", "Proportions", "比例"),
    "orient" to listOf("Ориентация на сайте", "Orientation on the site", "Ausrichtung auf der Seite", "Orientation sur le site", "网站上的方向"),
    "portrait" to listOf("Портрет", "Portrait", "Hochformat", "Portrait", "竖屏"),
    "any_f" to listOf("Любая", "Any", "Beliebig", "Toutes", "不限"),
    "landscape" to listOf("Альбом", "Landscape", "Querformat", "Paysage", "横屏"),
    "fit_label" to listOf("Подгонка под экран телефона", "Fit to phone screen", "An Handybildschirm anpassen", "Adapter à l'écran du téléphone", "适配手机屏幕"),
    "fit_exact" to listOf("Точная", "Strict", "Streng", "Stricte", "严格"),
    "fit_close" to listOf("Близкая", "Close", "Ähnlich", "Proche", "接近"),
    "g_sort" to listOf("Сортировка", "Sorting", "Sortierung", "Tri", "排序"),
    "s_toplist" to listOf("Топ", "Top", "Top", "Top", "热门"),
    "s_random" to listOf("Случайно", "Random", "Zufällig", "Aléatoire", "随机"),
    "s_new" to listOf("Новые", "Newest", "Neueste", "Récents", "最新"),
    "s_fav" to listOf("Избранное", "Favorites", "Favoriten", "Favoris", "收藏"),
    "s_views" to listOf("Просмотры", "Views", "Aufrufe", "Vues", "浏览量"),
    "s_rel" to listOf("Релевантность", "Relevance", "Relevanz", "Pertinence", "相关度"),
    "g_cat" to listOf("Категории и контент", "Categories and content", "Kategorien und Inhalt", "Catégories et contenu", "分类与内容"),
    "nsfw_key" to listOf("NSFW (нужен API-ключ)", "NSFW (API key required)", "NSFW (API-Schlüssel nötig)", "NSFW (clé API requise)", "NSFW（需要 API 密钥）"),
    "apikey" to listOf("API-ключ (необязательно)", "API key (optional)", "API-Schlüssel (optional)", "Clé API (facultatif)", "API 密钥（可选）"),
    "g_save" to listOf("Сохранение", "Saving", "Speichern", "Enregistrement", "保存"),
    "save_crop" to listOf("Под экран (обрезка)", "Fit to screen (crop)", "An Bildschirm (Zuschnitt)", "Adapté à l'écran (recadré)", "适配屏幕（裁剪）"),
    "save_orig" to listOf("Оригинал", "Original", "Original", "Original", "原图"),
    "save_hint" to listOf("Файлы попадают в галерею: Pictures/Wallhaven", "Files go to the gallery: Pictures/Wallhaven", "Dateien landen in der Galerie: Pictures/Wallhaven", "Les fichiers vont dans la galerie : Pictures/Wallhaven", "文件保存到相册：Pictures/Wallhaven"),
    "apply_hint" to listOf("Изменения фильтров применяются при следующем нажатии «Найти».", "Filter changes apply on the next search.", "Filteränderungen gelten bei der nächsten Suche.", "Les filtres s'appliquent à la prochaine recherche.", "筛选更改将在下次搜索时生效。"),
    "g_lang" to listOf("Язык", "Language", "Sprache", "Langue", "语言"),
    "g_theme" to listOf("Тема оформления", "Theme", "Design", "Thème", "主题"),
    "th_sys" to listOf("Системная", "System", "System", "Système", "跟随系统"),
    "th_light" to listOf("Дневная", "Light", "Hell", "Clair", "日间"),
    "th_dark" to listOf("Ночная", "Dark", "Dunkel", "Sombre", "夜间"),
    "more" to listOf("Показать ещё %s", "Show %s more", "%s weitere anzeigen", "Afficher %s de plus", "再显示 %s 张"),
    "cancel" to listOf("Отмена", "Cancel", "Abbrechen", "Annuler", "取消"),
    "all" to listOf("Все", "All", "Alle", "Tout", "全选"),
    "download_n" to listOf("Скачать (%s)", "Download (%s)", "Herunterladen (%s)", "Télécharger (%s)", "下载 (%s)"),
    "download" to listOf("Скачать", "Download", "Herunterladen", "Télécharger", "下载"),
    "done_badge" to listOf("✓ Скачано", "✓ Saved", "✓ Gespeichert", "✓ Enregistré", "✓ 已保存"),
    "already" to listOf(" · уже скачано", " · already saved", " · bereits gespeichert", " · déjà enregistré", " · 已保存"),
    "close" to listOf("✕ Закрыть", "✕ Close", "✕ Schließen", "✕ Fermer", "✕ 关闭"),
    "as_screen" to listOf("Как на экране", "Fill screen", "Bildschirmfüllend", "Plein écran", "填满屏幕"),
    "whole" to listOf("Целиком", "Whole image", "Ganzes Bild", "Image entière", "完整显示"),
    "gesture_hint" to listOf("Тап — скрыть/показать интерфейс · щипок и двойной тап — масштаб · свайп — следующие обои", "Tap: hide/show UI · pinch and double-tap: zoom · swipe: next wallpaper", "Tippen: Oberfläche aus/ein · Pinch und Doppeltippen: Zoom · Wischen: nächstes Bild", "Toucher : masquer/afficher l'interface · pincer et double-toucher : zoom · glisser : fond suivant", "轻点：隐藏/显示界面 · 双指缩放与双击：缩放 · 滑动：下一张"),
    "searching" to listOf("Поиск…", "Searching…", "Suche…", "Recherche…", "搜索中…"),
    "nothing" to listOf("Ничего не найдено. Попробуйте подгонку «Близкая» или «Любая»", "Nothing found. Try fit \"Close\" or \"Any\"", "Nichts gefunden. Versuchen Sie die Anpassung „Ähnlich“ oder „Beliebig“", "Aucun résultat. Essayez l'adaptation « Proche » ou « Toutes »", "未找到结果。请尝试适配“接近”或“不限”"),
    "found" to listOf("Найдено на сайте: %s. Показано: %s", "Found on the site: %s. Shown: %s", "Auf der Seite gefunden: %s. Angezeigt: %s", "Trouvés sur le site : %s. Affichés : %s", "网站上共找到 %s 张，已显示 %s 张"),
    "shown_n" to listOf("Показано: %s", "Shown: %s", "Angezeigt: %s", "Affichés : %s", "已显示 %s 张"),
    "error" to listOf("Ошибка: %s", "Error: %s", "Fehler: %s", "Erreur : %s", "错误：%s"),
    "picking" to listOf("Подбор случайных обоев…", "Picking random wallpapers…", "Zufällige Hintergründe werden gesucht…", "Recherche de fonds aléatoires…", "正在挑选随机壁纸…"),
    "no_random" to listOf("Случайных обоев по этим фильтрам не нашлось", "No random wallpapers match these filters", "Keine zufälligen Hintergründe für diese Filter", "Aucun fond aléatoire pour ces filtres", "没有符合这些筛选条件的随机壁纸"),
    "downloading" to listOf("Скачивание %s из %s…", "Downloading %s of %s…", "Herunterladen %s von %s…", "Téléchargement %s sur %s…", "正在下载 %s/%s…"),
    "saved_n" to listOf("Сохранено: %s из %s в Pictures/Wallhaven", "Saved: %s of %s to Pictures/Wallhaven", "Gespeichert: %s von %s in Pictures/Wallhaven", "Enregistrés : %s sur %s dans Pictures/Wallhaven", "已保存 %s/%s 张到 Pictures/Wallhaven"),
    "err_rate" to listOf("Превышен лимит запросов (45/мин)", "Rate limit exceeded (45/min)", "Anfragelimit überschritten (45/Min.)", "Limite de requêtes dépassée (45/min)", "请求超出限制（45次/分钟）"),
    "err_decode" to listOf("Не удалось декодировать изображение", "Could not decode the image", "Bild konnte nicht dekodiert werden", "Impossible de décoder l'image", "无法解码图片"),
    "err_file" to listOf("Не удалось создать файл", "Could not create the file", "Datei konnte nicht erstellt werden", "Impossible de créer le fichier", "无法创建文件")
)

fun tx(lang: String, key: String, vararg a: Any): String {
    val i = LANGS.indexOf(lang).let { if (it < 0) 1 else it }
    val s = TABLE[key]?.getOrNull(i) ?: return key
    return if (a.isEmpty()) s else String.format(Locale.ROOT, s, *a)
}
