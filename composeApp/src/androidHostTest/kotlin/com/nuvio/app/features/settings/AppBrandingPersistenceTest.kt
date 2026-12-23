package com.nuvio.app.features.settings

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import com.nuvio.app.features.addons.RawHttpResponse
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppBrandingPersistenceTest {

    @AfterTest
    fun tearDown() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        AppBrandingStorage.initialize(ctx)
        AppBrandingRepository.resetToDefault()
        AppBrandingRepository.clearLoadedForTest()
    }

    @Test
    fun persistsCustomAppNameAndLogoModeAcrossReloadAndResetsCleanly() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        AppBrandingStorage.initialize(ctx)
        AppBrandingRepository.clearLoadedForTest()
        AppBrandingRepository.ensureLoaded()
        assertEquals(DEFAULT_APP_BRAND_NAME, AppBrandingRepository.effectiveAppName())

        AppBrandingRepository.setCustomAppName("  TheaterBox  ")
        AppBrandingRepository.setLogoMode(AppBrandingLogoMode.TEXT_WORDMARK)
        assertEquals("TheaterBox", AppBrandingRepository.effectiveAppName())
        assertEquals(AppBrandingLogoMode.TEXT_WORDMARK, AppBrandingRepository.state.value.logoMode)

        AppBrandingRepository.clearLoadedForTest()
        AppBrandingRepository.ensureLoaded()
        assertEquals("TheaterBox", AppBrandingRepository.effectiveAppName())
        assertEquals(AppBrandingLogoMode.TEXT_WORDMARK, AppBrandingRepository.state.value.logoMode)

        AppBrandingRepository.resetToDefault()
        AppBrandingRepository.clearLoadedForTest()
        AppBrandingRepository.ensureLoaded()
        assertEquals(DEFAULT_APP_BRAND_NAME, AppBrandingRepository.effectiveAppName())
        assertNull(AppBrandingRepository.state.value.customAppName)
        assertEquals(AppBrandingLogoMode.AUTO, AppBrandingRepository.state.value.logoMode)
    }

    @Test
    fun importsDownscalesValidatesAndRemovesCustomLogoFromUrl() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        AppBrandingStorage.initialize(ctx)
        AppBrandingRepository.clearLoadedForTest()
        AppBrandingRepository.ensureLoaded()

        val badScheme = AppBrandingRepository.importCustomLogoFromUrl("ftp://example.com/logo.png")
        assertIs<AppBrandingLogoImportResult.Error>(badScheme)

        val notFound = AppBrandingRepository.importCustomLogoFromUrl("https://example.com/missing.png") { _, _ ->
            RawHttpResponse(
                status = 404,
                statusText = "Not Found",
                url = "https://example.com/missing.png",
                body = "",
                headers = emptyMap(),
            )
        }
        assertIs<AppBrandingLogoImportResult.Error>(notFound)

        val truncated = AppBrandingRepository.importCustomLogoFromUrl("https://example.com/huge.jpg") { _, _ ->
            RawHttpResponse(
                status = 200,
                statusText = "OK",
                url = "https://example.com/huge.jpg",
                body = "partial\n...[truncated]",
                bodyBytes = byteArrayOf(0xFF.toByte(), 0xD8.toByte()),
                headers = emptyMap(),
            )
        }
        assertIs<AppBrandingLogoImportResult.Error>(truncated)
        assertTrue("too large" in truncated.message.lowercase())

        val sourceBitmap = Bitmap.createBitmap(800, 400, Bitmap.Config.ARGB_8888)
        val pngBytes = ByteArrayOutputStream().use { out ->
            assertTrue(sourceBitmap.compress(Bitmap.CompressFormat.PNG, 100, out))
            out.toByteArray()
        }
        val imported = AppBrandingRepository.importCustomLogoFromUrl("https://example.com/logo.png") { _, _ ->
            RawHttpResponse(
                status = 200,
                statusText = "OK",
                url = "https://example.com/logo.png",
                body = "",
                bodyBytes = pngBytes,
                headers = mapOf("content-type" to "image/png"),
            )
        }
        assertIs<AppBrandingLogoImportResult.Success>(imported)
        val savedPath = AppBrandingRepository.state.value.customLogoPath
        assertNotNull(savedPath)
        assertTrue(File(savedPath).exists())

        val savedBytes = AppBrandingStorage.readCustomLogoBytes(savedPath)
        assertNotNull(savedBytes)
        val decoded = BitmapFactory.decodeByteArray(savedBytes, 0, savedBytes.size)
        assertNotNull(decoded)
        assertTrue(decoded.width <= 512 && decoded.height <= 512)

        AppBrandingRepository.removeCustomLogo()
        assertNull(AppBrandingRepository.state.value.customLogoPath)
        assertFalse(File(savedPath).exists())
    }
}
