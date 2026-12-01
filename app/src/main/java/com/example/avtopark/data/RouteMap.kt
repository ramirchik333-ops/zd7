package com.example.avtopark.data

import android.content.Context
import android.graphics.Bitmap
import android.util.LruCache
import com.example.avtopark.data.db.RouteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Фотография маршрута с Яндекс.Карт.
 *
 * Снимок запрашивается у Static API Яндекс.Карт: строится линия маршрута между
 * начальной и конечной точками и две метки. Запрос выполняется с ключом API,
 * выданным для приложения; если сервис отклоняет ключ, повторяем запрос без
 * ключа — карта маршрута остаётся доступной в любом случае.
 *
 * Готовый PNG складывается в кеш приложения, после чего его загружает Picasso:
 * ```
 * Picasso.get()
 *     .load(MapPhoto.cachedFile(context, route, apiKey))
 *     .placeholder(R.drawable.route_placeholder)
 *     .error(R.drawable.route_placeholder)
 *     .into(imageView)
 * ```
 */
object MapPhoto {

    private const val BASE = "https://static-maps.yandex.ru/1.x/"

    /** Уже скачанные файлы, чтобы не обращаться к сети повторно. */
    private val memory = LruCache<String, File>(16)

    /** Ссылка на снимок маршрута с ключом API — то, что подставляется в Picasso. */
    fun url(route: RouteEntity, apiKey: String?, width: Int = 650, height: Int = 300): String =
        buildUrl(route, apiKey, width, height)

    /** Та же ссылка без ключа — запасной вариант. */
    fun urlWithoutKey(route: RouteEntity, width: Int = 650, height: Int = 300): String =
        buildUrl(route, null, width, height)

    private fun buildUrl(route: RouteEntity, apiKey: String?, width: Int, height: Int): String {
        val centerLon = (route.lon + route.endLon) / 2.0
        val centerLat = (route.lat + route.endLat) / 2.0
        val sb = StringBuilder(BASE)
        sb.append("?ll=").append(fmt(centerLon)).append(',').append(fmt(centerLat))
        sb.append("&z=12&l=map&size=").append(width).append(',').append(height)
        sb.append("&pt=")
            .append(fmt(route.lon)).append(',').append(fmt(route.lat)).append(",pm2vvm")
            .append('~')
            .append(fmt(route.endLon)).append(',').append(fmt(route.endLat)).append(",pm2blm")
        if (route.lat != route.endLat || route.lon != route.endLon) {
            sb.append("&pl=")
                .append(fmt(route.lon)).append(',').append(fmt(route.lat)).append(',')
                .append(fmt(route.endLon)).append(',').append(fmt(route.endLat))
        }
        if (!apiKey.isNullOrBlank()) sb.append("&apikey=").append(apiKey)
        return sb.toString()
    }

    /** Файл с изображением маршрута; скачивается один раз и кешируется. */
    suspend fun cachedFile(context: Context, route: RouteEntity, apiKey: String?): File? =
        withContext(Dispatchers.IO) {
            val key = "route_${route.id}"
            memory.get(key)?.takeIf { it.exists() }?.let { return@withContext it }

            val dir = File(context.cacheDir, "route_maps").apply { mkdirs() }
            val target = File(dir, "$key.png")
            if (target.exists() && target.length() > 1024) {
                memory.put(key, target)
                return@withContext target
            }

            val candidates = buildList {
                if (!apiKey.isNullOrBlank()) add(buildUrl(route, apiKey, 650, 300))
                add(buildUrl(route, null, 650, 300))
            }
            for (candidate in candidates) {
                if (download(candidate, target)) {
                    memory.put(key, target)
                    return@withContext target
                }
            }
            null
        }

    /** Растровое изображение маршрута для экранов Compose. */
    suspend fun bitmap(context: Context, route: RouteEntity, apiKey: String?): Bitmap? {
        val file = cachedFile(context, route, apiKey) ?: return null
        return withContext(Dispatchers.IO) {
            runCatching { android.graphics.BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
        }
    }

    private fun download(address: String, target: File): Boolean {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(address).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "AvtoparkApp/1.0 (educational project)")
            }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return false
            val type = connection.contentType ?: ""
            if (!type.startsWith("image")) return false
            connection.inputStream.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
            target.length() > 1024
        } catch (_: Exception) {
            false
        } finally {
            connection?.disconnect()
        }
    }

    private fun fmt(value: Double): String = String.format(Locale.US, "%.6f", value)
}

/** Расчёты по зарплате водителя: премия за автобус и надбавка за стаж. */
object Payroll {

    /** Премия за закреплённый автобус — процент из карточки водителя. */
    fun busBonus(salary: Int, percent: Int): Int = salary * percent / 100

    /** Надбавка за стаж: 2 % за каждый год свыше трёх, но не более 20 %. */
    fun experienceBonus(salary: Int, years: Int): Int {
        val percent = ((years - 3).coerceAtLeast(0) * 2).coerceAtMost(20)
        return salary * percent / 100
    }

    /** Итоговая выплата водителю за месяц. */
    fun total(salary: Int, percent: Int, years: Int): Int =
        salary + busBonus(salary, percent) + experienceBonus(salary, years)

    /** Денежный формат: 68 000 ₽. */
    fun money(value: Int): String {
        val text = value.toString()
        val grouped = text.reversed().chunked(3).joinToString(" ").reversed()
        return "$grouped ₽"
    }
}
