package app.wallhavenwalls

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
import coil.size.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

private val HyperBlue = Color(0xFF0D84FF)
private const val PAGE_SIZE = 6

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
            var cfg by remember { mutableStateOf(Cfg.load(this@MainActivity)) }
            val sysDark = isSystemInDarkTheme()
            val dark = when (cfg.theme) { "light" -> false; "dark" -> true; else -> sysDark }
            val view = LocalView.current
            SideEffect {
                val c = WindowCompat.getInsetsController(window, view)
                c.isAppearanceLightStatusBars = !dark
                c.isAppearanceLightNavigationBars = !dark
            }
            MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Main(cfg, dark) { n -> cfg = n; n.save(this@MainActivity) }
                }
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
fun Tile(w: Wall, aspect: Float, lang: String, selected: Boolean, done: Boolean, selMode: Boolean, onClick: () -> Unit, onLong: () -> Unit) {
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
            tx(lang, "done_badge"), Modifier.align(Alignment.TopStart).padding(8.dp)
                .background(Color(0xCC1FAA59), CircleShape).padding(horizontal = 8.dp, vertical = 3.dp),
            color = Color.White, fontSize = 11.sp,
        )
        if (selMode) Box(
            Modifier.align(Alignment.TopEnd).padding(8.dp).size(24.dp)
                .background(if (selected) primary else Color(0x66000000), CircleShape)
                .border(1.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) { if (selected) Text("✓", color = Color.White, fontSize = 14.sp) }
    }
}

/**
 * Одна страница просмотра. Картинка рисуется в полном размере "cover" (без обрезки по размеру контейнера),
 * поэтому её можно двигать и масштабировать; контейнер лишь обрезает лишнее по краям экрана.
 */
