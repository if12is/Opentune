package com.opentune.data

import androidx.test.core.app.ApplicationProvider
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The update APK comes in parts side by side when the server allows it, and whole when it doesn't. */
@RunWith(RobolectricTestRunner::class)
class UpdaterDownloadTest {
    private val file = ByteArray(9 * 1024 * 1024 + 123) { (it * 31 + it / 7).toByte() }
    private val name = "OpenTune-Arabic-v99.0.0-arm64-v8a.apk"
    private val rangeRequests = AtomicInteger()
    private val wholeRequests = AtomicInteger()
    private var server: java.net.ServerSocket? = null

    /** A bare HTTP server: one request per connection, closed after the answer. */
    private fun serve(ranges: Boolean, breakFirstPart: Boolean = false): String {
        val broke = AtomicInteger()
        val sumHex = MessageDigest.getInstance("SHA-256").digest(file).joinToString("") { "%02x".format(it) }
        val socket = java.net.ServerSocket(0, 50, java.net.InetAddress.getByName("127.0.0.1"))
        server = socket
        Thread {
            while (!socket.isClosed) {
                val c = runCatching { socket.accept() }.getOrNull() ?: break
                Thread {
                    runCatching {
                        c.use {
                            val reader = c.getInputStream().bufferedReader(Charsets.ISO_8859_1)
                            val path = reader.readLine().split(" ")[1]
                            var range: String? = null
                            while (true) {
                                val line = reader.readLine() ?: break
                                if (line.isEmpty()) break
                                if (line.startsWith("Range:", ignoreCase = true)) range = line.substringAfter(":").trim()
                            }
                            val out = c.getOutputStream()
                            fun head(status: String, length: Long, extra: String = "") =
                                out.write("HTTP/1.1 $status\r\nContent-Length: $length\r\nConnection: close\r\n$extra\r\n".toByteArray())
                            if (path.endsWith("SHA256SUMS.txt")) {
                                val body = "$sumHex  $name\n".toByteArray()
                                head("200 OK", body.size.toLong()); out.write(body)
                            } else if (ranges && range != null) {
                                rangeRequests.incrementAndGet()
                                val (a, b) = range.removePrefix("bytes=").split("-").map { it.toInt() }
                                var end = b
                                // One part breaks off halfway the first time it's asked for.
                                if (breakFirstPart && a == 0 && b > 0 && broke.getAndIncrement() == 0) end = a + (b - a) / 2
                                head("206 Partial Content", (b - a + 1).toLong(), "Content-Range: bytes $a-$b/${file.size}\r\n")
                                out.write(file, a, end - a + 1)
                            } else {
                                wholeRequests.incrementAndGet()
                                head("200 OK", file.size.toLong()); out.write(file)
                            }
                            out.flush()
                        }
                    }
                }.start()
            }
        }.start()
        return "http://127.0.0.1:${socket.localPort}"
    }

    @After fun stop() { server?.close() }

    private fun release(base: String) = UpdateCheck.Release(
        version = "99.0.0", page = base, notes = "",
        apk = UpdateCheck.Asset(name, "$base/$name", file.size.toLong()),
        sums = UpdateCheck.Asset("SHA256SUMS.txt", "$base/SHA256SUMS.txt", 0),
    )

    private fun download(base: String): ByteArray = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        Updater.deleteCached(context)
        val shown = mutableListOf<Float>()
        val out = Updater.download(context, release(base)) { synchronized(shown) { shown += it } }
        assertEquals(1f, shown.last())
        // Progress is reported in steps, not for every few kilobytes.
        assertTrue("progress reported ${shown.size} times", shown.size < 400)
        out.readBytes()
    }

    @Test fun fetchesInPartsWhenTheServerAllowsIt() {
        assertArrayEquals(file, download(serve(ranges = true)))
        // The size probe, then six parts.
        assertEquals(7, rangeRequests.get())
        assertEquals(0, wholeRequests.get())
    }

    @Test fun aPartThatBreaksOffPicksUpWhereItStopped() {
        assertArrayEquals(file, download(serve(ranges = true, breakFirstPart = true)))
        assertTrue(rangeRequests.get() > 7)
    }

    @Test fun fetchesWholeWhenTheServerDoesNot() {
        assertArrayEquals(file, download(serve(ranges = false)))
        assertEquals(0, rangeRequests.get())
    }
}
