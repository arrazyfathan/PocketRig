package com.arrazyfathan.pocketrig.data.remote

import android.content.Context
import com.arrazyfathan.pocketrig.domain.model.AppUpdateDownloadState
import com.arrazyfathan.pocketrig.domain.model.AppUpdateError
import com.arrazyfathan.pocketrig.domain.model.AppUpdateInfo
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.json.JSONObject

class GitHubReleaseDataSource(private val context: Context) {

    private val updatesDir: File
        get() = File(context.cacheDir, UPDATES_CACHE_DIR).apply { mkdirs() }

    suspend fun fetchLatestRelease(): Result<AppUpdateInfo?> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = openHttpsConnection(
                urlString = LATEST_RELEASE_API_URL,
                acceptHeader = "application/vnd.github+json"
            )
            val statusCode = connection.responseCode
            if (statusCode != HttpURLConnection.HTTP_OK) {
                return@withContext Result.failure(IOException("GitHub API returned HTTP $statusCode"))
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            Result.success(parseLatestReleaseJson(body))
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    fun downloadAndVerifyApk(update: AppUpdateInfo): Flow<AppUpdateDownloadState> = flow {
        val safeFileName = sanitizeFileName(update.apkFileName)
        val targetFile = File(updatesDir, safeFileName)
        val tempFile = File(updatesDir, "$safeFileName.part")

        var connection: HttpURLConnection? = null
        try {
            if (tempFile.exists()) {
                tempFile.delete()
            }
            emit(AppUpdateDownloadState.Downloading(bytesDownloaded = 0L, totalBytes = update.apkSizeBytes))

            connection = openHttpsConnection(
                urlString = update.apkDownloadUrl,
                acceptHeader = "application/octet-stream"
            )
            val statusCode = connection.responseCode
            if (statusCode != HttpURLConnection.HTTP_OK) {
                emit(AppUpdateDownloadState.Failed(AppUpdateError.NETWORK))
                return@flow
            }

            val totalBytes = connection.contentLengthLong.takeIf { it > 0L } ?: update.apkSizeBytes
            val computedHash = streamToTempFile(
                connection = connection,
                tempFile = tempFile,
                totalBytes = totalBytes,
                onProgress = { downloaded, total ->
                    emit(AppUpdateDownloadState.Downloading(downloaded, total))
                }
            )

            if (!verifyChecksumIfAvailable(update.sha256Url, computedHash, onStartVerify = {
                    emit(AppUpdateDownloadState.Verifying)
                })
            ) {
                tempFile.delete()
                emit(AppUpdateDownloadState.Failed(AppUpdateError.CHECKSUM_MISMATCH))
                return@flow
            }

            if (targetFile.exists()) {
                targetFile.delete()
            }
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            cleanupOldCachedApks(keepFileName = targetFile.name)
            emit(AppUpdateDownloadState.ReadyToInstall(targetFile.absolutePath))
        } catch (ce: CancellationException) {
            tempFile.delete()
            throw ce
        } catch (io: IOException) {
            tempFile.delete()
            val error = if (io.message?.contains("ENOSPC", ignoreCase = true) == true) {
                AppUpdateError.STORAGE_OR_IO
            } else {
                AppUpdateError.NETWORK
            }
            emit(AppUpdateDownloadState.Failed(error))
        } catch (_: Exception) {
            tempFile.delete()
            emit(AppUpdateDownloadState.Failed(AppUpdateError.STORAGE_OR_IO))
        } finally {
            connection?.disconnect()
        }
    }.flowOn(Dispatchers.IO)

    fun findCachedApkPath(update: AppUpdateInfo): String? {
        val candidate = File(updatesDir, sanitizeFileName(update.apkFileName))
        if (!candidate.isFile || candidate.length() <= 0L) return null
        if (update.apkSizeBytes > 0L && candidate.length() != update.apkSizeBytes) return null
        return candidate.absolutePath
    }

    fun cleanupOldCachedApks(keepFileName: String? = null) {
        val dir = File(context.cacheDir, UPDATES_CACHE_DIR)
        if (!dir.isDirectory) return
        dir.listFiles()?.forEach { file ->
            if (file.name != keepFileName) {
                file.delete()
            }
        }
    }

    private suspend fun streamToTempFile(
        connection: HttpURLConnection,
        tempFile: File,
        totalBytes: Long,
        onProgress: suspend (Long, Long) -> Unit
    ): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(STREAM_BUFFER_BYTES)
        var downloaded = 0L
        var lastEmitTimeMs = 0L

        connection.inputStream.use { input ->
            FileOutputStream(tempFile).use { output ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = input.read(buffer)
                    if (read == -1) break
                    output.write(buffer, 0, read)
                    digest.update(buffer, 0, read)
                    downloaded += read

                    val now = System.currentTimeMillis()
                    if (now - lastEmitTimeMs >= PROGRESS_EMIT_INTERVAL_MS ||
                        (totalBytes > 0L && downloaded >= totalBytes)
                    ) {
                        lastEmitTimeMs = now
                        onProgress(downloaded, totalBytes)
                    }
                }
                output.flush()
            }
        }
        onProgress(downloaded, totalBytes)
        return digest.digest().joinToString("") { byte -> "%02x".format(byte) }
    }

    private suspend fun verifyChecksumIfAvailable(
        sha256Url: String?,
        computedHash: String,
        onStartVerify: suspend () -> Unit
    ): Boolean {
        if (sha256Url.isNullOrBlank()) return true
        onStartVerify()
        val expectedHash = fetchExpectedSha256(sha256Url) ?: return false
        return computedHash.equals(expectedHash, ignoreCase = true)
    }

    private fun fetchExpectedSha256(sha256Url: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = openHttpsConnection(
                urlString = sha256Url,
                acceptHeader = "text/plain"
            )
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
            val content = connection.inputStream.bufferedReader().use { it.readText() }
            extractSha256Hex(content)
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun openHttpsConnection(urlString: String, acceptHeader: String): HttpURLConnection {
        var currentUrl = urlString
        repeat(MAX_REDIRECTS) {
            val url = URL(currentUrl)
            require(url.protocol.equals("https", ignoreCase = true)) {
                "Refusing non-HTTPS update URL"
            }
            val conn = (url.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", acceptHeader)
                setRequestProperty("User-Agent", USER_AGENT)
            }
            val code = conn.responseCode
            if (code in REDIRECT_CODES) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IOException("Redirect without Location header")
                }
                currentUrl = URL(url, location).toString()
            } else {
                return conn
            }
        }
        throw IOException("Too many redirects while contacting release host")
    }

    companion object {
        private const val LATEST_RELEASE_API_URL =
            "https://api.github.com/repos/arrazyfathan/PocketRig/releases/latest"
        private const val USER_AGENT = "PocketRig-Android"
        private const val UPDATES_CACHE_DIR = "updates"
        private const val CONNECT_TIMEOUT_MS = 10_000
        private const val READ_TIMEOUT_MS = 20_000
        private const val STREAM_BUFFER_BYTES = 16 * 1024
        private const val PROGRESS_EMIT_INTERVAL_MS = 80L
        private const val MAX_REDIRECTS = 5
        private val REDIRECT_CODES = setOf(
            HttpURLConnection.HTTP_MOVED_PERM,
            HttpURLConnection.HTTP_MOVED_TEMP,
            HttpURLConnection.HTTP_SEE_OTHER,
            307,
            308
        )
        private val SHA256_HEX_REGEX = Regex("""^[0-9a-fA-F]{64}$""")

        internal fun parseLatestReleaseJson(jsonBody: String): AppUpdateInfo? {
            val root = JSONObject(jsonBody)
            if (root.optBoolean("draft", false)) return null

            val tagName = root.optString("tag_name", "").trim()
            if (tagName.isEmpty()) return null
            val versionName = tagName.removePrefix("v").removePrefix("V")
            val releaseTitle = root.optString("name", "").trim().ifEmpty { "Pocket Rig $tagName" }
            val releaseNotes = root.optString("body", "").trim()
            val htmlUrl = root.optString("html_url", "").trim()

            val assets = root.optJSONArray("assets") ?: return null
            var apkUrl: String? = null
            var apkName: String? = null
            var apkSize = 0L
            var sha256Url: String? = null

            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "").trim()
                val downloadUrl = asset.optString("browser_download_url", "").trim()
                if (name.isEmpty() || downloadUrl.isEmpty()) continue

                if (name.endsWith(".apk", ignoreCase = true) && apkUrl == null) {
                    apkName = name
                    apkUrl = downloadUrl
                    apkSize = asset.optLong("size", 0L)
                } else if (name.endsWith(".apk.sha256", ignoreCase = true) ||
                    name.endsWith(".sha256", ignoreCase = true)
                ) {
                    sha256Url = downloadUrl
                }
            }

            val resolvedApkUrl = apkUrl ?: return null
            val resolvedApkName = apkName ?: return null

            return AppUpdateInfo(
                versionName = versionName,
                tagName = tagName,
                releaseTitle = releaseTitle,
                releaseNotes = releaseNotes,
                apkDownloadUrl = resolvedApkUrl,
                apkFileName = resolvedApkName,
                apkSizeBytes = apkSize,
                sha256Url = sha256Url,
                releaseHtmlUrl = htmlUrl
            )
        }

        internal fun extractSha256Hex(rawContent: String): String? {
            val token = rawContent.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
            return token.takeIf { SHA256_HEX_REGEX.matches(it) }?.lowercase()
        }

        internal fun sanitizeFileName(rawName: String): String =
            rawName.substringAfterLast('/').substringAfterLast('\\')
                .replace(Regex("[^A-Za-z0-9._-]"), "_")
                .ifEmpty { "PocketRig-update.apk" }
    }
}
