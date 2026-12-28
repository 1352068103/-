package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppScreen
import com.example.game.GameStatus
import com.example.game.GameViewModel
import com.example.game.HubTab
import com.example.game.TowerEvolution
import com.example.ui.BattleScreen
import com.example.ui.CodexDialog
import com.example.ui.GachaResultsDialog
import com.example.ui.HubScreen
import com.example.ui.MitamaShrineScreen
import com.example.ui.RelicsListDialog
import com.example.ui.TitleScreen
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.MitamaTDTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        hideSystemBars()
        setContent {
            MitamaTDTheme {
                MitamaTDApp(viewModel)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onResume() {
        super.onResume()
        viewModel.audioEngine.onAppResume()
    }

    override fun onPause() {
        viewModel.audioEngine.onAppPause()
        super.onPause()
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
private fun MitamaTDApp(viewModel: GameViewModel) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val survivalSnapshot by viewModel.survivalSnapshot.collectAsStateWithLifecycle()
    val profile by viewModel.profileFlow.collectAsStateWithLifecycle()
    val souls by viewModel.soulsFlow.collectAsStateWithLifecycle()
    val equippedMap by viewModel.equippedMap.collectAsStateWithLifecycle()

    LaunchedEffect(ui.screen, snapshot.status) {
        if (ui.screen == AppScreen.BATTLE &&
            (snapshot.status == GameStatus.RUNNING || snapshot.status == GameStatus.PREPARING)
        ) {
            var lastStepNanos = 0L
            val minIntervalNs = if (snapshot.status == GameStatus.PREPARING) 40_000_000L else 22_000_000L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastStepNanos == 0L) {
                        lastStepNanos = frameNanos
                    } else {
                        val deltaNs = frameNanos - lastStepNanos
                        if (deltaNs >= minIntervalNs) {
                            lastStepNanos = frameNanos
                            val dt = (deltaNs / 1_000_000_000f).coerceIn(0f, 0.05f)
                            viewModel.stepFrame(dt)
                        }
                    }
                }
            }
        } else if (ui.screen == AppScreen.SURVIVAL) {
            var lastStepNanos = 0L
            val minIntervalNs = 22_000_000L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastStepNanos == 0L) {
                        lastStepNanos = frameNanos
                    } else {
                        val deltaNs = frameNanos - lastStepNanos
                        if (deltaNs >= minIntervalNs) {
                            lastStepNanos = frameNanos
                            val dt = (deltaNs / 1_000_000_000f).coerceIn(0f, 0.05f)
                            viewModel.stepSurvivalFrame(dt)
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(ui.toastMessage) {
        if (ui.toastMessage != null) {
            delay(1800L)
            viewModel.dismissToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (ui.screen) {
                    AppScreen.TITLE -> TitleScreen(
                        profile = profile,
                        soulCount = souls.size,
                        selectedDifficulty = ui.selectedDifficulty,
                        onSelectDifficulty = { viewModel.playClick(); viewModel.selectDifficulty(it) },
                        bgmEnabled = ui.bgmEnabled,
                        sfxEnabled = ui.sfxEnabled,
                        onToggleBgm = viewModel::toggleBgm,
                        onToggleSfx = viewModel::toggleSfx,
                        onPlayClick = viewModel::playClick,
                        onSelectMap = { viewModel.playClick(); viewModel.selectMap(it) },
                        onStartGame = { viewModel.playClick(); viewModel.startNewGame(it, ui.selectedDifficulty) },
                        onStartSurvival = { viewModel.playClick(); viewModel.startSurvivalMode() },
                        onOpenShrine = { viewModel.playClick(); viewModel.openShrine(null) },
                        onOpenHub = { viewModel.playClick(); viewModel.openHub(it) },
                        onOpenCodex = { viewModel.playClick(); viewModel.toggleCodexSheet(true) }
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
                            onTileTap = { x, y -> viewModel.playClick(); viewModel.handleTileTap(x, y) },
                            onSunTap = { wx, wy -> viewModel.collectSunAt(wx, wy) },
                            onUsePlantFood = { viewModel.playClick(); viewModel.usePlantFoodOnSelectedTower() },
                            onActivateStorm = { viewModel.playClick(); viewModel.activateCarrotStorm() },
                            onSelectCategory = { viewModel.playClick(); viewModel.selectCategory(it) },
                            onSelectBuildType = { viewModel.playClick(); viewModel.selectBuildType(it) },
                            onUpgradeTower = { viewModel.playClick(); viewModel.upgradeSelectedTower() },
                            onSellTower = { viewModel.playClick(); viewModel.sellSelectedTower() },
                            onCycleTarget = { viewModel.playClick(); viewModel.cycleSelectedTowerTarget() },
                            onOpenShrineForTower = { towerId ->
                                viewModel.playClick()
                                viewModel.openShrine(towerId.ifEmpty { null })
                            },
                            onAutoEquipTower = { viewModel.playClick(); viewModel.autoEquipBestSetForTower(it) },
                            onStartNextWave = { viewModel.playClick(); viewModel.startNextWave() },
                            onTogglePause = { viewModel.playClick(); viewModel.togglePause() },
                            onCycleSpeed = { viewModel.playClick(); viewModel.cycleSpeed() },
                            onToggleBgm = viewModel::toggleBgm,
                            onToggleSfx = viewModel::toggleSfx,
                            onPlayClick = viewModel::playClick,
                            onChooseRelic = { viewModel.playClick(); viewModel.chooseRelic(it) },
                            onRerollRelic = { viewModel.playClick(); viewModel.rerollRelicChoices() },
                            onToggleRelicSheet = { viewModel.playClick(); viewModel.toggleRelicSheet(it) },
                            onToggleCodexSheet = { viewModel.playClick(); viewModel.toggleCodexSheet(it) },
                            onOpenHub = { viewModel.playClick(); viewModel.openHub(it) },
                            onRestart = { viewModel.playClick(); viewModel.startNewGame(snapshot.map.id, ui.selectedDifficulty) },
                            onExitToTitle = { viewModel.playClick(); viewModel.goToTitle() },
                            onDismissStoryIntro = { viewModel.playClick(); viewModel.dismissStoryIntro() },
                            onConfirmBuild = { viewModel.playClick(); viewModel.confirmPendingBuild() },
                            onClearPlacement = { viewModel.playClick(); viewModel.clearPlacement() },
                            onOpenEvolution = { tid -> viewModel.playClick(); viewModel.openEvolutionDialog(tid) },
                            onDismissEvolution = { viewModel.dismissEvolutionDialog() },
                            onPickEvolution = { tid, evo -> viewModel.playClick(); viewModel.pickTowerEvolution(tid, evo) }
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
                            onEquipSoul = { soul, slot -> viewModel.playClick(); viewModel.equipSoulToTargetTower(soul, slot) },
                            onUnequipSoul = { soulId -> viewModel.playClick(); viewModel.unequipSoul(soulId) },
                            onEnhanceSoul = viewModel::enhanceSoul,
                            onToggleLock = viewModel::toggleLockSoul,
                            onForgeRandom = viewModel::forgeRandomSoul,
                            onSalvageSingle = viewModel::salvageSingleSoul,
                            onSalvageCommon = viewModel::salvageCommonSouls,
                            onSalvageRare = viewModel::salvageRareSouls,
                            onCraftEquipment = viewModel::craftEquipment,
                            onCraftByRecipe = viewModel::craftByRecipe,
                            onAutoCraftAll = { viewModel.playClick(); viewModel.autoCraftAll() },
                            onToggleAutoCraft = { viewModel.playClick(); viewModel.toggleAutoCraft() },
                            onOpenShop = { viewModel.playClick(); viewModel.openHub(HubTab.SHOP) },
                            onAutoEquipTarget = viewModel::autoEquipBestSetForTower
                        )
                    }

                    AppScreen.HUB -> HubScreen(
                        profile = profile,
                        ui = ui,
                        ownedSouls = souls,
                        onSelectTab = { viewModel.playClick(); viewModel.selectHubTab(it) },
                        onBack = { viewModel.playClick(); viewModel.closeHub() },
                        onPullGacha = { viewModel.playClick(); viewModel.performGachaPull(it) },
                        onPullOutfitGacha = { viewModel.playClick(); viewModel.performCarrotOutfitPull(it) },
                        onClearGachaResults = { viewModel.playClick(); viewModel.clearGachaResults() },
                        onSelectSkin = { viewModel.playClick(); viewModel.selectTowerSkin(it) },
                        onSelectCarrotOutfit = { viewModel.playClick(); viewModel.selectCarrotOutfit(it) },
                        onSalvageDuplicateOutfit = { viewModel.playClick(); viewModel.salvageDuplicateCarrotOutfit(it) },
                        onSalvageAllDuplicateOutfits = { viewModel.playClick(); viewModel.salvageAllDuplicateCarrotOutfits() },
                        onClaimAchievement = { viewModel.playClick(); viewModel.claimAchievement(it) },
                        onClaimStoryReward = { viewModel.playClick(); viewModel.claimStoryReward(it) },
                        onStartMap = { viewModel.playClick(); viewModel.startNewGame(it, ui.selectedDifficulty) },
                        onSalvageDuplicateSkin = { viewModel.playClick(); viewModel.salvageDuplicateSkin(it) },
                        onSalvageAllDuplicateSkins = { viewModel.playClick(); viewModel.salvageAllDuplicateSkins() },
                        onExchangeRandomGolden = { viewModel.playClick(); viewModel.exchangeRandomGoldenRune() },
                        onExchangeMythic = { viewModel.playClick(); viewModel.exchangeMythicRune() },
                        onExchangeSetGolden = { set, slot -> viewModel.playClick(); viewModel.exchangeSelectedSetGoldenRune(set, slot) },
                        onExchangeSpecificComponent = { viewModel.playClick(); viewModel.exchangeSpecificComponent(it) },
                        onUpgradeSoulToRadiant = { viewModel.playClick(); viewModel.upgradeSoulToRadiant(it) },
                        onBuyPlantFood = { viewModel.playClick(); viewModel.buyTacticalPlantFood() },
                        onBuyLawnmower = { viewModel.playClick(); viewModel.buyTacticalLawnmower() },
                        onBuyStormCharge = { viewModel.playClick(); viewModel.buyTacticalStormCharge() },
                        onExchangeDiamondsForDust = { viewModel.playClick(); viewModel.exchangeDiamondsForDust() },
                        onExchangeDustForEssence = { viewModel.playClick(); viewModel.exchangeDustForEssence() }
                    )

                    AppScreen.SURVIVAL -> com.example.ui.survival.SurvivalScreen(
                        snapshot = survivalSnapshot,
                        worldMap = viewModel.survivalEngine.worldMap,
                        ownedSouls = souls,
                        onMoveInput = viewModel::setSurvivalMoveInput,
                        onHarvest = viewModel::survivalInteractOrHarvest,
                        onAttack = viewModel::survivalAttack,
                        onTapWorld = viewModel::survivalTapWorld,
                        onCraft = viewModel::survivalCraft,
                        onUseItem = viewModel::survivalUseItem,
                        onChooseBoon = viewModel::survivalChooseBoon,
                        onEquipTowerWeapon = viewModel::survivalEquipTowerWeapon,
                        onDeployTower = viewModel::survivalDeployTower,
                        onEquipMitama = viewModel::survivalEquipMitama,
                        onUnequipMitama = viewModel::survivalUnequipMitama,
                        onForgeMitama = viewModel::survivalForgeMitama,
                        onToggleBuildMode = viewModel::toggleSurvivalBuildMode,
                        onSelectHousePiece = viewModel::selectSurvivalHousePiece,
                        onTapHouseTile = viewModel::tapSurvivalHouseTile,
                        onBuildQuickCottage = viewModel::buildQuickSurvivalCottage,
                        onCheckHousing = viewModel::checkSurvivalHousing,
                        onTeleportHome = viewModel::teleportSurvivalHome,
                        onRestart = viewModel::restartSurvivalMode,
                        onExitToMenu = viewModel::exitSurvivalMode
                    )
                }
            }
        }

        // Non-blocking compact floating notification pill pinned at TopCenter so left-side build tiles stay clear
        AnimatedVisibility(
            visible = ui.toastMessage != null,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                .padding(top = if (ui.screen == AppScreen.BATTLE) 52.dp else 44.dp)
        ) {
            Surface(
                color = Color(0xE6152E24),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, ImperialGoldBright.copy(alpha = 0.80f)),
                shadowElevation = 4.dp,
                modifier = Modifier.widthIn(max = 216.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = ImperialGoldBright,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = ui.toastMessage.orEmpty(),
                        color = Color(0xFFFFF8E8),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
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
        if (ui.gachaResults.isNotEmpty()) {
            GachaResultsDialog(
                results = ui.gachaResults,
                title = ui.gachaResultsTitle,
                showPullAgainButton = ui.gachaResultsShowPullAgain,
                onDismiss = { viewModel.playClick(); viewModel.clearGachaResults() },
                onPullAgain = {
                    viewModel.playClick()
                    val cnt = if (ui.gachaResults.size >= 10) 10 else 1
                    val isOutfit = ui.gachaResultsIsOutfitPool
                    viewModel.clearGachaResults()
                    if (isOutfit) viewModel.performCarrotOutfitPull(cnt) else viewModel.performGachaPull(cnt)
                }
            )
        }
    }
}
