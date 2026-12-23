package com.nuvio.app.features.settings

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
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

    @Test
    fun mediaServersVerticalFocusTraversalAdvancesAcrossRows() {
        lateinit var focusManager: FocusManager
        lateinit var inputModeManager: InputModeManager
        val startRequester = FocusRequester()

        compose.setContent {
            focusManager = LocalFocusManager.current
            inputModeManager = LocalInputModeManager.current
            NuvioTheme {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .size(1.dp)
                            .focusRequester(startRequester)
                            .focusable(),
                    )
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .focusProperties { canFocus = false },
                    ) {
                        mediaServersSettingsContent(
                            isTablet = true,
                            onServerClick = {},
                            onBackupTransferClick = {},
                        )
                    }
                }
            }
        }

        compose.waitForIdle()
        compose.runOnIdle {
            inputModeManager.requestInputMode(InputMode.Keyboard)
            startRequester.requestFocus()
            assertTrue("Expected initial Down move into Media Servers", focusManager.moveFocus(FocusDirection.Down))
        }
        compose.waitForIdle()
        assertTrue(
            "Expected a focused row after entering Media Servers",
            compose.onAllNodes(isFocused()).fetchSemanticsNodes().isNotEmpty(),
        )

        repeat(3) { step ->
            compose.runOnIdle {
                assertTrue(
                    "Expected Down focus move $step to succeed",
                    focusManager.moveFocus(FocusDirection.Down),
                )
            }
            compose.waitForIdle()
            assertTrue(
                "Expected a focused node after Down step $step",
                compose.onAllNodes(isFocused()).fetchSemanticsNodes().isNotEmpty(),
            )
        }
    }
}
