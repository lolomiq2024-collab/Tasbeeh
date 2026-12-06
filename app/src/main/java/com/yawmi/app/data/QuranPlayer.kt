package com.yawmi.app.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

/**
 * مشغّل القرآن المسموع بصوت القارئ فارس عباد.
 * البث من mp3quran.net، مع إمكانية تنزيل كل سورة للاستماع دون إنترنت.
 */
object QuranPlayer {
    private const val FALLBACK = "https://server8.mp3quran.net/frs_a/"
    private const val API = "https://mp3quran.net/api/v3/reciters?language=ar"

    private var mp: MediaPlayer? = null
    private var base: String? = null
    private var token = 0
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    var current by mutableIntStateOf(0)
    var playing by mutableStateOf(false)
    var preparing by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    /** نسبة تنزيل كل سورة جارٍ تنزيلها. */
    val downloading = mutableStateMapOf<Int, Int>()
    val downloaded = mutableStateMapOf<Int, Boolean>()

    private fun file(ctx: Context, n: Int) = File(ctx.filesDir, "frs/%03d.mp3".format(n))

    fun refresh(ctx: Context) {
        for (n in 1..114) downloaded[n] = file(ctx, n).exists()
    }

    private suspend fun resolveBase(): String {
        base?.let { return it }
        val b = try {
            val txt = withContext(Dispatchers.IO) { Net.getBlocking(API, 10000) }
            val arr = JSONObject(txt).getJSONArray("reciters")
            var found: String? = null
            for (i in 0 until arr.length()) {
                val r = arr.getJSONObject(i)
                val name = r.optString("name")
                if (name.contains("فارس") && name.contains("عباد")) {
                    val m = r.getJSONArray("moshaf")
                    for (j in 0 until m.length()) {
                        val mo = m.getJSONObject(j)
                        if (mo.optInt("surah_total") >= 114) {
                            found = mo.getString("server")
                            break
                        }
                    }
                    if (found == null && m.length() > 0) found = m.getJSONObject(0).getString("server")
                    break
                }
            }
            val f = found
            if (f == null) FALLBACK else if (f.endsWith("/")) f else "$f/"
        } catch (e: Exception) {
            FALLBACK
        }
        base = b
        return b
    }

    private fun release() {
        try {
            mp?.release()
        } catch (e: Exception) {
        }
        mp = null
        playing = false
    }

    fun play(ctx: Context, n: Int) {
        val app = ctx.applicationContext
        release()
        val my = ++token
        current = n
        preparing = true
        error = null
        scope.launch {
            val f = file(app, n)
            val src = if (f.exists()) f.absolutePath else resolveBase() + "%03d.mp3".format(n)
            if (my != token) return@launch
            try {
                val p = MediaPlayer()
                p.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                p.setDataSource(src)
                p.setOnPreparedListener {
                    if (my == token) {
                        preparing = false
                        it.start()
                        playing = true
                    }
                }
                p.setOnCompletionListener {
                    playing = false
                    if (my == token && current < 114) play(app, current + 1)
                }
                p.setOnErrorListener { _, _, _ ->
                    if (my == token) {
                        error = "تعذّر تشغيل السورة. تحقق من الاتصال بالإنترنت."
                        preparing = false
                        playing = false
                    }
                    true
                }
                mp = p
                p.prepareAsync()
            } catch (e: Exception) {
                error = "تعذّر تشغيل السورة. تحقق من الاتصال بالإنترنت."
                preparing = false
            }
        }
    }

    fun toggle() {
        val p = mp ?: return
        try {
            if (p.isPlaying) {
                p.pause()
                playing = false
            } else {
                p.start()
                playing = true
            }
        } catch (e: Exception) {
        }
    }

    fun position(): Int = try {
        mp?.currentPosition ?: 0
    } catch (e: Exception) {
        0
    }

    fun duration(): Int = try {
        if (preparing) 0 else (mp?.duration ?: 0).coerceAtLeast(0)
    } catch (e: Exception) {
        0
    }

    fun seekTo(ms: Int) {
        try {
            mp?.seekTo(ms)
        } catch (e: Exception) {
        }
    }

    fun download(ctx: Context, n: Int) {
        if (downloading.containsKey(n)) return
        val app = ctx.applicationContext
        downloading[n] = 0
        scope.launch {
            try {
                val url = resolveBase() + "%03d.mp3".format(n)
                withContext(Dispatchers.IO) {
                    Net.download(url, file(app, n)) { p -> downloading[n] = p }
                }
                downloaded[n] = true
            } catch (e: Exception) {
                error = "تعذّر تنزيل السورة. تحقق من الاتصال بالإنترنت."
            } finally {
                downloading.remove(n)
            }
        }
    }

    fun delete(ctx: Context, n: Int) {
        file(ctx, n).delete()
        downloaded[n] = false
    }
}
