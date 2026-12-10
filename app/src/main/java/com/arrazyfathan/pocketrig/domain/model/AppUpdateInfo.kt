package com.arrazyfathan.pocketrig.domain.model

import androidx.compose.runtime.Immutable

data class AppUpdateInfo(
    val versionName: String,
    val tagName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val apkFileName: String,
    val apkSizeBytes: Long,
    val sha256Url: String? = null,
    val releaseHtmlUrl: String = ""
)

enum class AppUpdateError {
    NETWORK,
    NO_APK_ASSET,
    CHECKSUM_MISMATCH,
    STORAGE_OR_IO
}

sealed interface AppUpdateCheckResult {
    data object UpToDate : AppUpdateCheckResult
    data class UpdateAvailable(val update: AppUpdateInfo) : AppUpdateCheckResult
    data class Failed(val error: AppUpdateError) : AppUpdateCheckResult
}

@Immutable
sealed interface AppUpdateDownloadState {
    data object Idle : AppUpdateDownloadState
    data class Downloading(val bytesDownloaded: Long, val totalBytes: Long) : AppUpdateDownloadState {
        val progress: Float?
            get() = if (totalBytes > 0L) {
                (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            } else {
                null
            }

        val percent: Int?
            get() = progress?.let { (it * 100f).toInt().coerceIn(0, 100) }
    }

    data object Verifying : AppUpdateDownloadState
    data class ReadyToInstall(val apkFilePath: String) : AppUpdateDownloadState
    data class Failed(val error: AppUpdateError) : AppUpdateDownloadState
}

/**
 * Pure Kotlin SemVer 2.0.0 comparator supporting optional leading `v` and prerelease tags.
 */
object SemVerComparator {
    private val SEMVER_REGEX = Regex("""^v?(\d+)\.(\d+)\.(\d+)(?:-([0-9A-Za-z.-]+))?(?:\+.*)?$""")

    private data class ParsedVersion(val major: Int, val minor: Int, val patch: Int, val preRelease: String?) :
        Comparable<ParsedVersion> {
        override fun compareTo(other: ParsedVersion): Int {
            val coreCmp = compareValuesBy(this, other, { it.major }, { it.minor }, { it.patch })
            if (coreCmp != 0) return coreCmp

            val leftPre = preRelease
            val rightPre = other.preRelease
            return when {
                leftPre == null && rightPre == null -> 0
                leftPre == null -> 1
                rightPre == null -> -1
                else -> comparePreRelease(leftPre, rightPre)
            }
        }

        private fun comparePreRelease(left: String, right: String): Int {
            val leftParts = left.split('.')
            val rightParts = right.split('.')
            val count = minOf(leftParts.size, rightParts.size)
            for (i in 0 until count) {
                val lp = leftParts[i]
                val rp = rightParts[i]
                if (lp == rp) continue
                val lNum = lp.toIntOrNull()
                val rNum = rp.toIntOrNull()
                return when {
                    lNum != null && rNum != null -> lNum.compareTo(rNum)
                    lNum != null -> -1
                    rNum != null -> 1
                    else -> lp.compareTo(rp)
                }
            }
            return leftParts.size.compareTo(rightParts.size)
        }
    }

    fun isNewer(candidate: String, current: String): Boolean {
        val parsedCandidate = parse(candidate) ?: return false
        val parsedCurrent = parse(current) ?: return false
        return parsedCandidate > parsedCurrent
    }

    private fun parse(raw: String): ParsedVersion? {
        val match = SEMVER_REGEX.matchEntire(raw.trim()) ?: return null
        val major = match.groupValues[1].toIntOrNull() ?: return null
        val minor = match.groupValues[2].toIntOrNull() ?: return null
        val patch = match.groupValues[3].toIntOrNull() ?: return null
        val pre = match.groupValues[4].takeIf { it.isNotEmpty() }
        return ParsedVersion(major, minor, patch, pre)
    }
}
