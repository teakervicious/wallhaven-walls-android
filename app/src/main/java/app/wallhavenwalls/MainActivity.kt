package app.wallhavenwalls

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val HyperBlue = Color(0xFF0D84FF)

private val LightScheme = lightColorScheme(
    primary = HyperBlue, onPrimary = Color.White,
    background = Color(0xFFF5F6F8), onBackground = Color(0xFF1A1A1A),
    surface = Color.White, onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFEBEDF1), onSurfaceVariant = Color(0xFF8A8D94),
)
private val DarkScheme = darkColorScheme(
    primary = HyperBlue, onPrimary = Color.White,
    background = Color.Black, onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF1C1C1E), onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF2C2C2E), onSurfaceVariant = Color(0xFF9A9CA3),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = if (androidx.compose.foundation.isSystemInDarkTheme()) DarkScheme else LightScheme) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { Main() }
            }
        }
    }
}

@Composable
fun Pill(text: String, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick, shape = CircleShape,
        color = if (selected) cs.primary else cs.surfaceVariant,
        contentColor = if (selected) cs.onPrimary else cs.onSurface,
    ) { Text(text, Modifier.padding(horizontal = 14.dp, vertical = 8.dp), fontSize = 14.sp) }
}

@Composable
fun <T> PillRow(opts: List<Pair<String, T>>, cur: T, on: (T) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        opts.forEach { (l, v) -> Pill(l, cur == v) { on(v) } }
    }
}

@Composable
fun Group(title: String, content: @Composable ColumnScope.() -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.padding(top = 14.dp)) {
        Text(title, Modifier.padding(start = 12.dp, bottom = 6.dp), color = cs.onSurfaceVariant, fontSize = 13.sp)
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = cs.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
        }
    }
}

