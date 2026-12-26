package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlayerProfileEntity
import com.example.game.BalanceFormulas
import com.example.game.BossType
import com.example.game.GameEngine
import com.example.game.GameSnapshot
import com.example.game.GameStatus
import com.example.game.MapDefinitions
import com.example.game.MitamaSoul
import com.example.game.Monster
import com.example.game.RoguelikeRelic
import com.example.game.TowerCategory
import com.example.game.TowerInstance
import com.example.game.TowerType
import com.example.game.UiControlState
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.InkDark
import com.example.ui.theme.Jade
import com.example.ui.theme.ShrineNight
import com.example.ui.theme.ShrineNightCard
import com.example.ui.theme.ShrineNightSurface
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Palette
import com.example.game.HubTab
import com.example.ui.theme.Vermilion
import com.example.ui.theme.WashiCard
import com.example.ui.theme.WashiCream

@Composable
fun TitleScreen(
    profile: PlayerProfileEntity,
    soulCount: Int,
    onSelectMap: (String) -> Unit,
    onStartGame: (String) -> Unit,
    onOpenShrine: () -> Unit,
    onOpenHub: (HubTab) -> Unit,
    onOpenCodex: () -> Unit
) {
    val selectedMap = MapDefinitions.ALL_MAPS.firstOrNull { it.id == profile.selectedMapId }
        ?: MapDefinitions.SAKURA_GARDEN
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_garden_hero) else null

    Box(modifier = Modifier.fillMaxSize().background(ShrineNight)) {
        // Bright sunny cartoon garden hero art background
        AsyncImage(
            model = R.drawable.img_garden_hero,
            contentDescription = "萝卜保卫战果园场景",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0xCC133022),
                        0.46f to Color(0x88163626),
                        0.58f to Color(0xB8163626),
                        1f to Color(0xE8133022)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Column: Brand badge, Title, Tagline, Stats
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start
            ) {
                Surface(
                    color = Vermilion,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, ImperialGoldBright)
                ) {
                    Text(
                        text = "无尽肉鸽 · 符灵套装 · 20塔7王",
                        color = Color(0xFFFFFDF5),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "萝卜保卫战",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp, letterSpacing = 2.sp),
                    color = Color(0xFFFFFDF2)
                )
                Text(
                    text = "保卫金萝卜 · 20波倍增挑战 · 无上限升级",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ImperialGoldBright,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Stats ribbon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TitleStatCard("最高波数", "${profile.bestWave}", ImperialGoldBright, Modifier.weight(1f))
                    TitleStatCard("累计击败", BalanceFormulas.formatInt(profile.totalKills), Color(0xFF7CF0A8), Modifier.weight(1f))
                    TitleStatCard("符灵 / 星尘", "$soulCount / ${profile.soulEssence}", Color(0xFFE0B8FF), Modifier.weight(1f))
                }
            }

            // Right Column: Map selector + Primary Start CTA + Compact Action Grid
            Column(
                modifier = Modifier
                    .weight(1.08f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "选择超长地图",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFF3FBF4),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MapDefinitions.ALL_MAPS.forEach { mapDef ->
                        val active = mapDef.id == selectedMap.id
                        Surface(
                            onClick = { onSelectMap(mapDef.id) },
                            color = if (active) Color(0xEE266647) else Color(0xCC183629),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                if (active) 2.dp else 1.dp,
                                if (active) ImperialGoldBright else Color(0x669AC9A6)
                            ),
                            modifier = Modifier.weight(1f).testTag("map_card_${mapDef.id}")
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = mapDef.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (active) ImperialGoldBright else Color.White,
                                        maxLines = 1
                                    )
                                    if (active) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            Icons.Rounded.Verified,
                                            contentDescription = "已选地图",
                                            tint = ImperialGoldBright,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = mapDef.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFD6EEDD),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Primary Start CTA
                Button(
                    onClick = { onStartGame(selectedMap.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = Vermilion, contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_game_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("开始无尽守卫", style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenShrine,
                        border = BorderStroke(1.5.dp, ImperialGoldBright),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xCC183629),
                            contentColor = ImperialGoldBright
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("open_shrine_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("符灵工坊", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenCodex,
                        border = BorderStroke(1.5.dp, Color(0xFF7CF0A8)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xCC183629),
                            contentColor = Color(0xFF7CF0A8)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("open_codex_button")
                    ) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("图鉴 · 词条", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val unclaimed = profile.unclaimedAchievementCount()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onOpenHub(HubTab.GACHA) },
                        border = BorderStroke(1.5.dp, Color(0xFFFF8FAB)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xCC3B1E2E),
                            contentColor = Color(0xFFFFC2D4)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("open_gacha_button")
                    ) {
                        Icon(Icons.Rounded.Diamond, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("幸运扭蛋", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onOpenHub(HubTab.SKINS) },
                        border = BorderStroke(1.5.dp, Color(0xFF78E3F2)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xCC163C47),
                            contentColor = Color(0xFFD1F8FF)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("open_skins_button")
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("塔的外观", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onOpenHub(HubTab.ACHIEVEMENTS) },
                        border = BorderStroke(1.5.dp, ImperialGoldBright),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xCC3A3316),
                            contentColor = ImperialGoldBright
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("open_ach_button")
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(if (unclaimed > 0) "成就($unclaimed)" else "成就堂", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun TitleStatCard(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        color = Color(0xCC183629),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0x77FFD84D)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFD6EEDD), maxLines = 1)
        }
    }
}

