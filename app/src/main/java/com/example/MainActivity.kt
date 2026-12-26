package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppScreen
import com.example.game.GameViewModel
import com.example.ui.BattleScreen
import com.example.ui.CodexDialog
import com.example.ui.HubScreen
import com.example.ui.MitamaShrineScreen
import com.example.ui.RelicsListDialog
import com.example.ui.TitleScreen
import com.example.ui.theme.MitamaTDTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MitamaTDTheme {
                MitamaTDApp(viewModel)
            }
        }
    }
}

@Composable
private fun MitamaTDApp(viewModel: GameViewModel) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val profile by viewModel.profileFlow.collectAsStateWithLifecycle()
    val souls by viewModel.soulsFlow.collectAsStateWithLifecycle()
    val equippedMap by viewModel.equippedMap.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(ui.screen) {
        if (ui.screen == AppScreen.BATTLE) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        viewModel.stepFrame(dt)
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    LaunchedEffect(ui.toastMessage) {
        val msg = ui.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.dismissToast()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                when (ui.screen) {
                    AppScreen.TITLE -> TitleScreen(
                        profile = profile,
                        soulCount = souls.size,
                        onSelectMap = viewModel::selectMap,
                        onStartGame = { viewModel.startNewGame(it) },
                        onOpenShrine = { viewModel.openShrine(null) },
                        onOpenHub = viewModel::openHub,
                        onOpenCodex = { viewModel.toggleCodexSheet(true) }
                    )

                    AppScreen.BATTLE -> {
                        val selectedTowerSouls = ui.selectedTowerId?.let {
                            viewModel.getEquippedSoulsForTower(it)
                        } ?: emptyList()

                        BattleScreen(
                            snapshot = snapshot,
                            engine = viewModel.engine,
                            profile = profile,
                            ui = ui,
                            equippedMap = equippedMap,
                            equippedSoulsForSelected = selectedTowerSouls,
                            onTileTap = viewModel::handleTileTap,
                            onSelectCategory = viewModel::selectCategory,
                            onSelectBuildType = viewModel::selectBuildType,
                            onUpgradeTower = viewModel::upgradeSelectedTower,
                            onSellTower = viewModel::sellSelectedTower,
                            onCycleTarget = viewModel::cycleSelectedTowerTarget,
                            onOpenShrineForTower = { towerId ->
                                viewModel.openShrine(towerId.ifEmpty { null })
                            },
                            onAutoEquipTower = viewModel::autoEquipBestSetForTower,
                            onStartNextWave = viewModel::startNextWave,
                            onTogglePause = viewModel::togglePause,
                            onCycleSpeed = viewModel::cycleSpeed,
                            onChooseRelic = viewModel::chooseRelic,
                            onToggleRelicSheet = viewModel::toggleRelicSheet,
                            onToggleCodexSheet = viewModel::toggleCodexSheet,
                            onOpenHub = viewModel::openHub,
                            onRestart = { viewModel.startNewGame(snapshot.map.id) },
                            onExitToTitle = viewModel::goToTitle
                        )
                    }

                    AppScreen.SHRINE -> {
                        val targetTower = ui.shrineTargetTowerId?.let { tid ->
                            snapshot.towers.firstOrNull { it.id == tid }
                        }
                        MitamaShrineScreen(
                            souls = souls,
                            profile = profile,
                            ui = ui,
                            targetTower = targetTower,
                            equippedMap = equippedMap,
                            onBack = viewModel::closeShrine,
                            onSelectSoul = viewModel::selectSoul,
                            onFilterChange = viewModel::setSoulFilter,
                            onEquipSoul = viewModel::equipSoulToTargetTower,
                            onUnequipSoul = viewModel::unequipSoul,
                            onEnhanceSoul = viewModel::enhanceSoul,
                            onToggleLock = viewModel::toggleLockSoul,
                            onForgeRandom = viewModel::forgeRandomSoul,
                            onSalvageCommon = viewModel::salvageCommonSouls,
                            onAutoEquipTarget = viewModel::autoEquipBestSetForTower
                        )
                    }

                    AppScreen.HUB -> HubScreen(
                        profile = profile,
                        ui = ui,
                        onSelectTab = viewModel::selectHubTab,
                        onBack = viewModel::closeHub,
                        onPullGacha = viewModel::performGachaPull,
                        onClearGachaResults = viewModel::clearGachaResults,
                        onSelectSkin = viewModel::selectTowerSkin,
                        onClaimAchievement = viewModel::claimAchievement
                    )
                }
            }
        }

        if (ui.showCodexSheet) {
            CodexDialog(onDismiss = { viewModel.toggleCodexSheet(false) })
        }
        if (ui.showRelicSheet) {
            RelicsListDialog(
                relics = snapshot.relics,
                onDismiss = { viewModel.toggleRelicSheet(false) }
            )
        }
    }
}
