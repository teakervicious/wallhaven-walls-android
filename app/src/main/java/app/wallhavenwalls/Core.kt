package app.wallhavenwalls

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.DisplayMetrics
import android.view.WindowManager
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

fun defaultLang(): String =
    java.util.Locale.getDefault().language.let { if (it in listOf("ru", "en", "de", "fr", "zh")) it else "en" }

data class Cfg(
    val q: String = "",
    val mode: String = "atleast",
    val res: String = "1080x1920",
    val ratios: String = "portrait",
    val fit: String = "close",
    val sorting: String = "toplist",
    val general: Boolean = true,
    val anime: Boolean = false,
    val people: Boolean = false,
    val sfw: Boolean = true,
    val sketchy: Boolean = false,
    val nsfw: Boolean = false,
    val apikey: String = "",
    val crop: Boolean = true,
    val theme: String = "system",
    val lang: String = defaultLang(),
) {
    fun save(c: Context) {
        c.getSharedPreferences("cfg", 0).edit()
            .putString("q", q).putString("mode", mode).putString("res", res)
            .putString("ratios", ratios).putString("fit", fit).putString("sorting", sorting)
            .putBoolean("general", general).putBoolean("anime", anime).putBoolean("people", people)
            .putBoolean("sfw", sfw).putBoolean("sketchy", sketchy).putBoolean("nsfw", nsfw)
            .putString("apikey", apikey).putBoolean("crop", crop)
            .putString("theme", theme).putString("lang", lang).apply()
    }

    companion object {
        fun load(c: Context): Cfg {
            val p = c.getSharedPreferences("cfg", 0)
            val d = Cfg()
            return Cfg(
                q = p.getString("q", d.q)!!, mode = p.getString("mode", d.mode)!!,
                res = p.getString("res", d.res)!!, ratios = p.getString("ratios", d.ratios)!!,
                fit = p.getString("fit", d.fit)!!, sorting = p.getString("sorting", d.sorting)!!,
                general = p.getBoolean("general", d.general), anime = p.getBoolean("anime", d.anime),
                people = p.getBoolean("people", d.people), sfw = p.getBoolean("sfw", d.sfw),
                sketchy = p.getBoolean("sketchy", d.sketchy), nsfw = p.getBoolean("nsfw", d.nsfw),
                apikey = p.getString("apikey", d.apikey)!!, crop = p.getBoolean("crop", d.crop),
                theme = p.getString("theme", d.theme)!!, lang = p.getString("lang", d.lang)!!,
            )
        }
    }
}

data class Wall(val id: String, val thumb: String, val path: String, val resolution: String) {
    val ratio: Float
        get() = resolution.split("x").let { (it[0].toFloat() / it[1].toFloat()) }
}

data class SearchResult(val items: List<Wall>, val page: Int, val last: Int, val total: Int)

object Screen {
    fun px(ctx: Context): Pair<Int, Int> {
        val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val (w, h) = if (Build.VERSION.SDK_INT >= 30) {
            val b = wm.maximumWindowMetrics.bounds; b.width() to b.height()
        } else {
            val m = DisplayMetrics()
            @Suppress("DEPRECATION") wm.defaultDisplay.getRealMetrics(m)
            m.widthPixels to m.heightPixels
        }
        return minOf(w, h) to maxOf(w, h)
    }

    fun fits(w: Wall, aspect: Float, mode: String): Boolean {
        if (mode == "any") return true
        val tol = if (mode == "exact") 0.04f else 0.25f
        return kotlin.math.abs(w.ratio / aspect - 1f) <= tol
    }
}

object Api {
    private const val BASE = "https://wallhaven.cc/api/v1"
    private fun b(v: Boolean) = if (v) "1" else "0"

    private fun query(c: Cfg, page: Int): String {
        val p = linkedMapOf(
            "q" to c.q, "page" to page.toString(), "sorting" to c.sorting,
            "categories" to b(c.general) + b(c.anime) + b(c.people),
            "purity" to b(c.sfw) + b(c.sketchy) + b(c.nsfw),
        )
        if (c.sorting == "toplist") p["topRange"] = "1y"
        val r = c.res.trim().lowercase().replace('\u00d7', 'x')
        if (r.isNotEmpty()) p[if (c.mode == "atleast") "atleast" else "resolutions"] = r
        if (c.ratios.isNotBlank()) p["ratios"] = c.ratios
        if (c.apikey.isNotBlank()) p["apikey"] = c.apikey.trim()
        return p.entries.joinToString("&") { it.key + "=" + URLEncoder.encode(it.value, "UTF-8") }
    }

