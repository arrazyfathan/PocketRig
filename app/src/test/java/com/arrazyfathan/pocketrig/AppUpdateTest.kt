package com.arrazyfathan.pocketrig

import com.arrazyfathan.pocketrig.data.remote.GitHubReleaseDataSource
import com.arrazyfathan.pocketrig.domain.model.AppUpdateDownloadState
import com.arrazyfathan.pocketrig.domain.model.SemVerComparator
import com.arrazyfathan.pocketrig.presentation.util.formatByteCount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateTest {

    @Test
    fun `SemVerComparator identifies newer major, minor, and patch versions`() {
        assertTrue(SemVerComparator.isNewer("v1.1.1", "1.1.0"))
        assertTrue(SemVerComparator.isNewer("1.2.0", "1.1.9"))
        assertTrue(SemVerComparator.isNewer("v2.0.0", "1.9.9"))
        assertFalse(SemVerComparator.isNewer("1.1.0", "1.1.0"))
        assertFalse(SemVerComparator.isNewer("v1.0.9", "1.1.0"))
    }

    @Test
    fun `SemVerComparator ranks stable releases above matching prereleases`() {
        assertTrue(SemVerComparator.isNewer("1.2.0", "1.2.0-beta.1"))
        assertFalse(SemVerComparator.isNewer("1.2.0-beta.1", "1.2.0"))
        assertTrue(SemVerComparator.isNewer("1.2.0-beta.10", "1.2.0-beta.2"))
        assertTrue(SemVerComparator.isNewer("1.2.0-rc.1", "1.2.0-beta.9"))
        assertFalse(SemVerComparator.isNewer("not-a-version", "1.1.0"))
    }

    @Test
    fun `Downloading state calculates determinate progress and handles unknown size`() {
        val half = AppUpdateDownloadState.Downloading(bytesDownloaded = 512L, totalBytes = 1024L)
        assertEquals(0.5f, half.progress ?: -1f, 0.001f)
        assertEquals(50, half.percent)

        val unknown = AppUpdateDownloadState.Downloading(bytesDownloaded = 512L, totalBytes = 0L)
        assertNull(unknown.progress)
        assertNull(unknown.percent)
    }

    @Test
    fun `extractSha256Hex parses sha256sum output and rejects malformed values`() {
        val validHash = "a1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        assertEquals(
            validHash,
            GitHubReleaseDataSource.extractSha256Hex("${validHash.uppercase()}  PocketRig-v1.2.0.apk\n")
        )
        assertNull(GitHubReleaseDataSource.extractSha256Hex("not-a-hash PocketRig-v1.2.0.apk"))
        assertNull(GitHubReleaseDataSource.extractSha256Hex(""))
    }

    @Test
    fun `sanitizeFileName prevents path traversal`() {
        assertEquals("PocketRig-v1.2.0.apk", GitHubReleaseDataSource.sanitizeFileName("../PocketRig-v1.2.0.apk"))
        assertEquals("evil.apk", GitHubReleaseDataSource.sanitizeFileName("/tmp/dir/evil.apk"))
    }

    @Test
    fun `formatByteCount formats bytes, kilobytes, and megabytes cleanly`() {
        assertEquals("0 B", formatByteCount(0L))
        assertEquals("512 B", formatByteCount(512L))
        assertEquals("256 KB", formatByteCount(256L * 1024L))
        assertEquals("4.5 MB", formatByteCount((4.5 * 1024.0 * 1024.0).toLong()))
    }
}