@Composable
fun SwitchRow(label: String, v: Boolean, on: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 16.sp)
        Switch(v, on)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Tile(w: Wall, aspect: Float, selected: Boolean, done: Boolean, selMode: Boolean, onClick: () -> Unit, onLong: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        Modifier.fillMaxWidth().aspectRatio(aspect).clip(RoundedCornerShape(22.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLong)
    ) {
        AsyncImage(w.thumb, w.id, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        if (selected) Box(Modifier.fillMaxSize().background(primary.copy(alpha = 0.25f)))
        Text(
            w.resolution, Modifier.align(Alignment.BottomStart).padding(8.dp)
                .background(Color(0x99000000), CircleShape).padding(horizontal = 8.dp, vertical = 3.dp),
            color = Color.White, fontSize = 11.sp,
        )
        if (done) Text(
            "\u2713 \u0421\u043a\u0430\u0447\u0430\u043d\u043e", Modifier.align(Alignment.TopStart).padding(8.dp)
                .background(Color(0xCC1FAA59), CircleShape).padding(horizontal = 8.dp, vertical = 3.dp),
            color = Color.White, fontSize = 11.sp,
        )
        if (selMode) Box(
            Modifier.align(Alignment.TopEnd).padding(8.dp).size(24.dp)
                .background(if (selected) primary else Color(0x66000000), CircleShape)
                .border(1.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) { if (selected) Text("\u2713", color = Color.White, fontSize = 14.sp) }
    }
}

@Composable
fun Main() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val (sw, sh) = remember { Screen.px(ctx) }
    val aspect = sw.toFloat() / sh

    var cfg by remember { mutableStateOf(Cfg.load(ctx)) }
    var walls by remember { mutableStateOf(listOf<Wall>()) }
    var page by remember { mutableIntStateOf(1) }
    var last by remember { mutableIntStateOf(1) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var done by remember { mutableStateOf(Saver.downloaded(ctx)) }
    var preview by remember { mutableStateOf<Wall?>(null) }
    var showFilters by remember { mutableStateOf(false) }

    fun upd(n: Cfg) { cfg = n; n.save(ctx) }
    val visible = remember(walls, cfg.fit) { walls.filter { Screen.fits(it, aspect, cfg.fit) } }

    fun load(reset: Boolean) {
        if (busy) return
        scope.launch {
            busy = true; status = "Поиск…"
            try {
                val p = if (reset) 1 else page + 1
                val r = withContext(Dispatchers.IO) { Api.search(cfg, p) }
                walls = if (reset) r.items else (walls + r.items).distinctBy { it.id }
                page = r.page; last = r.last
                if (reset) selected = emptySet()
                val shown = walls.count { Screen.fits(it, aspect, cfg.fit) }
                status = if (r.total == 0) "Ничего не найдено"
                else "Найдено: ${r.total}. Подходит по пропорциям экрана: $shown из ${walls.size}"
            } catch (e: Exception) { status = "Ошибка: ${e.message}" }
            busy = false
        }
    }

    fun download(list: List<Wall>) {
        if (busy || list.isEmpty()) return
        scope.launch {
            busy = true
            var ok = 0
            var err: String? = null
            list.forEachIndexed { i, w ->
                status = "Скачивание ${i + 1} из ${list.size}…"
                try {
                    withContext(Dispatchers.IO) { Saver.save(ctx, w, cfg.crop, aspect) }
                    ok++
                    Saver.mark(ctx, listOf(w.id)); done = done + w.id
                } catch (e: Exception) { err = e.message }
            }
            status = "Сохранено: $ok из ${list.size} в Pictures/Wallhaven" + (err?.let { ". Ошибка: $it" } ?: "")
            selected = emptySet(); busy = false
        }
    }

    BackHandler(enabled = selected.isNotEmpty()) { selected = emptySet() }

    Box(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Spacer(Modifier.height(24.dp))
                    Text("Обои", fontSize = 36.sp, fontWeight = FontWeight.SemiBold)
                    Text("Экран ${sw}\u00d7${sh} · пропорции 1:${"%.2f".format(sh.toFloat() / sw)}",
                        color = cs.onSurfaceVariant, fontSize = 14.sp)
                    Spacer(Modifier.height(16.dp))
                    TextField(
                        cfg.q, { upd(cfg.copy(q = it)) }, Modifier.fillMaxWidth(), singleLine = true,
                        placeholder = { Text("Теги: +кот -машина \"фраза\" id:37") },
                        shape = CircleShape,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = cs.surface, unfocusedContainerColor = cs.surface,
                            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { load(true) }),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button({ load(true) }, shape = CircleShape, enabled = !busy) { Text("Найти") }
                        Pill(if (showFilters) "Фильтры \u25b4" else "Фильтры \u25be", showFilters) { showFilters = !showFilters }
                    }
                    if (showFilters) {
                        Group("Разрешение") {
                            PillRow(listOf("Не меньше" to "atleast", "Точно" to "exact"), cfg.mode) { upd(cfg.copy(mode = it)) }
                            OutlinedTextField(cfg.res, { upd(cfg.copy(res = it)) }, Modifier.fillMaxWidth(), singleLine = true,
                                label = { Text("Ширина x высота") }, shape = RoundedCornerShape(16.dp))
                            PillRow(
                                listOf("Как экран ${sw}x${sh}" to "${sw}x${sh}", "1080x1920" to "1080x1920",
                                    "1440x2560" to "1440x2560", "Любое" to ""),
                                cfg.res,
                            ) { upd(cfg.copy(res = it)) }
                        }
                        Group("Пропорции") {
                            Text("Ориентация на сайте", color = cs.onSurfaceVariant, fontSize = 13.sp)
                            PillRow(listOf("Портрет" to "portrait", "Любая" to "", "Альбом" to "landscape"), cfg.ratios) { upd(cfg.copy(ratios = it)) }
                            Text("Подгонка под экран телефона", color = cs.onSurfaceVariant, fontSize = 13.sp)
                            PillRow(listOf("Точная" to "exact", "Близкая" to "close", "Любая" to "any"), cfg.fit) { upd(cfg.copy(fit = it)) }
                        }
                        Group("Сортировка") {
                            PillRow(
                                listOf("Топ" to "toplist", "Случайно" to "random", "Новые" to "date_added",
                                    "Избранное" to "favorites", "Просмотры" to "views", "Релевантность" to "relevance"),
                                cfg.sorting,
                            ) { upd(cfg.copy(sorting = it)) }
                        }
                        Group("Категории и контент") {
                            SwitchRow("General", cfg.general) { upd(cfg.copy(general = it)) }
                            SwitchRow("Anime", cfg.anime) { upd(cfg.copy(anime = it)) }
                            SwitchRow("People", cfg.people) { upd(cfg.copy(people = it)) }
                            SwitchRow("SFW", cfg.sfw) { upd(cfg.copy(sfw = it)) }
                            SwitchRow("Sketchy", cfg.sketchy) { upd(cfg.copy(sketchy = it)) }
                            SwitchRow("NSFW (нужен API-ключ)", cfg.nsfw) { upd(cfg.copy(nsfw = it)) }
                            OutlinedTextField(cfg.apikey, { upd(cfg.copy(apikey = it)) }, Modifier.fillMaxWidth(), singleLine = true,
                                label = { Text("API-ключ (необязательно)") }, shape = RoundedCornerShape(16.dp))
                        }
                        Group("Сохранение") {
                            PillRow(listOf("Под экран (обрезка)" to true, "Оригинал" to false), cfg.crop) { upd(cfg.copy(crop = it)) }
                            Text("Файлы попадают в галерею: Pictures/Wallhaven", color = cs.onSurfaceVariant, fontSize = 13.sp)
                        }
                    }
                    if (status.isNotEmpty()) Text(status, Modifier.padding(top = 12.dp), color = cs.onSurfaceVariant, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                }
            }
            items(visible, key = { it.id }) { w ->
                Tile(
                    w, aspect, w.id in selected, w.id in done, selected.isNotEmpty(),
                    onClick = {
                        if (selected.isNotEmpty()) selected = if (w.id in selected) selected - w.id else selected + w.id
                        else preview = w
                    },
                    onLong = { selected = selected + w.id },
                )
            }
            if (walls.isNotEmpty() && page < last) item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                    OutlinedButton({ load(false) }, shape = CircleShape, enabled = !busy) { Text("Показать ещё") }
                }
            }
        }

        if (selected.isNotEmpty()) Surface(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
            shape = CircleShape, color = cs.surface, shadowElevation = 10.dp,
        ) {
            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton({ selected = emptySet() }) { Text("Отмена") }
                TextButton({ selected = visible.map { it.id }.toSet() }) { Text("Все") }
                Button({ download(walls.filter { it.id in selected }) }, shape = CircleShape, enabled = !busy) {
                    Text("Скачать (${selected.size})")
                }
            }
        }
    }

    preview?.let { w ->
        var whole by remember(w.id) { mutableStateOf(false) }
        var tags by remember(w.id) { mutableStateOf(listOf<String>()) }
        LaunchedEffect(w.id) {
            tags = try { withContext(Dispatchers.IO) { Api.tags(w.id, cfg.apikey) } } catch (e: Exception) { emptyList() }
        }
        Dialog({ preview = null }, DialogProperties(usePlatformDefaultWidth = false)) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                AsyncImage(w.path, w.id, Modifier.fillMaxSize(),
                    contentScale = if (whole) ContentScale.Fit else ContentScale.Crop)
                Box(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp)) {
                    Pill(if (whole) "Как на экране" else "Показать целиком", false) { whole = !whole }
                }
                Column(
                    Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp)
                        .background(Color(0xB3000000), RoundedCornerShape(28.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(w.resolution + if (w.id in done) " · уже скачано" else "", color = Color.White)
                    if (tags.isNotEmpty()) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tags.forEach { t -> Pill(t, false) { upd(cfg.copy(q = (cfg.q + " \"" + t + "\"").trim())); preview = null } }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton({ preview = null }, shape = CircleShape) { Text("Закрыть", color = Color.White) }
                        Button({ download(listOf(w)); preview = null }, shape = CircleShape, enabled = !busy) { Text("Скачать") }
                    }
                }
            }
        }
    }
}
