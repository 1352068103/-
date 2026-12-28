package com.example.ui.survival

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.MitamaSet
import com.example.game.MitamaSoul
import com.example.game.TowerType
import com.example.game.survival.CraftCategory
import com.example.game.survival.CraftRecipe
import com.example.game.survival.DayPhase
import com.example.game.survival.HousePieceType
import com.example.game.survival.RoguelikeBoon
import com.example.game.survival.RoguelikeBoonCatalog
import com.example.game.survival.SurvivalArsenalCatalog
import com.example.game.survival.SurvivalItemType
import com.example.game.survival.SurvivalRecipeCatalog
import com.example.game.survival.SurvivalSnapshot
import com.example.game.survival.SurvivalWorldMap
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun SurvivalScreen(
    snapshot: SurvivalSnapshot,
    worldMap: SurvivalWorldMap,
    ownedSouls: List<MitamaSoul> = emptyList(),
    onMoveInput: (Float, Float) -> Unit,
    onHarvest: () -> Unit,
    onAttack: () -> Unit,
    onTapWorld: (Float, Float) -> Unit = { _, _ -> },
    onCraft: (CraftRecipe) -> Unit,
    onUseItem: (SurvivalItemType) -> Unit,
    onChooseBoon: (RoguelikeBoon) -> Unit,
    onEquipTowerWeapon: (TowerType?) -> Unit = {},
    onDeployTower: (TowerType) -> Unit = {},
    onEquipMitama: (MitamaSoul) -> Unit = {},
    onUnequipMitama: (String) -> Unit = {},
    onForgeMitama: (MitamaSet) -> Unit = {},
    onToggleBuildMode: () -> Unit,
    onSelectHousePiece: (HousePieceType) -> Unit,
    onTapHouseTile: (Int, Int) -> Unit,
    onBuildQuickCottage: () -> Unit,
    onCheckHousing: () -> Unit,
    onTeleportHome: () -> Unit,
    onRestart: () -> Unit,
    onExitToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCraftDrawer by remember { mutableStateOf(false) }
    var showArsenalDialog by remember { mutableStateOf(false) }
    var showWorldAtlas by remember { mutableStateOf(false) }
    var selectedCraftCategory by remember { mutableStateOf(CraftCategory.SURVIVAL) }

    var joystickKnobX by remember { mutableFloatStateOf(0f) }
    var joystickKnobY by remember { mutableFloatStateOf(0f) }

    BackHandler(enabled = true) {
        when {
            showWorldAtlas -> showWorldAtlas = false
            showArsenalDialog -> showArsenalDialog = false
            showCraftDrawer -> showCraftDrawer = false
            snapshot.buildModeEnabled -> onToggleBuildMode()
            else -> onExitToMenu()
        }
    }

    DisposableEffect(Unit) {
        onDispose { onMoveInput(0f, 0f) }
    }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF131B14))) {
        // 1. Full wilderness + Terraria housing interactive canvas
        SurvivalCanvas(
            snapshot = snapshot,
            worldMap = worldMap,
            onTapHouseTile = onTapHouseTile,
            onTapWorld = onTapWorld,
            modifier = Modifier.fillMaxSize()
        )

        // 2. HUD & Overlay layer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TopSurvivalHeader(
                    snapshot = snapshot,
                    worldMap = worldMap,
                    onOpenAtlas = { showWorldAtlas = true },
                    onOpenArsenal = { showArsenalDialog = true },
                    onToggleBuildMode = onToggleBuildMode,
                    onExit = onExitToMenu
                )

                MiddleWarnings(snapshot)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (snapshot.buildModeEnabled) {
                    TerrariaBuilderBar(
                        snapshot = snapshot,
                        onSelectPiece = onSelectHousePiece,
                        onQuickCottage = onBuildQuickCottage,
                        onCheckHousing = onCheckHousing
                    )
                }

                BottomControlRow(
                    snapshot = snapshot,
                    joystickKnobX = joystickKnobX,
                    joystickKnobY = joystickKnobY,
                    onKnobMove = { x, y, maxR ->
                        val len = hypot(x, y)
                        if (len <= maxR) {
                            joystickKnobX = x
                            joystickKnobY = y
                        } else {
                            joystickKnobX = (x / len) * maxR
                            joystickKnobY = (y / len) * maxR
                        }
                        if (len > 4f) {
                            onMoveInput(x / len, y / len)
                        } else {
                            onMoveInput(0f, 0f)
                        }
                    },
                    onKnobRelease = {
                        joystickKnobX = 0f
                        joystickKnobY = 0f
                        onMoveInput(0f, 0f)
                    },
                    onHarvest = onHarvest,
                    onAttack = onAttack,
                    onUseItem = onUseItem,
                    onOpenCrafting = { showCraftDrawer = true }
                )
            }
        }

        if (showWorldAtlas) {
            WorldAtlasDialog(
                snapshot = snapshot,
                worldMap = worldMap,
                onTeleportHome = onTeleportHome,
                onDismiss = { showWorldAtlas = false }
            )
        }

        if (showArsenalDialog) {
            SurvivalArsenalDialog(
                snapshot = snapshot,
                ownedSouls = ownedSouls,
                onEquipTowerWeapon = onEquipTowerWeapon,
                onDeployTower = onDeployTower,
                onEquipMitama = onEquipMitama,
                onUnequipMitama = onUnequipMitama,
                onForgeMitama = onForgeMitama,
                onDismiss = { showArsenalDialog = false }
            )
        }

        if (showCraftDrawer) {
            CraftingSheetDialog(
                snapshot = snapshot,
                selectedCategory = selectedCraftCategory,
                onSelectCategory = { selectedCraftCategory = it },
                onCraft = onCraft,
                onDismiss = { showCraftDrawer = false }
            )
        }

        if (snapshot.pendingBoonChoices.isNotEmpty()) {
            RoguelikeBoonDialog(
                boons = snapshot.pendingBoonChoices,
                onSelectBoon = onChooseBoon
            )
        }

        if (snapshot.isGameOver) {
            SurvivalGameOverDialog(
                snapshot = snapshot,
                onRestart = onRestart,
                onExitToMenu = onExitToMenu
            )
        }
    }
}

