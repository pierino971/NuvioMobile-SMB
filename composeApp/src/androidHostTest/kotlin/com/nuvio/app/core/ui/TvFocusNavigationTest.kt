package com.nuvio.app.core.ui

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import com.nuvio.app.AppScreenTab
import com.nuvio.app.RootTabHost
import com.nuvio.app.features.catalog.CatalogTarget
import com.nuvio.app.features.details.components.DetailActions
import com.nuvio.app.features.home.HomeCatalogSection
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.components.HomeCatalogRowSection
import com.nuvio.app.features.player.PlayerControlsShell
import com.nuvio.app.features.player.PlayerLayoutMetrics
import com.nuvio.app.features.player.PlayerPlaybackSnapshot
import com.nuvio.app.features.player.PlayerResizeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1280dp-h1200dp")
class TvFocusNavigationTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun topBarMovesRightToSwitchTabDirectlyWithoutOk() {
        lateinit var focusManager: FocusManager
        lateinit var inputModeManager: InputModeManager
        val startRequester = FocusRequester()
        var currentTab = AppScreenTab.Home

        compose.setContent {
            focusManager = LocalFocusManager.current
            inputModeManager = LocalInputModeManager.current
            var selectedTab by remember { mutableStateOf(AppScreenTab.Home) }
            currentTab = selectedTab

            val items = listOf(
                FloatingNavigationItem(
                    label = "Home",
                    selected = selectedTab == AppScreenTab.Home,
                    onClick = { selectedTab = AppScreenTab.Home },
                    icon = Icons.Filled.Home,
                ),
                FloatingNavigationItem(
                    label = "Search",
                    selected = selectedTab == AppScreenTab.Search,
                    onClick = { selectedTab = AppScreenTab.Search },
                    icon = Icons.Filled.Search,
                ),
                FloatingNavigationItem(
                    label = "Library",
                    selected = selectedTab == AppScreenTab.Library,
                    onClick = { selectedTab = AppScreenTab.Library },
                    icon = Icons.Filled.LibraryBooks,
                ),
                FloatingNavigationItem(
                    label = "Settings",
                    selected = selectedTab == AppScreenTab.Settings,
                    onClick = { selectedTab = AppScreenTab.Settings },
                    icon = Icons.Filled.Settings,
                ),
            )

            NuvioTheme {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .size(1.dp)
                            .focusRequester(startRequester)
                            .focusable(),
                    )
                    FloatingNavigationBar(
                        items = items,
                        compactSize = true,
                        isTopBar = true,
                    )
                    RootTabHost(
                        selectedTab = selectedTab,
                        modifier = Modifier.weight(1f),
                    ) { tab ->
                        Text("Content ${tab.name}")
                    }
                }
            }
        }

        compose.waitForIdle()
        compose.runOnIdle {
            inputModeManager.requestInputMode(InputMode.Keyboard)
            startRequester.requestFocus()
            focusManager.moveFocus(FocusDirection.Next)
        }
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(AppScreenTab.Home, currentTab)
            assertTrue("Expected TopBarFocus.hasFocus to be true", TopBarFocus.hasFocus)
            focusManager.moveFocus(FocusDirection.Right)
        }
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(AppScreenTab.Search, currentTab)
            assertTrue("Expected TopBarFocus.hasFocus to remain true after tab switch", TopBarFocus.hasFocus)
        }
    }

    @Test
    fun detailsBackMovesDownToPlayAndMoreOpensLabeledMenuWithFileDetails() {
        lateinit var focusManager: FocusManager
        lateinit var inputModeManager: InputModeManager
        val backRequester = FocusRequester()
        val playFocusRequester = FocusRequester()
        var detailsClicked = false

        compose.setContent {
            focusManager = LocalFocusManager.current
            inputModeManager = LocalInputModeManager.current
            NuvioTheme {
                Column(modifier = Modifier.fillMaxSize()) {
                    NuvioBackButton(
                        onClick = {},
                        modifier = Modifier
                            .focusRequester(backRequester)
                            .focusProperties { down = playFocusRequester },
                    )
                    DetailActions(
                        playLabel = "Play",
                        playEnabled = true,
                        isSaved = false,
                        isWatched = false,
                        isFavorite = false,
                        isTablet = true,
                        shuffleEnabled = false,
                        primaryFocusRequester = playFocusRequester,
                        onPlayClick = {},
                        onPlayLongClick = null,
                        onShuffleClick = null,
                        onWatchedClick = {},
                        onSaveClick = {},
                        onSaveLongClick = null,
                        onFavoriteClick = {},
                        onFileDetailsClick = { detailsClicked = true },
                    )
                }
            }
        }

        compose.waitForIdle()
        compose.runOnIdle {
            inputModeManager.requestInputMode(InputMode.Keyboard)
            backRequester.requestFocus()
            focusManager.moveFocus(FocusDirection.Down)
        }
        compose.waitForIdle()
        compose.onNodeWithText("Play").assertIsFocused()

        compose.onNodeWithContentDescription("More actions").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("File & folder details").assertIsDisplayed().performClick()
        compose.waitForIdle()
        assertTrue("Expected File & folder details click callback", detailsClicked)
    }

    @Test
    fun searchFieldDownMovesFocusToFirstResult() {
        lateinit var inputModeManager: InputModeManager
        val searchRequester = FocusRequester()
        val firstResultRequester = FocusRequester()
        val sampleSection = HomeCatalogSection(
            key = "search_movies",
            title = "Movies",
            subtitle = "",
            addonName = "Test",
            target = CatalogTarget.Addon(
                manifestUrl = "https://example.com/manifest.json",
                contentType = "movie",
                catalogId = "search",
            ),
            items = listOf(
                MetaPreview(
                    id = "tt0000001",
                    type = "movie",
                    name = "First Result",
                    poster = "https://example.com/poster.jpg",
                ),
            ),
        )

        compose.setContent {
            inputModeManager = LocalInputModeManager.current
            var query by remember { mutableStateOf("First") }
            NuvioTheme {
                Column(modifier = Modifier.fillMaxSize()) {
                    NuvioInputField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = "Search",
                        modifier = Modifier
                            .focusRequester(searchRequester)
                            .focusProperties { down = firstResultRequester }
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown) {
                                    runCatching { firstResultRequester.requestFocus() }
                                    true
                                } else {
                                    false
                                }
                            },
                    )
                    HomeCatalogRowSection(
                        section = sampleSection,
                        onPosterClick = {},
                        firstItemFocusRequester = firstResultRequester,
                    )
                }
            }
        }

        compose.waitForIdle()
        compose.runOnIdle {
            inputModeManager.requestInputMode(InputMode.Keyboard)
            searchRequester.requestFocus()
        }
        compose.waitForIdle()
        compose.onNodeWithText("First").performKeyInput {
            pressKey(Key.DirectionDown)
        }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("First Result").assertIsFocused()
    }

    @Test
    fun playerPauseMovesDownToStop() {
        lateinit var focusManager: FocusManager
        lateinit var inputModeManager: InputModeManager
        var stopped = false

        compose.setContent {
            focusManager = LocalFocusManager.current
            inputModeManager = LocalInputModeManager.current
            NuvioTheme {
                PlayerControlsShell(
                    title = "Sample Movie",
                    streamTitle = "1080p",
                    providerName = "SMB",
                    seasonNumber = null,
                    episodeNumber = null,
                    episodeTitle = null,
                    playbackSnapshot = PlayerPlaybackSnapshot(
                        isLoading = false,
                        isPlaying = true,
                        durationMs = 60_000L,
                        positionMs = 10_000L,
                    ),
                    displayedPositionMs = 10_000L,
                    metrics = PlayerLayoutMetrics.fromWidth(1280.dp),
                    resizeMode = PlayerResizeMode.Fit,
                    isLocked = false,
                    onLockToggle = {},
                    onBack = { stopped = true },
                    onTogglePlayback = {},
                    onSeekBack = {},
                    onSeekForward = {},
                    onResizeModeClick = {},
                    onSpeedClick = {},
                    onSubtitleClick = {},
                    onAudioClick = {},
                    onScrubChange = {},
                    onScrubFinished = {},
                    horizontalSafePadding = 0.dp,
                )
            }
        }

        compose.runOnIdle {
            inputModeManager.requestInputMode(InputMode.Keyboard)
        }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Pause").assertIsFocused()

        compose.runOnIdle {
            focusManager.moveFocus(FocusDirection.Down)
        }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Stop").assertIsFocused().performClick()
        compose.waitForIdle()
        assertTrue("Expected Stop click to invoke onBack", stopped)
    }
}
