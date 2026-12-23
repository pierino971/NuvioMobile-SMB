package com.nuvio.app.features.settings

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.nuvio.app.core.ui.NuvioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1280dp-h1200dp")
class MediaServersSettingsLayoutTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun mediaServersSectionsStackVerticallyWithoutOverlap() {
        compose.setContent {
            NuvioTheme {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    mediaServersSettingsContent(
                        isTablet = true,
                        onServerClick = {},
                        onBackupTransferClick = {},
                    )
                }
            }
        }
        compose.waitForIdle()

        val connectedBounds = compose.onNodeWithText("SERVERS", ignoreCase = true)
            .getUnclippedBoundsInRoot()
        val addBounds = compose.onNodeWithText("ADD SERVER", ignoreCase = true)
            .getUnclippedBoundsInRoot()
        val tailscaleBounds = compose.onNodeWithText("REMOTE ACCESS (TAILSCALE)", ignoreCase = true)
            .getUnclippedBoundsInRoot()
        val backupBounds = compose.onNodeWithText("Export / Import Backup", ignoreCase = true)
            .getUnclippedBoundsInRoot()

        assertTrue(
            "Expected Add ($addBounds) below Connected ($connectedBounds)",
            addBounds.top >= connectedBounds.bottom,
        )
        assertTrue(
            "Expected Tailscale ($tailscaleBounds) below Add ($addBounds)",
            tailscaleBounds.top >= addBounds.bottom,
        )
        assertTrue(
            "Expected Backup ($backupBounds) below Tailscale ($tailscaleBounds)",
            backupBounds.top >= tailscaleBounds.bottom,
        )
    }
}