@Composable
private fun TopSurvivalHeader(
    snapshot: SurvivalSnapshot,
    worldMap: SurvivalWorldMap,
    onOpenAtlas: () -> Unit,
    onOpenArsenal: () -> Unit,
    onToggleBuildMode: () -> Unit,
    onExit: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Day Clock Pill + Cycle Progress
            Surface(
                color = Color(0xDD1B261D),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, Color(snapshot.currentPhase.colorHex)),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when (snapshot.currentPhase) {
                            DayPhase.DAY -> "☀️"
                            DayPhase.DUSK -> "🌅"
                            DayPhase.NIGHT -> "🌑"
                        },
                        fontSize = 17.sp
                    )
                    Column(modifier = Modifier.widthIn(min = 90.dp)) {
                        Text(
                            text = "第 ${snapshot.daysSurvived} 天 · ${snapshot.currentPhase.displayName}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { (snapshot.timeInDaySec / snapshot.dayTotalDurationSec).coerceIn(0f, 1f) },
                            color = Color(snapshot.currentPhase.colorHex),
                            trackColor = Color(0xFF334155),
                            modifier = Modifier.width(104.dp).height(4.dp).clip(RoundedCornerShape(50))
                        )
                    }
                }
            }

            // Center: 3 Essential Survival Gauges
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SurvivalGaugePill("❤️", snapshot.health, snapshot.maxHealth, Color(0xFFE63946))
                SurvivalGaugePill("🥩", snapshot.hunger, snapshot.maxHunger, Color(0xFFF77F00))
                SurvivalGaugePill("🧠", snapshot.sanity, snapshot.maxSanity, Color(0xFF9D4EDD))
            }

            // Right: Arsenal + Terraria House Mode Toggle + Minimap + Exit
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onOpenArsenal,
                    color = Color(0xDD7C3AED),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.8.dp, Color(0xFFFFD166)),
                    modifier = Modifier.height(48.dp).testTag("survival_arsenal_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            snapshot.equippedTowerWeapon?.let { SurvivalArsenalCatalog.emojiForTower(it) } ?: "⚔️",
                            fontSize = 16.sp
                        )
                        Column {
                            Text(
                                text = "军械",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                text = "装${snapshot.equippedMitama.size}/3 · 塔${snapshot.deployedTowers.size}",
                                color = Color(0xFFFFD166),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                Surface(
                    onClick = onToggleBuildMode,
                    color = if (snapshot.buildModeEnabled) Color(0xFFFB8500) else Color(0xDD2D6A4F),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.8.dp, if (snapshot.buildModeEnabled) Color.White else Color(0xFF80ED99)),
                    modifier = Modifier.height(48.dp).testTag("survival_build_mode_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("🏠", fontSize = 16.sp)
                        Column {
                            Text(
                                text = if (snapshot.buildModeEnabled) "造房中" else "造房",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                text = "${snapshot.validHouses.size}屋/${snapshot.npcs.size}NPC",
                                color = Color(0xFFFFD166),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                MiniMapRadar(
                    snapshot = snapshot,
                    worldMap = worldMap,
                    onClick = onOpenAtlas
                )

                if (snapshot.equippedLight == SurvivalItemType.TORCH && snapshot.torchFuelSec > 0f) {
                    Surface(
                        color = Color(0xDD3A1E05),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.2.dp, Color(0xFFFF9F1C))
                    ) {
                        Text(
                            text = "🔥${snapshot.torchFuelSec.toInt()}s",
                            color = Color(0xFFFFD166),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    onClick = onExit,
                    color = Color(0xCC2B2D42),
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, Color.White),
                    modifier = Modifier.size(48.dp).testTag("survival_exit_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "返回主菜单",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Compact Biome, Equipment, Indoors & Active Boons Strip
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GearChip(
                text = "${snapshot.currentBiome.emoji}${snapshot.currentBiome.shortName} · ${snapshot.currentBiome.tempLabel}",
                bgColor = Color(snapshot.currentBiome.mapColorHex)
            )
            GearChip(
                text = "🗺️${snapshot.exploredPercent}% · 👑${snapshot.totalBossesSlain}/5",
                bgColor = Color(0xFF1E3A5F)
            )
            if (snapshot.isIndoors) {
                GearChip("🏠安全屋内 · 防查理", Color(0xFF9C6644))
            }
            snapshot.npcs.forEach { npc ->
                GearChip("${npc.kind.emoji}${npc.kind.displayName}", Color(0xFF264653))
            }
            snapshot.equippedTowerWeapon?.let {
                GearChip("主:${SurvivalArsenalCatalog.emojiForTower(it)}${it.displayName}", Color(it.colorHex))
            }
            snapshot.equippedWeapon?.let { GearChip("手:${it.emoji}${it.displayName}", Color(0xFF2D6A4F)) }
            snapshot.equippedArmor?.let { GearChip("甲:${it.emoji}${it.displayName}", Color(0xFF6C584C)) }
            snapshot.equippedHead?.let { GearChip("头:${it.emoji}${it.displayName}", Color(0xFF9D4EDD)) }
            snapshot.equippedMitama.forEach { soul ->
                GearChip("${soul.set.emoji}${soul.set.displayName}", Color(soul.set.colorHex))
            }
            snapshot.activeBoons.forEach { boonId ->
                val boon = RoguelikeBoonCatalog.ALL_BOONS.firstOrNull { it.id == boonId }
                if (boon != null) {
                    GearChip("${boon.emoji}${boon.name}", Color(0xFF8C5A00))
                }
            }
        }
    }
}

@Composable
private fun TerrariaBuilderBar(
    snapshot: SurvivalSnapshot,
    onSelectPiece: (HousePieceType) -> Unit,
    onQuickCottage: () -> Unit,
    onCheckHousing: () -> Unit
) {
    Surface(
        color = Color(0xEB1B241D),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, Color(0xFF48CAE4)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HousePieceType.entries.forEach { piece ->
                    val selected = piece == snapshot.selectedHousePiece
                    val costText = if (piece.cost.isEmpty()) "返还" else piece.cost.entries.joinToString("") { "${it.key.emoji}${it.value}" }
                    Surface(
                        onClick = { onSelectPiece(piece) },
                        color = if (selected) Color(0xFFFB8500) else Color(0xFF2C3E30),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, if (selected) Color.White else Color(0xFF52B788)),
                        modifier = Modifier.height(48.dp).testTag("house_piece_${piece.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(piece.emoji, fontSize = 16.sp)
                            Column {
                                Text(
                                    piece.displayName,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                )
                                Text(
                                    costText,
                                    color = Color(0xFFFFD166),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                                )
                            }
                        }
                    }
                }
            }

            // Terraria '?' Housing Validation Check
            Surface(
                onClick = onCheckHousing,
                color = Color(0xFF1D3557),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, Color(0xFF48CAE4)),
                modifier = Modifier.height(48.dp).testTag("housing_check_button")
            ) {
                Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                    Text("🔍 验房", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black))
                }
            }

            // Quick Cottage Preset (builds valid 5x4 house for immediate NPC housing)
            Surface(
                onClick = onQuickCottage,
                color = Color(0xFF52B788),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, Color.White),
                modifier = Modifier.height(48.dp).testTag("quick_cottage_button")
            ) {
                Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                    Text("🏡 一键木屋", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black))
                }
            }
        }
    }
}