@Composable
fun BattleScreen(
    snapshot: GameSnapshot,
    engine: GameEngine,
    profile: PlayerProfileEntity,
    ui: UiControlState,
    equippedMap: Map<String, Map<Int, String>>,
    equippedSoulsForSelected: List<MitamaSoul>,
    onTileTap: (Int, Int) -> Unit,
    onSelectCategory: (TowerCategory) -> Unit,
    onSelectBuildType: (TowerType?) -> Unit,
    onUpgradeTower: () -> Unit,
    onSellTower: () -> Unit,
    onCycleTarget: () -> Unit,
    onOpenShrineForTower: (String) -> Unit,
    onAutoEquipTower: (String) -> Unit,
    onStartNextWave: () -> Unit,
    onTogglePause: () -> Unit,
    onCycleSpeed: () -> Unit,
    onChooseRelic: (RoguelikeRelic) -> Unit,
    onToggleRelicSheet: (Boolean) -> Unit,
    onToggleCodexSheet: (Boolean) -> Unit,
    onOpenHub: (HubTab) -> Unit,
    onRestart: () -> Unit,
    onExitToTitle: () -> Unit
) {
    var resetSignal by remember { mutableIntStateOf(0) }
    val selectedTower = snapshot.towers.firstOrNull { it.id == ui.selectedTowerId }

    BackHandler { onExitToTitle() }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF2B4A23))) {
        // 1. Full-screen pan/zoom map canvas
        GameMapCanvas(
            snapshot = snapshot,
            engine = engine,
            selectedTowerId = ui.selectedTowerId,
            selectedBuildType = if (selectedTower == null) ui.selectedBuildType else null,
            equippedMap = equippedMap,
            activeSkin = profile.activeSkin(),
            resetSignal = resetSignal,
            onTileTap = onTileTap,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Floating Top HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Surface(
                color = Color(0xDD183629),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.72f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Wave & scaling multiplier badge
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "第 ${snapshot.wave} 波",
                            color = ImperialGoldBright,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "×${String.format("%.1f", snapshot.monsterHpMultPreview)}",
                            color = Color(0xFFFFB085),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            "甲${BalanceFormulas.formatCompact(snapshot.monsterArmorPreview)} · 词条${snapshot.unlockedAffixCount}/20",
                            color = Color(0xFFD6EEDD),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    // Resources
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        HudBadge(Icons.Rounded.Favorite, "${snapshot.coreHp}", Color(0xFFFF6B6B))
                        HudBadge(Icons.Rounded.MonetizationOn, BalanceFormulas.formatInt(snapshot.gold), ImperialGoldBright)
                        HudBadge(Icons.Rounded.AutoAwesome, "${profile.soulEssence}", Color(0xFFE0B8FF))
                    }

                    // Speed & Pause buttons
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = onCycleSpeed,
                            color = if (snapshot.speedMultiplier > 1) Vermilion else Color(0xFF2B5943),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("speed_toggle_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.FastForward, contentDescription = "速度", tint = Color.White, modifier = Modifier.size(14.dp))
                                Text("${snapshot.speedMultiplier}x", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        IconButton(onClick = onTogglePause, modifier = Modifier.testTag("pause_button")) {
                            Icon(
                                if (snapshot.status == GameStatus.PAUSED) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = "暂停或继续",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Secondary quick-action pills on top-end
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (snapshot.relics.isNotEmpty()) {
                    SmallActionPill(
                        label = "祝福 ${snapshot.relics.sumOf { it.stacks }}",
                        color = Color(0xFF7B4EC4),
                        onClick = { onToggleRelicSheet(true) },
                        testTag = "relics_pill"
                    )
                    Spacer(Modifier.width(5.dp))
                }
                SmallActionPill(
                    label = "扭蛋",
                    color = Color(0xFFFF7F2A),
                    onClick = { onOpenHub(HubTab.GACHA) },
                    testTag = "battle_gacha_pill"
                )
                Spacer(Modifier.width(5.dp))
                SmallActionPill(
                    label = "外观",
                    color = Color(0xFF1F9A8A),
                    onClick = { onOpenHub(HubTab.SKINS) },
                    testTag = "battle_skins_pill"
                )
                Spacer(Modifier.width(5.dp))
                SmallActionPill(
                    label = "图鉴",
                    color = Color(0xFF2B7BC0),
                    onClick = { onToggleCodexSheet(true) },
                    testTag = "codex_pill"
                )
                Spacer(Modifier.width(5.dp))
                SmallActionPill(
                    label = "视角",
                    color = Color(0xFF2B5943),
                    onClick = { resetSignal++ },
                    testTag = "reset_zoom_pill"
                )
                Spacer(Modifier.width(5.dp))
                SmallActionPill(
                    label = "退出",
                    color = Color(0xFFC94A38),
                    onClick = onExitToTitle,
                    testTag = "exit_battle_pill"
                )
            }

            // Live Boss HP & Exclusive Skill Bar
            AnimatedVisibility(visible = snapshot.activeBoss != null) {
                snapshot.activeBoss?.let { bossMonster ->
                    BossHudBar(bossMonster, modifier = Modifier.padding(top = 6.dp))
                }
            }

            // Boss Skill Trigger Announcement Banner
            AnimatedVisibility(
                visible = snapshot.bossSkillBanner != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    color = Color(0xEE8C2018),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.5.dp, ImperialGoldBright),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                ) {
                    Text(
                        text = snapshot.bossSkillBanner.orEmpty(),
                        color = Color(0xFFFFF8E8),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 10.dp)
                    )
                }
            }
        }

        // 3. Contextual Bottom Dock (Tower Inspector OR 20-Tower Build Tray)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x00183629), Color(0xE0183629), Color(0xF6183629))
                    )
                )
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            if (selectedTower != null) {
                TowerInspectorCard(
                    tower = selectedTower,
                    engine = engine,
                    equippedSouls = equippedSoulsForSelected,
                    gold = snapshot.gold,
                    onUpgrade = onUpgradeTower,
                    onSell = onSellTower,
                    onCycleTarget = onCycleTarget,
                    onOpenShrine = { onOpenShrineForTower(selectedTower.id) },
                    onAutoEquip = { onAutoEquipTower(selectedTower.id) },
                    onClose = { onSelectBuildType(ui.selectedBuildType) }
                )
            } else {
                // Category Tabs + Next Wave Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        TowerCategory.entries.forEach { cat ->
                            val active = ui.selectedCategory == cat
                            val count = TowerType.entries.count { it.category == cat }
                            Surface(
                                onClick = { onSelectCategory(cat) },
                                color = if (active) Vermilion else Color(0xCC204635),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (active) ImperialGoldBright else Color(0x449AC9A6)),
                                modifier = Modifier.testTag("cat_${cat.name}")
                            ) {
                                Text(
                                    text = "${cat.label} $count",
                                    color = if (active) Color.White else Color(0xFFD6EEDD),
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    if (snapshot.status == GameStatus.PREPARING) {
                        Surface(
                            onClick = onStartNextWave,
                            color = Jade,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFF9BF6C6)),
                            modifier = Modifier.testTag("next_wave_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(
                                    if (snapshot.wave % 10 == 0) "迎战首领" else "出怪",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    } else {
                        Text(
                            "余 ${snapshot.monsters.size + snapshot.remainingToSpawn} 怪 · 下王W${snapshot.nextBossWave}",
                            color = Color(0xFFD6EEDD),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Horizontal 20-Tower Build Cards filtered by category
                val towersInCat = TowerType.entries.filter { it.category == ui.selectedCategory }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(towersInCat, key = { it.id }) { type ->
                        val selected = ui.selectedBuildType == type
                        val affordable = snapshot.gold >= type.cost
                        Surface(
                            onClick = { onSelectBuildType(if (selected) null else type) },
                            color = when {
                                selected -> Color(0xEE357354)
                                affordable -> Color(0xDE204635)
                                else -> Color(0xAA183629)
                            },
                            shape = RoundedCornerShape(11.dp),
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                when {
                                    selected -> ImperialGoldBright
                                    affordable -> Color(type.accentHex).copy(alpha = 0.78f)
                                    else -> Color(0x33FFFFFF)
                                }
                            ),
                            modifier = Modifier.width(86.dp).testTag("tower_build_${type.name}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(Color(type.colorHex))
                                        .border(1.5.dp, Color(type.accentHex), RoundedCornerShape(7.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        type.shortName.take(1),
                                        color = Color(type.accentHex),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    type.displayName,
                                    color = if (affordable) Color.White else Color(0xFF8FB39B),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${type.cost}金",
                                    color = if (affordable) ImperialGoldBright else Color(0xFFFF9B85),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Roguelike 3-Choose-1 Relic Dialog (every 5 waves)
        if (snapshot.status == GameStatus.RELIC_PICK && snapshot.pendingRelicChoices.isNotEmpty()) {
            RelicChoiceDialog(
                wave = snapshot.wave - 1,
                choices = snapshot.pendingRelicChoices,
                onPick = onChooseRelic
            )
        }

        // 5. Game Over Dialog
        if (snapshot.status == GameStatus.GAME_OVER) {
            GameOverDialog(
                snapshot = snapshot,
                onRestart = onRestart,
                onOpenShrine = { onOpenShrineForTower("") },
                onExit = onExitToTitle
            )
        }
    }
}

@Composable
private fun HudBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(2.dp))
        Text(text, color = Color.White, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun SmallActionPill(label: String, color: Color, onClick: () -> Unit, testTag: String) {
    Surface(
        onClick = onClick,
        color = color.copy(alpha = 0.92f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color(0x55FFFFFF)),
        modifier = Modifier.testTag(testTag)
    ) {
        Text(
            label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun BossHudBar(boss: Monster, modifier: Modifier = Modifier) {
    val info = boss.bossType ?: return
    val hpFrac = (boss.hp / boss.maxHp).toFloat().coerceIn(0f, 1f)
    val cdFrac = (1f - boss.skillCooldown / boss.skillMaxCooldown.coerceAtLeast(1f)).coerceIn(0f, 1f)
    Surface(
        color = Color(0xEC2B1517),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, Color(info.accentHex)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "首领 · ${info.displayName} (${info.title})",
                    color = Color(info.accentHex),
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    "血 ${BalanceFormulas.formatCompact(boss.hp)}/${BalanceFormulas.formatCompact(boss.maxHp)} · 甲 ${BalanceFormulas.formatCompact(boss.baseArmor)}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { hpFrac },
                color = Color(0xFFFF595E),
                trackColor = Color(0xFF4A2525),
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
            )
            Spacer(Modifier.height(3.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "技能【${info.skillName}】${String.format("%.1f", boss.skillCooldown.coerceAtLeast(0f))}s",
                    color = Color(0xFFFFE066),
                    style = MaterialTheme.typography.labelSmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    boss.affixes.forEach { af ->
                        Surface(color = Color(af.colorHex), shape = RoundedCornerShape(4.dp)) {
                            Text(
                                af.shortTag,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
            LinearProgressIndicator(
                progress = { cdFrac },
                color = Color(info.ringHex),
                trackColor = Color(0xFF332028),
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp).height(3.dp).clip(RoundedCornerShape(2.dp))
            )
        }
    }
}

@Composable
private fun TowerInspectorCard(
    tower: TowerInstance,
    engine: GameEngine,
    equippedSouls: List<MitamaSoul>,
    gold: Int,
    onUpgrade: () -> Unit,
    onSell: () -> Unit,
    onCycleTarget: () -> Unit,
    onOpenShrine: () -> Unit,
    onAutoEquip: () -> Unit,
    onClose: () -> Unit
) {
    val stats = engine.computeTowerStats(tower)
    val upCost = engine.getUpgradeCost(tower)
    val canUpgrade = gold >= upCost

    Surface(
        color = Color(0xEE183629),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, Color(tower.type.accentHex)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(tower.type.colorHex))
                            .border(1.5.dp, Color(tower.type.accentHex), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(tower.type.shortName.take(1), color = Color(tower.type.accentHex), fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tower.type.displayName, color = Color.White, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.width(6.dp))
                            Surface(color = ImperialGold, shape = RoundedCornerShape(6.dp)) {
                                Text("Lv.${tower.level}", color = InkDark, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                            }
                            if (stats.stackedAuraSources > 0) {
                                Spacer(Modifier.width(5.dp))
                                Surface(color = Jade, shape = RoundedCornerShape(6.dp)) {
                                    Text("光环×${stats.stackedAuraSources}", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                }
                            }
                        }
                        Text(
                            if (tower.type.category == TowerCategory.AURA) {
                                "可叠加辐射：攻+${(stats.auraAtkBonus * 100).toInt()}% 速+${(stats.auraSpdBonus * 100).toInt()}% 暴+${(stats.auraCritRateBonus * 100).toInt()}%"
                            } else {
                                "攻${BalanceFormulas.formatCompact(stats.damage)} · 速${String.format("%.2f", stats.attackRate)} · 暴${(stats.critRate * 100).toInt()}% · 破甲${(stats.pierce * 100).toInt()}%"
                            },
                            color = Color(0xFFE5D4B8),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Text(
                    "收起",
                    color = Color(0xFFD9C5A3),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable(onClick = onClose).padding(6.dp)
                )
            }

            if (stats.activeFourSet != null || stats.activeTwoSets.isNotEmpty() || tower.sealTimer > 0f) {
                Row(
                    modifier = Modifier.padding(top = 5.dp).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (tower.sealTimer > 0f) {
                        Surface(color = Color(0xFF90E0EF), shape = RoundedCornerShape(5.dp)) {
                            Text("封印中 ${String.format("%.1f", tower.sealTimer)}s", color = InkDark, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                        }
                    }
                    stats.activeFourSet?.let { s ->
                        Surface(color = Color(s.colorHex), shape = RoundedCornerShape(5.dp)) {
                            Text("4件·${s.displayName}", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                        }
                    }
                    stats.activeTwoSets.filter { it != stats.activeFourSet }.forEach { s ->
                        Surface(color = Color(s.colorHex).copy(alpha = 0.78f), shape = RoundedCornerShape(5.dp)) {
                            Text("2件·${s.displayName}", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = onUpgrade,
                    enabled = canUpgrade,
                    colors = ButtonDefaults.buttonColors(containerColor = ImperialGold, contentColor = InkDark),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1.45f).height(48.dp).testTag("upgrade_tower_button")
                ) {
                    Icon(Icons.Rounded.Upgrade, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("升级 ${BalanceFormulas.formatInt(upCost)}金", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenShrine,
                    border = BorderStroke(1.dp, Color(0xFFD5A6FF)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEBD2FF)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.weight(1.05f).height(48.dp).testTag("tower_mitama_button")
                ) {
                    Text("符灵 ${equippedSouls.size}/6", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onAutoEquip,
                    border = BorderStroke(1.dp, Color(0xFF7AE5C2)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF7AE5C2)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.weight(0.75f).height(48.dp).testTag("auto_equip_button")
                ) {
                    Text("快装", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onCycleTarget,
                    border = BorderStroke(1.dp, Color(0xFFE5D4B8)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFF8E8)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.weight(0.7f).height(48.dp).testTag("target_mode_button")
                ) {
                    Text(tower.targetMode.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
                IconButton(
                    onClick = onSell,
                    modifier = Modifier.size(48.dp).testTag("sell_tower_button")
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "出售", tint = Color(0xFFFF7B72))
                }
            }
        }
    }
}

@Composable
private fun RelicChoiceDialog(
    wave: Int,
    choices: List<RoguelikeRelic>,
    onPick: (RoguelikeRelic) -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ShrineNightSurface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, ImperialGoldBright),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("第 $wave 波 · 肉鸽祝福", color = ImperialGoldBright, style = MaterialTheme.typography.headlineMedium)
                Text("择一祝福，可无限叠加", color = Color(0xFFD6EEDD), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    choices.forEach { relic ->
                        Surface(
                            onClick = { onPick(relic) },
                            color = ShrineNightCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, Color(relic.accentHex)),
                            modifier = Modifier.weight(1f).testTag("relic_${relic.id.name}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(relic.accentHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(relic.name, color = Color.White, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, maxLines = 1)
                                Text(relic.desc, color = Color(0xFFD6EEDD), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameOverDialog(
    snapshot: GameSnapshot,
    onRestart: () -> Unit,
    onOpenShrine: () -> Unit,
    onExit: () -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Surface(
            color = ShrineNightSurface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, Vermilion),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("金萝卜失守", color = Color(0xFFFF6B6B), style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                Text("抵达波数：第 ${snapshot.wave} 波", color = ImperialGoldBright, style = MaterialTheme.typography.titleLarge)
                Text("击败怪兽：${snapshot.kills} · 获得符灵：${snapshot.droppedSoulsThisRun} 件", color = Color(0xFFD6EEDD), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                Text("怪物血甲倍率：×${String.format("%.2f", snapshot.monsterHpMultPreview)}", color = Color(0xFFFFB085), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onRestart,
                    colors = ButtonDefaults.buttonColors(containerColor = Vermilion),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("再战无尽")
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenShrine, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("强化符灵", color = Color(0xFFE0B8FF))
                    }
                    OutlinedButton(onClick = onExit, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("返回主页", color = Color.White)
                    }
                }
            }
        }
    }
}