@Composable
fun ZoomPage(w: Wall, whole: Boolean, onRegion: (FloatArray?) -> Unit, onTap: () -> Unit) {
    val ctx = LocalContext.current
    val density = LocalDensity.current
    val tap by rememberUpdatedState(onTap)
    val dims = remember(w.id) { w.resolution.split("x").map { it.toFloat() } }
    val iw = dims[0]
    val ih = dims[1]
    var cw by remember { mutableFloatStateOf(1f) }
    var ch by remember { mutableFloatStateOf(1f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var ox by remember { mutableFloatStateOf(0f) }
    var oy by remember { mutableFloatStateOf(0f) }

    fun cover() = max(cw / iw, ch / ih)
    fun fitFactor() = min(cw / iw, ch / ih) / cover()
    fun maxX(z: Float) = max(0f, (iw * cover() * z - cw) / 2f)
    fun maxY(z: Float) = max(0f, (ih * cover() * z - ch) / 2f)

    LaunchedEffect(whole, cw, ch) {
        zoom = if (whole) fitFactor() else 1f
        ox = 0f; oy = 0f
    }

    // Видимый фрагмент оригинала в долях (left, top, right, bottom) — именно он сохраняется при «Под экран»
    LaunchedEffect(zoom, ox, oy, cw, ch) {
        if (zoom < 0.999f || cw <= 1f) {
            onRegion(null)
        } else {
            val k = cover() * zoom
            val wn = min(1f, cw / k / iw)
            val hn = min(1f, ch / k / ih)
            val l = (0.5f - wn / 2f - ox / k / iw).coerceIn(0f, max(0f, 1f - wn))
            val t = (0.5f - hn / 2f - oy / k / ih).coerceIn(0f, max(0f, 1f - hn))
            onRegion(floatArrayOf(l, t, min(1f, l + wn), min(1f, t + hn)))
        }
    }

    Box(
        Modifier.fillMaxSize().clipToBounds()
            .onSizeChanged { cw = it.width.toFloat(); ch = it.height.toFloat() }
            .pointerInput(w.id) {
                detectTapGestures(
                    onTap = { tap() },
                    onDoubleTap = {
                        if (zoom > 1.01f) { zoom = 1f; ox = 0f; oy = 0f } else zoom = 2.5f
                    },
                )
            }
            .pointerInput(w.id) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val ev = awaitPointerEvent()
                        val pan = ev.calculatePan()
                        if (ev.changes.size > 1) {
                            val nz = (zoom * ev.calculateZoom()).coerceIn(min(1f, fitFactor()), 6f)
                            zoom = nz
                            ox = (ox + pan.x).coerceIn(-maxX(nz), maxX(nz))
                            oy = (oy + pan.y).coerceIn(-maxY(nz), maxY(nz))
                            ev.changes.forEach { if (it.positionChanged()) it.consume() }
                        } else {
                            val nx = (ox + pan.x).coerceIn(-maxX(zoom), maxX(zoom))
                            val ny = (oy + pan.y).coerceIn(-maxY(zoom), maxY(zoom))
                            if (nx != ox || ny != oy) {
                                ox = nx; oy = ny
                                ev.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        }
                    } while (ev.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val dwDp = with(density) { (iw * cover()).toDp() }
        val dhDp = with(density) { (ih * cover()).toDp() }
        AsyncImage(
            model = ImageRequest.Builder(ctx).data(w.path).size(Size(4096, 4096)).scale(Scale.FIT).crossfade(true).build(),
            contentDescription = w.id,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.requiredSize(dwDp, dhDp).graphicsLayer {
                scaleX = zoom; scaleY = zoom; translationX = ox; translationY = oy
            },
        )
    }
}

@Composable
fun Viewer(
    list: List<Wall>, start: Int, lang: String, dark: Boolean, done: Set<String>, hasMore: Boolean, busy: Boolean, apikey: String,
    onNeedMore: () -> Unit, onDownload: (Wall, FloatArray?) -> Unit, onTag: (String) -> Unit, onClose: () -> Unit,
) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val pager = rememberPagerState(initialPage = start.coerceIn(0, list.size - 1)) { list.size }
    var ui by remember { mutableStateOf(true) }
    var whole by remember { mutableStateOf(false) }
    var tags by remember { mutableStateOf(listOf<String>()) }
    val regions = remember { mutableMapOf<String, FloatArray?>() }
    val cur = list.getOrNull(pager.currentPage)

    DisposableEffect(ui) {
        val c = WindowCompat.getInsetsController((ctx as Activity).window, view)
        c.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        c.isAppearanceLightStatusBars = false
        c.isAppearanceLightNavigationBars = false
        if (ui) c.show(WindowInsetsCompat.Type.systemBars()) else c.hide(WindowInsetsCompat.Type.systemBars())
        onDispose { }
    }
    DisposableEffect(Unit) {
        onDispose {
            val c = WindowCompat.getInsetsController((ctx as Activity).window, view)
            c.show(WindowInsetsCompat.Type.systemBars())
            c.isAppearanceLightStatusBars = !dark
            c.isAppearanceLightNavigationBars = !dark
        }
    }
    LaunchedEffect(pager.currentPage, list.size, hasMore, busy) {
        if (hasMore && !busy && pager.currentPage >= list.size - 2) onNeedMore()
    }
    LaunchedEffect(cur?.id) {
        tags = emptyList()
        val id = cur?.id ?: return@LaunchedEffect
        tags = try { withContext(Dispatchers.IO) { Api.tags(id, apikey) } } catch (e: Exception) { emptyList() }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(pager, Modifier.fillMaxSize(), beyondViewportPageCount = 1, key = { list[it].id }) { i ->
            ZoomPage(list[i], whole, { r -> regions[list[i].id] = r }) { ui = !ui }
        }
        AnimatedVisibility(ui, Modifier.align(Alignment.TopCenter), enter = fadeIn(), exit = fadeOut()) {
            Row(
                Modifier.fillMaxWidth().background(Color(0x66000000)).statusBarsPadding().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically,
            ) {
                Pill(tx(lang, "close"), false, onClose)
                Text("${pager.currentPage + 1} / ${list.size}", color = Color.White)
                Pill(if (whole) tx(lang, "as_screen") else tx(lang, "whole"), false) { whole = !whole }
            }
        }
        AnimatedVisibility(ui, Modifier.align(Alignment.BottomCenter), enter = fadeIn(), exit = fadeOut()) {
            Column(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)
                    .background(Color(0xB3000000), RoundedCornerShape(28.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text((cur?.resolution ?: "") + if (cur != null && cur.id in done) tx(lang, "already") else "", color = Color.White)
                if (tags.isNotEmpty()) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tags.forEach { t -> Pill(t, false) { onTag(t) } }
                }
                Text(tx(lang, "gesture_hint"), color = Color(0xFFB0B0B0), fontSize = 11.sp)
                Button({ cur?.let { onDownload(it, regions[it.id]) } }, shape = CircleShape, enabled = !busy && cur != null) { Text(tx(lang, "download")) }
            }
        }
    }
}

@Composable
fun Main(cfg: Cfg, dark: Boolean, onCfg: (Cfg) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val (sw, sh) = remember { Screen.px(ctx) }
    val aspect = sw.toFloat() / sh
    val lang = cfg.lang
    fun s(key: String, vararg a: Any) = tx(lang, key, *a)

    var shown by remember { mutableStateOf(listOf<Wall>()) }
    var pool by remember { mutableStateOf(listOf<Wall>()) }
    var nextPage by remember { mutableIntStateOf(1) }
    var lastPage by remember { mutableIntStateOf(Int.MAX_VALUE) }
    var seen by remember { mutableStateOf(setOf<String>()) }
    var total by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var done by remember { mutableStateOf(Saver.downloaded(ctx)) }
    var showFilters by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var viewIndex by remember { mutableStateOf<Int?>(null) }
    var viewerRandom by remember { mutableStateOf(false) }
    var randomList by remember { mutableStateOf(listOf<Wall>()) }

    fun upd(n: Cfg) = onCfg(n)
    fun errText(e: Exception) = s("error", tx(lang, e.message ?: "?"))
    val hasMore = pool.isNotEmpty() || nextPage <= lastPage

    suspend fun takeMore(n: Int) {
        var p = pool
        var np = nextPage
        var lp = lastPage
        var sn = seen
        var tries = 0
        while (p.size < n && np <= lp && tries < 6) {
            val r = withContext(Dispatchers.IO) { Api.search(cfg, np) }
            lp = r.last; total = r.total
            val fresh = r.items.filter { it.id !in sn && Screen.fits(it, aspect, cfg.fit) }
            sn = sn + r.items.map { it.id }
            p = p + fresh
            np++; tries++
        }
        shown = shown + p.take(n)
        pool = p.drop(n)
        nextPage = np; lastPage = lp; seen = sn
    }

    fun search() {
        if (busy) return
        scope.launch {
            busy = true; status = s("searching")
            try {
                shown = emptyList(); pool = emptyList(); nextPage = 1; lastPage = Int.MAX_VALUE
                seen = emptySet(); selected = emptySet()
                takeMore(PAGE_SIZE)
                status = if (shown.isEmpty()) s("nothing") else s("found", total, shown.size)
            } catch (e: Exception) { status = errText(e) }
            busy = false
        }
    }

    fun more() {
        if (busy) return
        scope.launch {
            busy = true
            try {
                takeMore(PAGE_SIZE)
                status = s("shown_n", shown.size)
            } catch (e: Exception) { status = errText(e) }
            busy = false
        }
    }

    suspend fun fetchRandom(): List<Wall> {
        var out = listOf<Wall>()
        var tries = 0
        while (out.size < 12 && tries < 3) {
            val r = withContext(Dispatchers.IO) { Api.search(cfg.copy(sorting = "random"), 1) }
            out = (out + r.items.filter { Screen.fits(it, aspect, cfg.fit) }).distinctBy { it.id }
            tries++
        }
        return out
    }

    fun openRandom() {
        if (busy) return
        scope.launch {
            busy = true; status = s("picking")
            try {
                val l = fetchRandom()
                if (l.isEmpty()) status = s("no_random")
                else { randomList = l; viewerRandom = true; viewIndex = 0; status = "" }
            } catch (e: Exception) { status = errText(e) }
            busy = false
        }
    }

    fun moreRandom() {
        if (busy) return
        scope.launch {
            busy = true
            try { randomList = (randomList + fetchRandom()).distinctBy { it.id } } catch (e: Exception) { }
            busy = false
        }
    }

    fun download(list: List<Wall>, regions: Map<String, FloatArray?> = emptyMap()) {
        if (busy || list.isEmpty()) return
        scope.launch {
            busy = true
            var ok = 0
            var err: String? = null
            list.forEachIndexed { i, w ->
                status = s("downloading", i + 1, list.size)
                try {
                    withContext(Dispatchers.IO) { Saver.save(ctx, w, cfg.crop, aspect, regions[w.id]) }
                    ok++
                    Saver.mark(ctx, listOf(w.id)); done = done + w.id
                } catch (e: Exception) { err = errText(e) }
            }
            status = s("saved_n", ok, list.size) + (err?.let { ". $it" } ?: "")
            Toast.makeText(ctx, status, Toast.LENGTH_SHORT).show()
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
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(s("title"), fontSize = 36.sp, fontWeight = FontWeight.SemiBold)
                        Pill(if (dark) "☀" else "☾", false) { upd(cfg.copy(theme = if (dark) "light" else "dark")) }
                    }
                    Text(s("screen_info", sw, sh, "%.2f".format(java.util.Locale.ROOT, sh.toFloat() / sw)),
                        color = cs.onSurfaceVariant, fontSize = 14.sp)
                    Spacer(Modifier.height(16.dp))
                    TextField(
                        cfg.q, { upd(cfg.copy(q = it)) }, Modifier.fillMaxWidth(), singleLine = true,
                        placeholder = { Text(s("hint_q")) },
                        shape = CircleShape,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = cs.surface, unfocusedContainerColor = cs.surface,
                            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { search() }),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button({ search() }, shape = CircleShape, enabled = !busy) { Text(s("find")) }
                        OutlinedButton({ openRandom() }, shape = CircleShape, enabled = !busy) { Text(s("random")) }
                        Pill(s("filters") + if (showFilters) " ▴" else " ▾", showFilters) { showFilters = !showFilters }
                        Pill(s("settings") + if (showSettings) " ▴" else " ▾", showSettings) { showSettings = !showSettings }
                    }
                    if (showFilters) {
                        Group(s("g_res")) {
                            PillRow(listOf(s("atleast") to "atleast", s("exact") to "exact"), cfg.mode) { upd(cfg.copy(mode = it)) }
                            OutlinedTextField(cfg.res, { upd(cfg.copy(res = it)) }, Modifier.fillMaxWidth(), singleLine = true,
                                label = { Text(s("wxh")) }, shape = RoundedCornerShape(16.dp))
                            PillRow(
                                listOf(s("like_screen", "${sw}x${sh}") to "${sw}x${sh}", "1080x1920" to "1080x1920",
                                    "1440x2560" to "1440x2560", s("any_res") to ""),
                                cfg.res,
                            ) { upd(cfg.copy(res = it)) }
                        }
                        Group(s("g_ratio")) {
                            Text(s("orient"), color = cs.onSurfaceVariant, fontSize = 13.sp)
                            PillRow(listOf(s("portrait") to "portrait", s("any_f") to "", s("landscape") to "landscape"), cfg.ratios) { upd(cfg.copy(ratios = it)) }
                            Text(s("fit_label"), color = cs.onSurfaceVariant, fontSize = 13.sp)
                            PillRow(listOf(s("fit_exact") to "exact", s("fit_close") to "close", s("any_f") to "any"), cfg.fit) { upd(cfg.copy(fit = it)) }
                        }
                        Group(s("g_sort")) {
                            PillRow(
                                listOf(s("s_toplist") to "toplist", s("s_random") to "random", s("s_new") to "date_added",
                                    s("s_fav") to "favorites", s("s_views") to "views", s("s_rel") to "relevance"),
                                cfg.sorting,
                            ) { upd(cfg.copy(sorting = it)) }
                        }
                        Group(s("g_cat")) {
                            SwitchRow("General", cfg.general) { upd(cfg.copy(general = it)) }
                            SwitchRow("Anime", cfg.anime) { upd(cfg.copy(anime = it)) }
                            SwitchRow("People", cfg.people) { upd(cfg.copy(people = it)) }
                            SwitchRow("SFW", cfg.sfw) { upd(cfg.copy(sfw = it)) }
                            SwitchRow("Sketchy", cfg.sketchy) { upd(cfg.copy(sketchy = it)) }
                            SwitchRow(s("nsfw_key"), cfg.nsfw) { upd(cfg.copy(nsfw = it)) }
                            OutlinedTextField(cfg.apikey, { upd(cfg.copy(apikey = it)) }, Modifier.fillMaxWidth(), singleLine = true,
                                label = { Text(s("apikey")) }, shape = RoundedCornerShape(16.dp))
                        }
                        Text(s("apply_hint"), Modifier.padding(top = 8.dp), color = cs.onSurfaceVariant, fontSize = 12.sp)
                    }
                    if (showSettings) {
                        Group(s("g_theme")) {
                            PillRow(listOf(s("th_sys") to "system", s("th_light") to "light", s("th_dark") to "dark"), cfg.theme) { upd(cfg.copy(theme = it)) }
                        }
                        Group(s("g_lang")) {
                            PillRow(
                                listOf("Русский" to "ru", "English" to "en", "Deutsch" to "de", "Français" to "fr", "中文" to "zh"),
                                cfg.lang,
                            ) { status = ""; upd(cfg.copy(lang = it)) }
                        }
                        Group(s("g_save")) {
                            PillRow(listOf(s("save_crop") to true, s("save_orig") to false), cfg.crop) { upd(cfg.copy(crop = it)) }
                            Text(s("save_hint"), color = cs.onSurfaceVariant, fontSize = 13.sp)
                        }
                    }
                    if (status.isNotEmpty()) Text(status, Modifier.padding(top = 12.dp), color = cs.onSurfaceVariant, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                }
            }
            items(shown, key = { it.id }) { w ->
                Tile(
                    w, aspect, lang, w.id in selected, w.id in done, selected.isNotEmpty(),
                    onClick = {
                        if (selected.isNotEmpty()) selected = if (w.id in selected) selected - w.id else selected + w.id
                        else { viewerRandom = false; viewIndex = shown.indexOfFirst { it.id == w.id } }
                    },
                    onLong = { selected = selected + w.id },
                )
            }
            if (shown.isNotEmpty() && hasMore) item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                    OutlinedButton({ more() }, shape = CircleShape, enabled = !busy) { Text(s("more", PAGE_SIZE)) }
                }
            }
        }

        if (selected.isNotEmpty()) Surface(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
            shape = CircleShape, color = cs.surface, shadowElevation = 10.dp,
        ) {
            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton({ selected = emptySet() }) { Text(s("cancel")) }
                TextButton({ selected = shown.map { it.id }.toSet() }) { Text(s("all")) }
                Button({ download(shown.filter { it.id in selected }) }, shape = CircleShape, enabled = !busy) {
                    Text(s("download_n", selected.size))
                }
            }
        }
    }

    val vList = if (viewerRandom) randomList else shown
    val vi = viewIndex
    if (vi != null && vList.isNotEmpty()) {
        Viewer(
            list = vList, start = vi, lang = lang, dark = dark, done = done,
            hasMore = viewerRandom || hasMore, busy = busy, apikey = cfg.apikey,
            onNeedMore = { if (viewerRandom) moreRandom() else more() },
            onDownload = { w, r -> download(listOf(w), mapOf(w.id to r)) },
            onTag = { t -> upd(cfg.copy(q = (cfg.q + " \"" + t + "\"").trim())); viewIndex = null },
            onClose = { viewIndex = null },
        )
        BackHandler { viewIndex = null }
    }
}