@Composable
private fun GearChip(text: String, bgColor: Color) {
    Surface(
        color = bgColor.copy(alpha = 0.88f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Color(0x88FFFFFF))
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun SurvivalGaugePill(
    icon: String,
    current: Float,
    max: Float,
    fillColor: Color
) {
    Surface(
        color = Color(0xEE1E293B),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, fillColor.copy(alpha = 0.8f)),
        modifier = Modifier.width(82.dp).height(38.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(icon, fontSize = 11.sp)
                Text(
                    "${current.toInt()}/${max.toInt()}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold)
                )
            }
            Spacer(Modifier.height(2.dp))
            LinearProgressIndicator(
                progress = { (current / max).coerceIn(0f, 1f) },
                color = fillColor,
                trackColor = Color(0xFF334155),
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50))
            )
        }
    }
}

@Composable
private fun MiddleWarnings(snapshot: SurvivalSnapshot) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        snapshot.activeNearbyBoss?.let { boss ->
            Surface(
                color = Color(0xEE180D1F),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, Color(boss.kind.accentColorHex)),
                modifier = Modifier.widthIn(min = 240.dp, max = 360.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "👑 ${boss.kind.displayName}",
                            color = Color(boss.kind.accentColorHex),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                        )
                        Text(
                            text = "${boss.hp.toInt().coerceAtLeast(0)} / ${boss.kind.maxHp.toInt()}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    LinearProgressIndicator(
                        progress = { (boss.hp / boss.kind.maxHp).coerceIn(0f, 1f) },
                        color = Color(boss.kind.accentColorHex),
                        trackColor = Color(0xFF334155),
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                    )
                }
            }
        }

        if (snapshot.bossWarningAlert) {
            Surface(
                color = Color(0xEE0F172A),
                shape = RoundedCornerShape(50),
                border = BorderStroke(2.dp, Color(0xFF00F5D4))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "❄️ 寒霜咆哮回荡！冬夜霜角巨鹿即将降临！",
                        color = Color(0xFF00F5D4),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                    )
                }
            }
        }

        if (snapshot.houndWarningAlert) {
            Surface(
                color = Color(0xEE780000),
                shape = RoundedCornerShape(50),
                border = BorderStroke(2.dp, Color(0xFFFF0054))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = Color.Yellow, modifier = Modifier.size(18.dp))
                    Text(
                        "狼嚎四起！红眼猎犬正闻风追踪而至！",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                    )
                }
            }
        }

        if (snapshot.currentPhase == DayPhase.NIGHT && !snapshot.isInLightSource) {
            Surface(
                color = Color(0xEE3A0CA3),
                shape = RoundedCornerShape(50),
                border = BorderStroke(2.dp, Color(0xFFFF0054))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "👀 黑暗笼罩！查理即将在黑夜中袭击！快点燃火把、回营火或进安全屋！",
                        color = Color(0xFFFFD166),
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            }
        }

        val bannerToShow = if (snapshot.buildModeEnabled && snapshot.housingCheckMessage != null) {
            snapshot.housingCheckMessage
        } else {
            snapshot.statusBannerText
        }

        AnimatedVisibility(
            visible = bannerToShow != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            bannerToShow?.let { banner ->
                Surface(
                    color = Color(0xDD1B261D),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.2.dp, if (snapshot.buildModeEnabled) Color(0xFF48CAE4) else Color(0xFF52B788))
                ) {
                    Text(
                        text = banner,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomControlRow(
    snapshot: SurvivalSnapshot,
    joystickKnobX: Float,
    joystickKnobY: Float,
    onKnobMove: (Float, Float, Float) -> Unit,
    onKnobRelease: () -> Unit,
    onHarvest: () -> Unit,
    onAttack: () -> Unit,
    onUseItem: (SurvivalItemType) -> Unit,
    onOpenCrafting: () -> Unit
) {
    val maxRadiusPx = with(LocalDensity.current) { 32.dp.toPx() }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        // 1. Virtual Touch Joystick (Bottom Left)
        Box(
            modifier = Modifier
                .size(106.dp)
                .clip(CircleShape)
                .background(Color(0x55000000))
                .border(2.dp, Color(0x88FFFFFF), CircleShape)
                .pointerInput(maxRadiusPx) {
                    var dragX = 0f
                    var dragY = 0f
                    detectDragGestures(
                        onDragStart = {
                            dragX = 0f
                            dragY = 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragX += dragAmount.x
                            dragY += dragAmount.y
                            onKnobMove(dragX, dragY, maxRadiusPx)
                        },
                        onDragEnd = {
                            dragX = 0f
                            dragY = 0f
                            onKnobRelease()
                        },
                        onDragCancel = {
                            dragX = 0f
                            dragY = 0f
                            onKnobRelease()
                        }
                    )
                }
                .testTag("survival_joystick"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(joystickKnobX.roundToInt(), joystickKnobY.roundToInt()) }
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xDDFFFFFF))
                    .border(2.dp, Color(0xFFFB8500), CircleShape)
            )
        }

        // 2. Hotbar Backpack Strip (Bottom Center)
        Surface(
            color = Color(0xDD1B261D),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, Color(0xFF40534C)),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .height(64.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (snapshot.inventory.isEmpty()) {
                    Text(
                        "背包空空如也，快去采集吧！",
                        color = Color(0xFF9E8D7A),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
                snapshot.inventory.forEach { stack ->
                    val isEquipped = stack.item == snapshot.equippedWeapon ||
                        stack.item == snapshot.equippedArmor ||
                        stack.item == snapshot.equippedHead ||
                        stack.item == snapshot.equippedLight
                    Surface(
                        onClick = { onUseItem(stack.item) },
                        color = if (isEquipped) Color(0xFF3E563B) else Color(0xFF2C3E30),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isEquipped) 2.dp else 1.5.dp,
                            color = if (isEquipped) Color(0xFFFFD166) else Color(0xFF52B788)
                        ),
                        modifier = Modifier.size(50.dp).testTag("item_${stack.item.id}")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(stack.item.emoji, fontSize = 19.sp)
                            Text(
                                "x${stack.count}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // 3. Right Action Buttons: Harvest/Feed, Attack, Craft
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = onHarvest,
                color = if (snapshot.interactActionLabel == "添柴") Color(0xFFE76F51) else Color(0xFF2A9D8F),
                shape = CircleShape,
                border = BorderStroke(2.5.dp, Color.White),
                shadowElevation = 6.dp,
                modifier = Modifier.size(60.dp).testTag("action_harvest")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(if (snapshot.interactActionLabel == "添柴") "🔥" else "🪓", fontSize = 20.sp)
                    Text(
                        snapshot.interactActionLabel,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    )
                }
            }

            Surface(
                onClick = onAttack,
                color = Color(0xFFE63946),
                shape = CircleShape,
                border = BorderStroke(2.5.dp, Color.White),
                shadowElevation = 6.dp,
                modifier = Modifier.size(60.dp).testTag("action_attack")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        snapshot.equippedTowerWeapon?.let { SurvivalArsenalCatalog.emojiForTower(it) } ?: "⚔️",
                        fontSize = 20.sp
                    )
                    Text(
                        snapshot.equippedTowerWeapon?.shortName ?: "攻击",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    )
                }
            }

            Surface(
                onClick = onOpenCrafting,
                color = Color(0xFFFB8500),
                shape = CircleShape,
                border = BorderStroke(2.5.dp, Color.White),
                shadowElevation = 6.dp,
                modifier = Modifier.size(60.dp).testTag("action_crafting")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("🔨", fontSize = 20.sp)
                    Text(
                        "合成",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CraftingSheetDialog(
    snapshot: SurvivalSnapshot,
    selectedCategory: CraftCategory,
    onSelectCategory: (CraftCategory) -> Unit,
    onCraft: (CraftRecipe) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.86f),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1E281F),
            border = BorderStroke(2.5.dp, Color(0xFFFB8500))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("🔨", fontSize = 24.sp)
                        Column {
                            Text(
                                "荒野生存科技合成",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                if (snapshot.nearCampfire) "🔥 当前靠近营火，可制作烤制料理" else "💡 靠近燃烧中的营火可解锁烹饪",
                                color = if (snapshot.nearCampfire) Color(0xFF80ED99) else Color(0xFFFFD166),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "关闭合成面板", tint = Color.White)
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CraftCategory.entries.forEach { cat ->
                        val active = cat == selectedCategory
                        Surface(
                            onClick = { onSelectCategory(cat) },
                            color = if (active) Color(0xFFFB8500) else Color(0xFF2C3E30),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, if (active) Color.White else Color(0xFF52B788)),
                            modifier = Modifier.height(48.dp).testTag("craft_cat_${cat.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(cat.icon, fontSize = 16.sp)
                                Text(
                                    cat.displayName,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                val filteredRecipes = SurvivalRecipeCatalog.ALL_RECIPES.filter { it.category == selectedCategory }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredRecipes, key = { it.id }) { recipe ->
                        RecipeItemCard(
                            snapshot = snapshot,
                            recipe = recipe,
                            onCraft = { onCraft(recipe) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeItemCard(
    snapshot: SurvivalSnapshot,
    recipe: CraftRecipe,
    onCraft: () -> Unit
) {
    val hasIngredients = recipe.ingredients.all { (item, needed) ->
        snapshot.inventory.filter { it.item == item }.sumOf { it.count } >= needed
    }
    val campfireOk = !recipe.requiresNearCampfire || snapshot.nearCampfire
    val canCraft = hasIngredients && campfireOk

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C3E30)),
        border = BorderStroke(1.5.dp, if (canCraft) Color(0xFF80ED99) else Color(0xFF40534C)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF1B261D),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF52B788)),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(recipe.result.emoji, fontSize = 24.sp)
                    }
                }

                Column {
                    Text(
                        recipe.result.displayName,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        recipe.description,
                        color = Color(0xFFB7C4B8),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        recipe.ingredients.forEach { (item, needed) ->
                            val owned = snapshot.inventory.filter { it.item == item }.sumOf { it.count }
                            val hasEnough = owned >= needed
                            Text(
                                "${item.emoji} $owned/$needed",
                                color = if (hasEnough) Color(0xFF80ED99) else Color(0xFFFF4D6D),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                        if (recipe.requiresNearCampfire) {
                            Text(
                                if (snapshot.nearCampfire) "🔥营火就绪" else "🔥需靠营火",
                                color = if (snapshot.nearCampfire) Color(0xFF80ED99) else Color(0xFFFFD166),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onCraft,
                enabled = canCraft,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFB8500),
                    disabledContainerColor = Color(0xFF40534C)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp).testTag("craft_${recipe.id}")
            ) {
                Text(
                    when {
                        canCraft -> "制造"
                        !campfireOk -> "需营火"
                        else -> "缺材料"
                    },
                    color = if (canCraft) Color.White else Color(0xFFD0C4B8),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun RoguelikeBoonDialog(
    boons: List<RoguelikeBoon>,
    onSelectBoon: (RoguelikeBoon) -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.96f),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF1B241C),
            border = BorderStroke(2.8.dp, Color(0xFFFFD166))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "🌅 破晓黎明 · 肉鸽生存赐福",
                    color = Color(0xFFFFD166),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                )
                Text(
                    "黑夜已退去，从古老荒野低语中领悟一种生存力量！",
                    color = Color(0xFFD8F3DC),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp)
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    boons.forEach { boon ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectBoon(boon) }
                                .testTag("boon_${boon.id}"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2D3E31)),
                            border = BorderStroke(2.dp, if (boon.isRarityRare) Color(0xFFFFD166) else Color(0xFF52B788))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(boon.emoji, fontSize = 34.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    boon.name,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                    textAlign = TextAlign.Center
                                )
                                Surface(
                                    color = if (boon.isRarityRare) Color(0xFFFF9F1C) else Color(0xFF40916C),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        boon.tag,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    boon.description,
                                    color = Color(0xFFE2EAFC),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = { onSelectBoon(boon) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF52B788)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("选择", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurvivalGameOverDialog(
    snapshot: SurvivalSnapshot,
    onRestart: () -> Unit,
    onExitToMenu: () -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF1E0E0E),
            border = BorderStroke(3.dp, Color(0xFFE63946))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "💀 你在荒野中倒下了……",
                    color = Color(0xFFFF4D6D),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    snapshot.gameOverReason,
                    color = Color(0xFFFFD166),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(16.dp))

                Surface(
                    color = Color(0xFF2B1616),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, Color(0xFF590D22)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("存活天数", color = Color(0xFFB7A5A5), fontSize = 11.sp)
                            Text(
                                "${snapshot.daysSurvived} 天",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("击杀怪兽", color = Color(0xFFB7A5A5), fontSize = 11.sp)
                            Text(
                                "${snapshot.totalMonstersSlain}",
                                color = Color(0xFFFF9F1C),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("探索 / 首领", color = Color(0xFFB7A5A5), fontSize = 11.sp)
                            Text(
                                "${snapshot.exploredPercent}% · ${snapshot.totalBossesSlain}/5",
                                color = Color(0xFF48CAE4),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onExitToMenu,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF495057)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("survival_gameover_exit")
                    ) {
                        Text("返回主菜单", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onRestart,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFB8500)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.2f).height(48.dp).testTag("survival_gameover_restart")
                    ) {
                        Text("重新启程", color = Color.White, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}
