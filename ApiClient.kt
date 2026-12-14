package com.elkafi.islamic.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object ApiClient {
    private const val BASE_URL = "https://elkafi.app"

    fun getLocalSurahAudio(context: Context, surahNumber: Int, reciter: String): File? {
        val dir = File(context.filesDir, "quran")
        val f = File(dir, "${reciter}_$surahNumber.mp3")
        return if (f.exists() && f.length() > 1024) f else null
    }

    suspend fun downloadSurahAudio(context: Context, surahNumber: Int, reciter: String): File? = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, "quran").apply { mkdirs() }
            val target = File(dir, "${reciter}_$surahNumber.mp3")
            val url = "https://cdn.islamic.network/quran/audio-surah/128/$reciter/$surahNumber.mp3"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 30000
            }
            conn.inputStream.use { input ->
                target.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (target.exists() && target.length() > 1024) target else null
        } catch (_: Exception) { null }
    }

    suspend fun fetchPrayerTimes(lat: Double, lon: Double, tzHours: Int, method: Int = 3): PrayerResponse = withContext(Dispatchers.IO) {
        try {
            val ts = System.currentTimeMillis() / 1000L
            val url = "https://api.aladhan.com/v1/timings/$ts?latitude=$lat&longitude=$lon&method=$method"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = conn.inputStream.bufferedReader().readText()
            val data = JSONObject(body).optJSONObject("data")
            val t = data?.optJSONObject("timings")
            val h = data?.optJSONObject("date")?.optJSONObject("hijri")
            if (t != null) {
                fun clean(k: String) = t.optString(k).split(" ").firstOrNull().orEmpty()
                val hijriText = if (h != null) {
                    "${h.optString("day")} ${h.optJSONObject("month")?.optString("ar").orEmpty()} ${h.optString("year")} هـ"
                } else ""
                val list = listOf(
                    PrayerTimeItem("الفجر", clean("Fajr")),
                    PrayerTimeItem("الشروق", clean("Sunrise")),
                    PrayerTimeItem("الظهر", clean("Dhuhr")),
                    PrayerTimeItem("العصر", clean("Asr")),
                    PrayerTimeItem("المغرب", clean("Maghrib")),
                    PrayerTimeItem("العشاء", clean("Isha"))
                )
                return@withContext PrayerResponse(list, hijriText, "Aladhan API")
            }
        } catch (_: Exception) {}
        PrayerResponse(IslamicData.calculatePrayersFromCoords(lat, lon, tzHours), "", "حساب فلكي محلي")
    }

    suspend fun reverseGeocodeCity(lat: Double, lon: Double): String? = withContext(Dispatchers.IO) {
        try {
            val url = "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=$lat&longitude=$lon&localityLanguage=ar"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
            }
            val obj = JSONObject(conn.inputStream.bufferedReader().readText())
            val place = obj.optString("city").ifBlank { obj.optString("locality").ifBlank { obj.optString("principalSubdivision") } }
            val country = obj.optString("countryName")
            if (place.isNotBlank()) {
                if (country.isNotBlank()) "$place، $country" else place
            } else null
        } catch (_: Exception) { null }
    }

    suspend fun fetchHadiths(): List<HadithItem> = withContext(Dispatchers.IO) {
        try {
            val url = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/ara-nawawi.json"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
            }
            val arr = JSONObject(conn.inputStream.bufferedReader().readText()).optJSONArray("hadiths")
                ?: return@withContext IslamicData.fallbackHadiths
            buildList {
                val max = minOf(arr.length(), 42)
                for (i in 0 until max) {
                    val o = arr.getJSONObject(i)
                    add(HadithItem(o.optInt("hadithnumber", i + 1), o.optString("text")))
                }
            }.ifEmpty { IslamicData.fallbackHadiths }
        } catch (_: Exception) {
            IslamicData.fallbackHadiths
        }
    }

    suspend fun fetchSurahText(surahNumber: Int, edition: String = "ar.asad"): List<String> = withContext(Dispatchers.IO) {
        try {
            val url = "https://api.alquran.cloud/v1/surah/$surahNumber/$edition"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
            }
            val ayahs = JSONObject(conn.inputStream.bufferedReader().readText())
                .optJSONObject("data")?.optJSONArray("ayahs") ?: return@withContext emptyList()
            buildList {
                val max = minOf(ayahs.length(), 40)
                for (i in 0 until max) {
                    val a = ayahs.getJSONObject(i)
                    add("${a.optString("text")} ﴿${a.optInt("numberInSurah")}﴾")
                }
            }
        } catch (_: Exception) { emptyList() }
    }

    suspend fun fetchLessons(category: String = ""): List<LessonItem> = withContext(Dispatchers.IO) {
        try {
            val q = if (category.isNotBlank()) "?category=${URLEncoder.encode(category, "UTF-8")}" else ""
            val conn = (URL("$BASE_URL/api/v1/islamic/lessons$q").openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = conn.inputStream.bufferedReader().readText()
            val arr = JSONObject(body).optJSONArray("lessons") ?: return@withContext IslamicData.fallbackLessons
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        LessonItem(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            scholar = o.optString("scholar"),
                            category = o.optString("category"),
                            mediaUrl = o.optString("media_url"),
                            summary = o.optString("summary")
                        )
                    )
                }
            }.ifEmpty { IslamicData.fallbackLessons }
        } catch (_: Exception) {
            IslamicData.fallbackLessons.filter { category.isBlank() || it.category == category }
        }
    }

    suspend fun askIslamicAi(question: String): String = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("$BASE_URL/api/v1/islamic/ask").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15000
                readTimeout = 20000
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
            val payload = JSONObject().put("question", question).toString()
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
            val body = stream.bufferedReader().readText()
            val obj = JSONObject(body)
            obj.optString("answer").ifBlank { obj.optString("error", "تعذر الحصول على إجابة حالياً.") }
        } catch (_: Exception) {
            "تعذر الاتصال بالخادم؛ تأكد من اتصال الإنترنت ثم أعد المحاولة."
        }
    }
}