    fun bytes(url: String): ByteArray {
        repeat(3) {
            val con = URL(url).openConnection() as HttpURLConnection
            con.connectTimeout = 20000
            con.readTimeout = 60000
            con.setRequestProperty("User-Agent", "WallhavenWalls/2.0")
            if (con.responseCode == 429) { con.disconnect(); Thread.sleep(5000); return@repeat }
            try { return con.inputStream.use { it.readBytes() } } finally { con.disconnect() }
        }
        throw RuntimeException("err_rate")
    }

    private fun get(url: String) = String(bytes(url), Charsets.UTF_8)

    fun search(c: Cfg, page: Int): SearchResult {
        val j = JSONObject(get("$BASE/search?" + query(c, page)))
        val arr = j.getJSONArray("data")
        val list = (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            Wall(o.getString("id"), o.getJSONObject("thumbs").getString("large"),
                o.getString("path"), o.getString("resolution"))
        }
        val m = j.getJSONObject("meta")
        return SearchResult(list, m.getInt("current_page"), m.getInt("last_page"), m.getInt("total"))
    }

    fun tags(id: String, key: String): List<String> {
        val u = "$BASE/w/$id" + if (key.isNotBlank()) "?apikey=" + URLEncoder.encode(key.trim(), "UTF-8") else ""
        val arr = JSONObject(get(u)).getJSONObject("data").optJSONArray("tags") ?: return emptyList()
        return (0 until arr.length()).map { arr.getJSONObject(it).getString("name") }
    }
}

object Saver {
    private const val DIR = "Wallhaven"

    fun downloaded(ctx: Context): Set<String> =
        ctx.getSharedPreferences("dl", 0).getStringSet("ids", emptySet())!!.toSet()

    fun mark(ctx: Context, ids: Collection<String>) {
        ctx.getSharedPreferences("dl", 0).edit().putStringSet("ids", downloaded(ctx) + ids).apply()
    }

    fun save(ctx: Context, w: Wall, crop: Boolean, aspect: Float, view: FloatArray? = null) {
        val png = w.path.endsWith(".png", true)
        var out = Api.bytes(w.path)
        var suffix = ""
        if (crop) {
            val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(out, 0, out.size, o)
            var s = 1
            while ((o.outWidth / s).toLong() * (o.outHeight / s) > 24_000_000L) s *= 2
            val bmp = BitmapFactory.decodeByteArray(out, 0, out.size,
                BitmapFactory.Options().apply { inSampleSize = s })
                ?: throw RuntimeException("err_decode")
            val bw = bmp.width
            val bh = bmp.height
            val region = if (view != null && view.size == 4) {
                val x = (view[0] * bw).toInt().coerceIn(0, bw - 1)
                val y = (view[1] * bh).toInt().coerceIn(0, bh - 1)
                val rw = ((view[2] - view[0]) * bw).toInt().coerceIn(1, bw - x)
                val rh = ((view[3] - view[1]) * bh).toInt().coerceIn(1, bh - y)
                listOf(x, y, rw, rh)
            } else if (bw.toFloat() / bh > aspect) {
                val nw = (bh * aspect).toInt(); listOf((bw - nw) / 2, 0, nw, bh)
            } else {
                val nh = (bw / aspect).toInt(); listOf(0, (bh - nh) / 2, bw, nh)
            }
            val cropped = Bitmap.createBitmap(bmp, region[0], region[1], region[2], region[3])
            val bos = ByteArrayOutputStream()
            if (png) cropped.compress(Bitmap.CompressFormat.PNG, 100, bos)
            else cropped.compress(Bitmap.CompressFormat.JPEG, 95, bos)
            out = bos.toByteArray()
            suffix = "_screen"
        }
        val name = "wallhaven-${w.id}$suffix." + if (png) "png" else "jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, if (png) "image/png" else "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/" + DIR)
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val res = ctx.contentResolver
        val uri = res.insert(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), values)
            ?: throw RuntimeException("err_file")
        try {
            res.openOutputStream(uri)!!.use { it.write(out) }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            res.update(uri, values, null, null)
        } catch (e: Exception) {
            res.delete(uri, null, null); throw e
        }
    }
}
