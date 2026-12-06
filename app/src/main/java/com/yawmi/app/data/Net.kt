package com.yawmi.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object Net {
    fun open(url: String, readTimeout: Int = 30000): HttpURLConnection {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = readTimeout
        c.instanceFollowRedirects = true
        c.setRequestProperty("User-Agent", "Yawmi/1.0 (Android)")
        return c
    }

    /** طلب GET متزامن؛ استدعِه من خيط خلفي فقط. */
    fun getBlocking(url: String, readTimeout: Int = 30000): String {
        val c = open(url, readTimeout)
        try {
            if (c.responseCode !in 200..299) throw IOException("HTTP ${c.responseCode}")
            return c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            c.disconnect()
        }
    }

    /** تنزيل ملف إلى [dest] مع نسبة التقدم؛ يُكتب أولًا في ملف .part ثم يُعاد تسميته. */
    fun download(url: String, dest: File, onProgress: (Int) -> Unit) {
        dest.parentFile?.mkdirs()
        val tmp = File(dest.path + ".part")
        val c = open(url, 60000)
        try {
            if (c.responseCode !in 200..299) throw IOException("HTTP ${c.responseCode}")
            val len = c.contentLengthLong
            c.inputStream.use { ins ->
                tmp.outputStream().use { out ->
                    val buf = ByteArray(32 * 1024)
                    var read = 0L
                    var last = -1
                    while (true) {
                        val r = ins.read(buf)
                        if (r < 0) break
                        out.write(buf, 0, r)
                        read += r
                        if (len > 0) {
                            val p = (read * 100 / len).toInt()
                            if (p != last) {
                                last = p
                                onProgress(p)
                            }
                        }
                    }
                }
            }
            if (!tmp.renameTo(dest)) throw IOException("rename failed")
        } catch (e: Exception) {
            tmp.delete()
            throw e
        } finally {
            c.disconnect()
        }
    }
}

/**
 * يقرأ المحتوى من الذاكرة المؤقتة على القرص إن وُجد، وإلا يحمّله من الإنترنت ويحفظه.
 * إن كان الملف المحفوظ تالفًا يُحذف ويُعاد التحميل.
 */
suspend fun <T> cachedParse(ctx: Context, name: String, url: String, parse: (String) -> T): T =
    withContext(Dispatchers.IO) {
        val f = File(ctx.filesDir, "cache/$name")
        if (f.exists() && f.length() > 0) {
            try {
                return@withContext parse(f.readText())
            } catch (e: Exception) {
                f.delete()
            }
        }
        val text = Net.getBlocking(url)
        val result = parse(text)
        f.parentFile?.mkdirs()
        f.writeText(text)
        result
    }
