package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Info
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import com.example.game.HubTab
import com.example.game.StoryCatalog
import com.example.game.TowerGuideCatalog
import com.example.ui.theme.Vermilion
import com.example.ui.theme.WashiCard
import com.example.ui.theme.WashiCream

@Composable
fun TitleScreen(
    profile: PlayerProfileEntity,
    soulCount: Int,
    bgmEnabled: Boolean = true,
    sfxEnabled: Boolean = true,
    onToggleBgm: () -> Unit = {},
    onToggleSfx: () -> Unit = {},
    onPlayClick: () -> Unit = {},
    onSelectMap: (String) -> Unit,
    onStartGame: (String) -> Unit,
    onOpenShrine: () -> Unit,
    onOpenHub: (HubTab) -> Unit,
    onOpenCodex: () -> Unit
) {
    val selectedMap = MapDefinitions.ALL_MAPS.firstOrNull { it.id == profile.selectedMapId }
        ?: MapDefinitions.SAKURA_GARDEN
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_garden_hero) else null
    val unclaimed = profile.unclaimedAchievementCount()
    val unclaimedStory = profile.unclaimedStoryRewardCount()

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF182422))) {
        // Full-bleed bright sunny garden hero art
        AsyncImage(
            model = R.drawable.img_garden_hero,
            contentDescription = "萝卜保卫战主场景",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle crisp Arknights-style angled dark veil only on right menu zone & bottom-left
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0x66101B19),
                        0.45f to Color(0x33101B19),
                        0.60f to Color(0xA614201E),
                        1f to Color(0xE014201E)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Resource Strip (Arknights clean minimalist HUD)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xCC162422),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, Color(0x66FFFFFF))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.size(6.dp, 18.dp).background(Vermilion))
                        Text("萝卜保卫战", color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp))
                        Text("无尽塔防", color = ImperialGoldBright, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    LobbyResourceChip(Icons.Rounded.Diamond, "${profile.magatama}", "钻石", Color(0xFF78E3F2))
                    LobbyResourceChip(Icons.Rounded.AutoAwesome, "${profile.soulEssence}", "星尘", Color(0xFFE0B8FF))
                    LobbyResourceChip(Icons.Rounded.Shield, "$soulCount", "芯片", ImperialGoldBright)
                    IconButton(
                        onClick = onToggleBgm,
                        modifier = Modifier.size(48.dp).testTag("lobby_bgm_toggle")
                    ) {
                        Icon(
                            if (bgmEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = "背景音乐开关",
                            tint = if (bgmEnabled) Color(0xFF7CF0A8) else Color(0xFF8FA39E),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleSfx,
                        modifier = Modifier.size(48.dp).testTag("lobby_sfx_toggle")
                    ) {
                        Icon(
                            if (sfxEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "音效开关",
                            tint = if (sfxEnabled) ImperialGoldBright else Color(0xFF8FA39E),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Main Body: Left Clean Showcase + Progress | Right Arknights Tactical Block Menu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Left Showcase Column (minimal, airy, leaves hero artwork visible!)
                Column(
                    modifier = Modifier.weight(0.95f).padding(bottom = 6.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = "最高记录",
                        color = Color(0xCCFFFFFF),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Column {
                            Text(
                                text = "W${profile.bestWave}",
                                color = Color.White,
                                style = MaterialTheme.typography.displaySmall.copy(fontSize = 42.sp, fontWeight = FontWeight.Black)
                            )
                            Text("已到达波数", color = ImperialGoldBright, style = MaterialTheme.typography.labelSmall)
                        }
                        Box(modifier = Modifier.width(1.5.dp).height(34.dp).background(Color(0x55FFFFFF)))
                        Column {
                            Text(
                                text = BalanceFormulas.formatInt(profile.totalKills),
                                color = Color(0xFF7CF0A8),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black)
                            )
                            Text("累计击破怪兽", color = Color(0xDDFFFFFF), style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    // Horizontally scrollable 5-Map Selector Strip with biome dot, spawn count & best wave!
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MapDefinitions.ALL_MAPS.forEach { mapDef ->
                            val active = mapDef.id == selectedMap.id
                            val mapBest = profile.bestWaveForMap(mapDef.id)
                            val themeAccent = Color(mapDef.theme.accentHex)
                            Surface(
                                onClick = { onSelectMap(mapDef.id) },
                                color = if (active) Color(0xF5FFFFFF) else Color(0xC0162422),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(
                                    if (active) 2.dp else 1.dp,
                                    if (active) themeAccent else Color(0x55FFFFFF)
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("map_card_${mapDef.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(themeAccent)
                                    )
                                    Column(verticalArrangement = Arrangement.Center) {
                                        Text(
                                            mapDef.name,
                                            color = if (active) Color(0xFF182422) else Color.White,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                            maxLines = 1
                                        )
                                        Text(
                                            if (mapBest > 0) "${mapDef.spawnPoints.size}口 · W$mapBest" else "${mapDef.spawnPoints.size}口 · 未通关",
                                            color = if (active) Color(0xFF3E524D) else Color(0xFFBFD3CE),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Right Column: Iconic Arknights-Style Tactical Menu Matrix
                Column(
                    modifier = Modifier.weight(1.15f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                ) {
                    // BIG Primary Combat Block (作战)
                    Surface(
                        onClick = { onStartGame(selectedMap.id) },
                        color = Color(0xF5F5F7F5),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(2.dp, Vermilion),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(82.dp)
                            .testTag("start_game_button")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Subtle right diagonal accent bar
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(12.dp)
                                    .fillMaxHeight()
                                    .background(Vermilion)
                            )
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            "作战",
                                            color = Color(0xFF14201E),
                                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, fontSize = 30.sp)
                                        )
                                        Surface(color = Vermilion, shape = RoundedCornerShape(3.dp)) {
                                            Text("START", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                    Text(
                                        "当前地图：${selectedMap.name} · ${selectedMap.subtitle}",
                                        color = Color(0xFF3E524D),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = "开始作战",
                                    tint = Vermilion,
                                    modifier = Modifier.size(44.dp).padding(end = 6.dp)
                                )
                            }
                        }
                    }

                    // Middle Row: 3 Big Feature Tiles (主线剧情 / 芯片工坊 / 幸运扭蛋)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArknightsLobbyTile(
                            title = if (unclaimedStory > 0) "主线·$unclaimedStory" else "主线剧情",
                            subtitle = if (unclaimedStory > 0) "可领剧情奖励!" else "5章故事/领奖",
                            accent = Color(0xFFFFB703),
                            icon = Icons.Rounded.MenuBook,
                            onClick = { onOpenHub(HubTab.STORY) },
                            badgeDot = unclaimedStory > 0,
                            modifier = Modifier.weight(1f).height(64.dp).testTag("open_story_button")
                        )
                        ArknightsLobbyTile(
                            title = "芯片工坊",
                            subtitle = "强化/搭配($soulCount)",
                            accent = Color(0xFF9B5DE5),
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = onOpenShrine,
                            modifier = Modifier.weight(1f).height(64.dp).testTag("open_shrine_button")
                        )
                        ArknightsLobbyTile(
                            title = "幸运扭蛋",
                            subtitle = "抽芯片/外观",
                            accent = Color(0xFFFF6B9E),
                            icon = Icons.Rounded.Diamond,
                            onClick = { onOpenHub(HubTab.GACHA) },
                            modifier = Modifier.weight(1f).height(64.dp).testTag("open_gacha_button")
                        )
                    }

                    // Bottom Row: 3 Compact Utility Tiles (图鉴 / 外观 / 成就)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArknightsLobbyTile(
                            title = "图鉴",
                            subtitle = "炮塔 / 芯片 / 王",
                            accent = Color(0xFF4CC9F0),
                            icon = Icons.Rounded.MenuBook,
                            onClick = onOpenCodex,
                            modifier = Modifier.weight(1f).height(56.dp).testTag("open_codex_button")
                        )
                        ArknightsLobbyTile(
                            title = "外观",
                            subtitle = "12款塔皮肤",
                            accent = Color(0xFF52C77E),
                            icon = Icons.Rounded.Palette,
                            onClick = { onOpenHub(HubTab.SKINS) },
                            modifier = Modifier.weight(1f).height(56.dp).testTag("open_skins_button")
                        )
                        ArknightsLobbyTile(
                            title = if (unclaimed > 0) "成就·$unclaimed" else "成就",
                            subtitle = if (unclaimed > 0) "可领奖励!" else "奖励总览",
                            accent = ImperialGoldBright,
                            icon = Icons.Rounded.EmojiEvents,
                            onClick = { onOpenHub(HubTab.ACHIEVEMENTS) },
                            badgeDot = unclaimed > 0,
                            modifier = Modifier.weight(1f).height(56.dp).testTag("open_ach_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LobbyResourceChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    tint: Color
) {
    Surface(
        color = Color(0xCC162422),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(14.dp))
            Text(value, color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1)
        }
    }
}

@Composable
private fun ArknightsLobbyTile(
    title: String,
    subtitle: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    badgeDot: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = Color(0xE01A2826),
        shape = RoundedCornerShape(5.dp),
        border = BorderStroke(1.dp, Color(0x55FFFFFF)),
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Sharp left accent bar (classic tactical module look)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accent)
            )
            if (badgeDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF4D4F))
                )
            }
            Row(
                modifier = Modifier.fillMaxSize().padding(start = 12.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                    Text(
                        subtitle,
                        color = Color(0xFFBFD3CE),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(icon, contentDescription = title, tint = accent.copy(alpha = 0.90f), modifier = Modifier.size(22.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BattleScreen(
    snapshot: GameSnapshot,
    engine: GameEngine,
    profile: PlayerProfileEntity,
    ui: UiControlState,
    equippedMap: Map<String, Map<Int, String>>,
    equippedSoulsForSelected: List<MitamaSoul>,
    onTileTap: (Int, Int) -> Unit,
    onSunTap: (Float, Float) -> Boolean = { _, _ -> false },
    onUsePlantFood: () -> Unit = {},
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
    onToggleBgm: () -> Unit = {},
    onToggleSfx: () -> Unit = {},
    onPlayClick: () -> Unit = {},
    onChooseRelic: (RoguelikeRelic) -> Unit,
    onToggleRelicSheet: (Boolean) -> Unit,
    onToggleCodexSheet: (Boolean) -> Unit,
    onOpenHub: (HubTab) -> Unit,
    onRestart: () -> Unit,
    onExitToTitle: () -> Unit,
    onDismissStoryIntro: () -> Unit = {},
    onConfirmBuild: () -> Unit = {},
    onClearPlacement: () -> Unit = {}
) {
    var resetSignal by remember { mutableIntStateOf(0) }
    var inspectBuildType by remember { androidx.compose.runtime.mutableStateOf<TowerType?>(null) }
    var inspectPlacedTower by remember { androidx.compose.runtime.mutableStateOf<TowerInstance?>(null) }
    val haptic = LocalHapticFeedback.current
    val selectedTower = snapshot.towers.firstOrNull { it.id == ui.selectedTowerId }

    BackHandler { onExitToTitle() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF183629))
    ) {
        // 1. Ultra-slim single-row Top HUD Bar (everything in ONE horizontal bar!)
        Surface(
            color = Color(0xFF163326),
            border = BorderStroke(0.dp, Color.Transparent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    .height(48.dp)
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Wave & scaling badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        color = Color(0xFF235941),
                        shape = RoundedCornerShape(7.dp),
                        border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.7f))
                    ) {
                        Text(
                            "第${snapshot.wave}波",
                            color = ImperialGoldBright,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        "×${String.format("%.1f", snapshot.monsterHpMultPreview)} 甲${BalanceFormulas.formatCompact(snapshot.monsterArmorPreview)} 词${snapshot.unlockedAffixCount}/22",
                        color = Color(0xFFCDE8D4),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }

                // Core Resources
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudBadge(Icons.Rounded.Favorite, "${snapshot.coreHp}", Color(0xFFFF6B6B))
                    HudBadge(Icons.Rounded.MonetizationOn, BalanceFormulas.formatInt(snapshot.gold), ImperialGoldBright)
                    HudBadge(Icons.Rounded.Bolt, "${snapshot.plantFood}", Color(0xFF4ADE80))
                    HudBadge(Icons.Rounded.Shield, "${snapshot.lawnmowersLeft}", Color(0xFFFF9F1C))
                    HudBadge(Icons.Rounded.AutoAwesome, "${profile.soulEssence}", Color(0xFFE0B8FF))
                }

                Spacer(Modifier.weight(1f))

                // Quick actions + Speed + Pause + Exit (scrollable on narrow screens)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (snapshot.relics.isNotEmpty()) {
                        SmallActionPill(
                            label = "祝福${snapshot.relics.sumOf { it.stacks }}",
                            color = Color(0xFF7B4EC4),
                            onClick = { onToggleRelicSheet(true) },
                            testTag = "relics_pill"
                        )
                    }
                    SmallActionPill(
                        label = "扭蛋",
                        color = Color(0xFFFF7F2A),
                        onClick = { onOpenHub(HubTab.GACHA) },
                        testTag = "battle_gacha_pill"
                    )
                    SmallActionPill(
                        label = "外观",
                        color = Color(0xFF1F9A8A),
                        onClick = { onOpenHub(HubTab.SKINS) },
                        testTag = "battle_skins_pill"
                    )
                    SmallActionPill(
                        label = "图鉴",
                        color = Color(0xFF2B7BC0),
                        onClick = { onToggleCodexSheet(true) },
                        testTag = "codex_pill"
                    )
                    SmallActionPill(
                        label = "视角",
                        color = Color(0xFF2B5943),
                        onClick = { resetSignal++ },
                        testTag = "reset_zoom_pill"
                    )
                    SmallActionPill(
                        label = "${snapshot.speedMultiplier}x",
                        color = if (snapshot.speedMultiplier > 1) Vermilion else Color(0xFF2B5943),
                        onClick = onCycleSpeed,
                        testTag = "speed_toggle_button"
                    )
                    IconButton(
                        onClick = onToggleBgm,
                        modifier = Modifier.size(48.dp).testTag("bgm_toggle_button")
                    ) {
                        Icon(
                            if (ui.bgmEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = "背景音乐",
                            tint = if (ui.bgmEnabled) Color(0xFF7CF0A8) else Color(0xFF8FA39E),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleSfx,
                        modifier = Modifier.size(48.dp).testTag("sfx_toggle_button")
                    ) {
                        Icon(
                            if (ui.sfxEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "音效",
                            tint = if (ui.sfxEnabled) ImperialGoldBright else Color(0xFF8FA39E),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier.size(48.dp).testTag("pause_button")
                    ) {
                        Icon(
                            if (snapshot.status == GameStatus.PAUSED) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = "暂停或继续",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    SmallActionPill(
                        label = "退出",
                        color = Color(0xFFC94A38),
                        onClick = onExitToTitle,
                        testTag = "exit_battle_pill"
                    )
                }
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ImperialGold.copy(alpha = 0.45f)))

        // 2. Unobstructed Center Playfield Viewport (takes ~73% of landscape screen!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF2B4A23))
        ) {
            GameMapCanvas(
                snapshot = snapshot,
                engine = engine,
                selectedTowerId = ui.selectedTowerId,
                selectedBuildType = if (selectedTower == null) ui.selectedBuildType else null,
                pendingBuildTile = if (selectedTower == null) ui.pendingBuildTile else null,
                equippedMap = equippedMap,
                activeSkin = profile.activeSkin(),
                resetSignal = resetSignal,
                onTileTap = onTileTap,
                onSunTap = onSunTap,
                onTileLongPress = { gx, gy ->
                    val tower = snapshot.towers.firstOrNull { it.gx == gx && it.gy == gy }
                    if (tower != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        inspectPlacedTower = tower
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Compact Boss HP & Exclusive Skill Bar pinned on Top-Left (below minimap)
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp, top = 48.dp)
                    .widthIn(max = 216.dp),
                horizontalAlignment = Alignment.Start
            ) {
                AnimatedVisibility(visible = snapshot.activeBoss != null) {
                    snapshot.activeBoss?.let { bossMonster ->
                        BossHudBar(bossMonster)
                    }
                }
                AnimatedVisibility(
                    visible = snapshot.bossSkillBanner != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        color = Color(0xE88C2018),
                        shape = RoundedCornerShape(7.dp),
                        border = BorderStroke(1.dp, ImperialGoldBright),
                        modifier = Modifier.padding(top = 3.dp)
                    ) {
                        Text(
                            text = snapshot.bossSkillBanner.orEmpty(),
                            color = Color(0xFFFFF8E8),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 3.dp, horizontal = 7.dp)
                        )
                    }
                }
            }

            // Compact Left-Side Build Prompt Pill (tiny footprint, never blocks center!)
            val showPlacementBar = selectedTower == null && (ui.selectedBuildType != null || ui.pendingBuildTile != null)
            androidx.compose.animation.AnimatedVisibility(
                visible = showPlacementBar && !ui.showStoryIntro,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 10.dp, bottom = 6.dp)
            ) {
                val buildType = ui.selectedBuildType
                val hasTile = ui.pendingBuildTile != null
                val affordable = buildType != null && snapshot.gold >= buildType.cost
                val accent = buildType?.let { Color(it.accentHex) } ?: Color(0xFFFFE066)
                Surface(
                    color = Color(0xE612261F),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, if (buildType != null && !affordable) Color(0xFFFF6B6B) else accent),
                    modifier = Modifier.widthIn(max = 228.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (buildType != null) {
                            TowerArtBadge(type = buildType, size = 22.dp)
                        }
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(
                                text = when {
                                    buildType != null && !affordable -> "${buildType.displayName} 差${buildType.cost - snapshot.gold}金"
                                    buildType != null -> "建造·${buildType.displayName}(${buildType.cost}金)"
                                    else -> "点下方炮塔建造"
                                },
                                color = if (buildType != null && !affordable) Color(0xFFFFB0A8) else Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (buildType != null && hasTile && affordable) {
                                Text(
                                    text = "点绿格即可放塔",
                                    color = Color(0xFFD6EEDD),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    maxLines = 1
                                )
                            }
                        }
                        if (buildType != null) {
                            IconButton(
                                onClick = { inspectBuildType = buildType },
                                modifier = Modifier.testTag("placement_info_button")
                            ) {
                                Icon(
                                    Icons.Rounded.Info,
                                    contentDescription = "详情",
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onClearPlacement,
                            modifier = Modifier.testTag("cancel_placement_button")
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "取消",
                                tint = Color(0xFFD6EEDD),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Dismissible Non-blocking Story Intro Card on fresh battle start
            androidx.compose.animation.AnimatedVisibility(
                visible = ui.showStoryIntro && snapshot.status == GameStatus.PREPARING,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                val chapter = StoryCatalog.forMap(snapshot.map.id)
                val accent = Color(chapter.accentHex)
                val tier10 = chapter.rewardTiers.firstOrNull()
                Surface(
                    color = Color(0xEE13241E),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.6.dp, accent),
                    modifier = Modifier.widthIn(max = 560.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(54.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(accent)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    chapter.title,
                                    color = accent,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black)
                                )
                                Surface(color = accent.copy(alpha = 0.22f), shape = RoundedCornerShape(4.dp)) {
                                    Text(
                                        "${snapshot.map.spawnPoints.size}口出怪",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                chapter.introLine,
                                color = Color(0xFFF3EBDD),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            if (tier10 != null) {
                                Text(
                                    "目标：撑过${tier10.targetWave}波领 ${tier10.rewardDiamonds}钻石+${tier10.rewardEssence}星尘${tier10.rewardChipRarity?.let { "+${it.label}芯片" }.orEmpty()}",
                                    color = ImperialGoldBright,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = {
                                    onDismissStoryIntro()
                                    onStartNextWave()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Jade, contentColor = Color.White),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(48.dp).testTag("story_intro_start_button")
                            ) {
                                Text("直接出怪", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
                            OutlinedButton(
                                onClick = onDismissStoryIntro,
                                border = BorderStroke(1.dp, Color(0x88FFFFFF)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(48.dp).testTag("story_intro_dismiss_button")
                            ) {
                                Text("知道了", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Roguelike 3-Choose-1 Relic Dialog (every 5 waves)
            if (snapshot.status == GameStatus.RELIC_PICK && snapshot.pendingRelicChoices.isNotEmpty()) {
                RelicChoiceDialog(
                    wave = snapshot.wave - 1,
                    choices = snapshot.pendingRelicChoices,
                    onPick = onChooseRelic
                )
            }

            // Game Over Dialog
            if (snapshot.status == GameStatus.GAME_OVER) {
                GameOverDialog(
                    snapshot = snapshot,
                    onRestart = onRestart,
                    onOpenShrine = { onOpenShrineForTower("") },
                    onExit = onExitToTitle
                )
            }
        }

        // 3. Ultra-slim single-row Bottom Dock (~60dp!)
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ImperialGold.copy(alpha = 0.45f)))
        Surface(
            color = Color(0xFF163326),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
            ) {
                if (selectedTower != null) {
                    TowerInspectorCard(
                        tower = selectedTower,
                        engine = engine,
                        equippedSouls = equippedSoulsForSelected,
                        gold = snapshot.gold,
                        plantFood = snapshot.plantFood,
                        onUpgrade = onUpgradeTower,
                        onUsePlantFood = onUsePlantFood,
                        onSell = onSellTower,
                        onCycleTarget = onCycleTarget,
                        onOpenShrine = { onOpenShrineForTower(selectedTower.id) },
                        onAutoEquip = { onAutoEquipTower(selectedTower.id) },
                        onClose = onClearPlacement
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                    // Compact Category Selector Pills
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TowerCategory.entries.forEach { cat ->
                            val active = ui.selectedCategory == cat
                            Surface(
                                onClick = { onSelectCategory(cat) },
                                color = if (active) Vermilion else Color(0xFF204635),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, if (active) ImperialGoldBright else Color(0x449AC9A6)),
                                modifier = Modifier.height(48.dp).testTag("cat_${cat.name}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 9.dp)
                                ) {
                                    Text(
                                        text = cat.label,
                                        color = if (active) Color.White else Color(0xFFD6EEDD),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Divider
                    Box(modifier = Modifier.width(1.dp).height(34.dp).background(Color(0x449AC9A6)))

                    // Compact Horizontal Tower Cards
                    val towersInCat = remember(ui.selectedCategory) {
                        TowerType.entries.filter { it.category == ui.selectedCategory }
                    }
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(towersInCat, key = { it.id }) { type ->
                            val selected = ui.selectedBuildType == type
                            val affordable = snapshot.gold >= type.cost
                            Surface(
                                color = when {
                                    selected -> Color(0xFF2F6B4E)
                                    affordable -> Color(0xFF204635)
                                    else -> Color(0xFF1A3A2B)
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    if (selected) 2.dp else 1.dp,
                                    when {
                                        selected -> ImperialGoldBright
                                        affordable -> Color(type.accentHex).copy(alpha = 0.85f)
                                        else -> Color(0x33FFFFFF)
                                    }
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .combinedClickable(
                                        onClick = { onSelectBuildType(if (selected) null else type) },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            inspectBuildType = type
                                        }
                                    )
                                    .testTag("tower_build_${type.name}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    TowerArtBadge(type = type, size = 32.dp)
                                    Column(verticalArrangement = Arrangement.Center) {
                                        Text(
                                            type.displayName,
                                            color = if (affordable) Color.White else Color(0xFF8FB39B),
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                        Text(
                                            "${type.cost}金",
                                            color = if (affordable) ImperialGoldBright else Color(0xFFFF9B85),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Pinned Right Next Wave CTA / Wave Counter
                    if (snapshot.status == GameStatus.PREPARING) {
                        Button(
                            onClick = onStartNextWave,
                            colors = ButtonDefaults.buttonColors(containerColor = Jade, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(48.dp).testTag("next_wave_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(
                                if (snapshot.wave % 10 == 0) "迎战首领" else "出怪",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    } else {
                        Surface(
                            color = Color(0xFF204635),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0x559AC9A6)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("余 ${snapshot.monsters.size + snapshot.remainingToSpawn} 怪", color = Color.White, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                Text("下王W${snapshot.nextBossWave}", color = ImperialGoldBright, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

        // Long-press Tower Detail Dialog (Build Bar Preview)
        inspectBuildType?.let { type ->
            TowerDetailPopupDialog(
                type = type,
                placedTower = null,
                engine = engine,
                onSelectToBuild = {
                    onSelectBuildType(type)
                    inspectBuildType = null
                },
                onDismiss = { inspectBuildType = null }
            )
        }

        // Long-press Tower Detail Dialog (Live Upgraded Tower on Map)
        inspectPlacedTower?.let { tower ->
            val fresh = snapshot.towers.firstOrNull { it.id == tower.id } ?: tower
            TowerDetailPopupDialog(
                type = fresh.type,
                placedTower = fresh,
                engine = engine,
                onSelectToBuild = null,
                onDismiss = { inspectPlacedTower = null }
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
        color = color.copy(alpha = 0.94f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color(0x55FFFFFF)),
        modifier = Modifier.minimumInteractiveComponentSize().testTag(testTag)
    ) {
        Text(
            label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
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
        color = Color(0xE82B1517),
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.2.dp, Color(info.accentHex)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    info.displayName,
                    color = Color(info.accentHex),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                    maxLines = 1
                )
                Text(
                    "${BalanceFormulas.formatCompact(boss.hp)}/${BalanceFormulas.formatCompact(boss.maxHp)}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF3A1D1B))
                    .border(1.dp, Color(0xFF1F0E0D), RoundedCornerShape(50))
            ) {
                if (hpFrac > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(hpFrac)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFFFF3E55), Color(0xFFFF7F2A)))
                            )
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "【${info.skillName}】${String.format("%.1f", boss.skillCooldown.coerceAtLeast(0f))}s",
                    color = Color(0xFFFFE066),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                    maxLines = 1
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    boss.affixes.take(2).forEach { af ->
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 3.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF2B1B22))
                    .border(0.8.dp, Color(0x66FFFFFF), RoundedCornerShape(50))
            ) {
                if (cdFrac > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(cdFrac)
                            .background(Brush.horizontalGradient(listOf(Color(info.ringHex), Color(0xFFFFF3B0))))
                    )
                }
            }
        }
    }
}

@Composable
private fun TowerInspectorCard(
    tower: TowerInstance,
    engine: GameEngine,
    equippedSouls: List<MitamaSoul>,
    gold: Int,
    plantFood: Int,
    onUpgrade: () -> Unit,
    onUsePlantFood: () -> Unit,
    onSell: () -> Unit,
    onCycleTarget: () -> Unit,
    onOpenShrine: () -> Unit,
    onAutoEquip: () -> Unit,
    onClose: () -> Unit
) {
    val stats = engine.computeTowerStats(tower)
    val upCost = engine.getUpgradeCost(tower)
    val canUpgrade = gold >= upCost

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Tower Live Vector Icon
        TowerArtBadge(type = tower.type, size = 36.dp)

        Column(modifier = Modifier.widthIn(min = 136.dp, max = 210.dp), verticalArrangement = Arrangement.Center) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tower.type.displayName, color = Color.White, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Surface(color = ImperialGold, shape = RoundedCornerShape(5.dp)) {
                    Text("Lv.${tower.level}", color = InkDark, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                }
                if (tower.overdriveTimer > 0f) {
                    Surface(color = Color(0xFF22C55E), shape = RoundedCornerShape(5.dp)) {
                        Text("狂暴${String.format("%.1f", tower.overdriveTimer)}s", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                    }
                }
                if (stats.stackedAuraSources > 0) {
                    Surface(color = Jade, shape = RoundedCornerShape(5.dp)) {
                        Text("环×${stats.stackedAuraSources}", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                    }
                }
                if (tower.sealTimer > 0f) {
                    Surface(color = Color(0xFF90E0EF), shape = RoundedCornerShape(5.dp)) {
                        Text("封${String.format("%.1f", tower.sealTimer)}s", color = InkDark, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                    }
                }
                stats.activeFourSet?.let { s ->
                    Surface(color = Color(s.colorHex), shape = RoundedCornerShape(5.dp)) {
                        Text("4${s.displayName}", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                    }
                }
            }
            Text(
                buildString {
                    append("攻${BalanceFormulas.formatCompact(stats.damage)} 速${String.format("%.2f", stats.attackRate)} 暴${(stats.critRate * 100).toInt()}% 破${(stats.pierce * 100).toInt()}%")
                    if (tower.type.emitsAura) {
                        append(" · 光环")
                        if (stats.emitAtkBonus > 0f) append("+攻${(stats.emitAtkBonus * 100).toInt()}%")
                        if (stats.emitSpdBonus > 0f) append("+速${(stats.emitSpdBonus * 100).toInt()}%")
                        if (stats.emitCritRateBonus > 0f) append("+暴${(stats.emitCritRateBonus * 100).toInt()}%")
                        if (stats.emitRangeBonus > 0f) append("+程${(stats.emitRangeBonus * 100).toInt()}%")
                    }
                },
                color = Color(0xFFCDE8D4),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Single-Row Action Buttons (horizontally scrollable on narrow screens)
        Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.End)
        ) {
            Button(
                onClick = onUsePlantFood,
                enabled = plantFood > 0 && tower.overdriveTimer <= 0f,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF16A34A),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF214232),
                    disabledContentColor = Color(0xFF7CA38D)
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp),
                modifier = Modifier.height(48.dp).testTag("plant_food_button")
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(2.dp))
                Text(
                    if (tower.overdriveTimer > 0f) "狂暴中" else "能量豆($plantFood)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }
            Button(
                onClick = onUpgrade,
                enabled = canUpgrade,
                colors = ButtonDefaults.buttonColors(containerColor = ImperialGold, contentColor = InkDark),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier.height(48.dp).testTag("upgrade_tower_button")
            ) {
                Icon(Icons.Rounded.Upgrade, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(2.dp))
                Text("升级 ${BalanceFormulas.formatInt(upCost)}金", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
            OutlinedButton(
                onClick = onOpenShrine,
                border = BorderStroke(1.dp, Color(0xFFE0B8FF)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEED8FF)),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier.height(48.dp).testTag("tower_mitama_button")
            ) {
                Text("芯片 ${equippedSouls.size}/6", style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            OutlinedButton(
                onClick = onAutoEquip,
                border = BorderStroke(1.dp, Color(0xFF7CF0A8)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF7CF0A8)),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier.height(48.dp).testTag("auto_equip_button")
            ) {
                Text("快装", style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            OutlinedButton(
                onClick = onCycleTarget,
                border = BorderStroke(1.dp, Color(0xFFD6EEDD)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier.height(48.dp).testTag("target_mode_button")
            ) {
                Text(tower.targetMode.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            IconButton(
                onClick = onSell,
                modifier = Modifier.size(48.dp).testTag("sell_tower_button")
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = "出售", tint = Color(0xFFFF7B72), modifier = Modifier.size(20.dp))
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(48.dp).testTag("close_inspector_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "收起", tint = Color(0xFFD6EEDD), modifier = Modifier.size(20.dp))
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
                Text("击败怪兽：${snapshot.kills} · 获得芯片：${snapshot.droppedSoulsThisRun} 件", color = Color(0xFFD6EEDD), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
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
                        Text("强化芯片", color = Color(0xFFE0B8FF))
                    }
                    OutlinedButton(onClick = onExit, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("返回主页", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun TowerDetailPopupDialog(
    type: TowerType,
    placedTower: TowerInstance?,
    engine: GameEngine,
    onSelectToBuild: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val guide = TowerGuideCatalog.forType(type)
    val liveStats = placedTower?.let { engine.computeTowerStats(it) }
    val dmg = liveStats?.damage ?: type.baseDamage
    val spd = liveStats?.attackRate ?: type.attackRate
    val rng = liveStats?.rangeTiles ?: type.rangeTiles
    val crit = liveStats?.critRate ?: 0.05f
    val critDmg = liveStats?.critDmg ?: 1.5f
    val pierce = liveStats?.pierce ?: type.basePierce
    val dps = dmg * spd * type.multiTargets.coerceAtLeast(1)
    val accent = Color(type.accentHex)

    val upgradeCost = placedTower?.let { engine.getUpgradeCost(it) }
    val sellRefund = placedTower?.let { (it.totalInvestedGold * 0.75f).toInt() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ShrineNightSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, accent),
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .widthIn(max = 580.dp)
                .testTag("tower_detail_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Header: Big Turret Preview + Name + Plain Role Tag + Cost
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TowerArtBadge(type = type, size = 54.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(type.displayName, color = Color.White, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black))
                            Surface(color = accent.copy(alpha = 0.24f), shape = RoundedCornerShape(5.dp), border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))) {
                                Text(
                                    guide.roleTag,
                                    color = accent,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Surface(color = Color(type.colorHex), shape = RoundedCornerShape(5.dp)) {
                                Text(
                                    type.category.label,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (placedTower != null) {
                                Surface(color = ImperialGold, shape = RoundedCornerShape(5.dp)) {
                                    Text(
                                        "Lv.${placedTower.level}",
                                        color = InkDark,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            guide.plainSummary,
                            color = Color(0xFFF3EBDD),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                    Surface(
                        color = Color(0xFF183629),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, ImperialGoldBright)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("${type.cost}金", color = ImperialGoldBright, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black))
                            Text("建造价", color = Color(0xFFCDE8D4), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                        }
                    }
                }

                // 2. Plain-Language Placement Tip Box
                Surface(
                    color = Color(0xFF1B3A2D),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            "摆放技巧：${guide.placementTip}",
                            color = Color(0xFFFFE599),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        if (type.emitsAura) {
                            Text(
                                "辅助兼输出：既能正常打怪拆矿，还能叠加辐射周围炮塔的增益光环！",
                                color = Color(0xFFA8E6CF),
                                style = MaterialTheme.typography.labelSmall
                            )
                        } else {
                            Text(
                                "贴心机制：射程内没有怪兽时，会自动攻击周围金矿与宝箱帮你赚钱！",
                                color = Color(0xFFA8E6CF),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                // 3. Visual 5-Segment Ability Bars + Exact Stat Chips side-by-side!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Left: Intuitive 5-bar rating chart
                    Surface(
                        color = Color(0xFF152522),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0x339AC9A6)),
                        modifier = Modifier.weight(0.95f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AbilityStarBar("伤害", guide.dmgStars, Color(0xFFFFB085))
                            AbilityStarBar("射程", guide.rangeStars, Color(0xFF78E3F2))
                            AbilityStarBar("攻速", guide.speedStars, Color(0xFF7CF0A8))
                            AbilityStarBar(guide.utilityLabel, guide.utilityStars, accent)
                        }
                    }

                    // Right: Exact Numbers Grid (never squished!)
                    Column(
                        modifier = Modifier.weight(1.25f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatMiniChip("单发伤害", BalanceFormulas.formatCompact(dmg), ImperialGoldBright, Modifier.weight(1f))
                            StatMiniChip("每秒秒伤", BalanceFormulas.formatCompact(dps), Color(0xFFFFB085), Modifier.weight(1f))
                            StatMiniChip("射程", "${String.format("%.1f", rng)}格", Color(0xFF78E3F2), Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatMiniChip("攻速", "${String.format("%.2f", spd)}次/秒", Color(0xFF7CF0A8), Modifier.weight(1f))
                            StatMiniChip("暴击", "${(crit * 100).toInt()}% (${(critDmg * 100).toInt()}%伤)", Color(0xFFFF8FAB), Modifier.weight(1f))
                            StatMiniChip("无视护甲", "${(pierce * 100).toInt()}%", Color(0xFFE0B8FF), Modifier.weight(1f))
                        }
                    }
                }

                // 4. Plain-Language Special Effect & Radiated Aura Pills
                val tags = buildList {
                    val eAtk = liveStats?.emitAtkBonus ?: type.auraAtkBonus
                    val eSpd = liveStats?.emitSpdBonus ?: type.auraSpdBonus
                    val eCRate = liveStats?.emitCritRateBonus ?: type.auraCritRateBonus
                    val eCDmg = liveStats?.emitCritDmgBonus ?: type.auraCritDmgBonus
                    val ePierce = liveStats?.emitPierceBonus ?: type.auraPierceBonus
                    val eRange = liveStats?.emitRangeBonus ?: type.auraRangeBonus
                    if (eAtk > 0f) add("光环增益：周围攻击 +${(eAtk * 100).toInt()}%")
                    if (eSpd > 0f) add("光环增益：周围攻速 +${(eSpd * 100).toInt()}%")
                    if (eCRate > 0f) add("光环增益：周围暴击 +${(eCRate * 100).toInt()}%")
                    if (eCDmg > 0f) add("光环增益：周围暴伤 +${(eCDmg * 100).toInt()}%")
                    if (ePierce > 0f) add("光环增益：周围破甲 +${(ePierce * 100).toInt()}%")
                    if (eRange > 0f) add("光环增益：周围射程 +${(eRange * 100).toInt()}%")
                    if (type.splashRadiusTiles > 0f) add("爆炸范围：周围 ${String.format("%.1f", type.splashRadiusTiles)} 格")
                    if (type.chainCount > 0) add("闪电弹射：最多 ${type.chainCount} 个怪兽")
                    if (type.multiTargets > 1) add("同时射击：一次 ${type.multiTargets} 发追踪箭")
                    if (type.slowPercent > 0f) add("减速：怪兽走速 -${(type.slowPercent * 100).toInt()}%（${type.slowDuration}秒）")
                    if (type.freezeChance > 0f) add("冰冻：${(type.freezeChance * 100).toInt()}% 几率原地冻住")
                    if (type.burnDpsRatio > 0f) add("灼烧：每秒额外掉 ${(type.burnDpsRatio * 100).toInt()}% 攻击力血")
                    if (type.poisonDpsRatio > 0f) add("剧毒：每秒额外掉 ${(type.poisonDpsRatio * 100).toInt()}% 攻击力血")
                    if (type.armorShredRatio > 0f) add("碎甲：削弱目标 ${(type.armorShredRatio * 100).toInt()}% 护甲")
                    if (type.stunChance > 0f) add("眩晕：${(type.stunChance * 100).toInt()}% 几率晕住 ${type.stunDuration}秒")
                    if (type.goldPerHit > 0) add("打钱：每命中一次额外 +${type.goldPerHit} 金币")
                    if (type.isTrueDamage) add("真实伤害：大部分护甲直接无效")
                    if (type.isHoming) add("必中追踪：怪兽跑再快也躲不开")
                    if (type.isLaser) add("激光升温：一直打同一只怪伤害越来越高")
                    if (type.isPulse) add("全周攻击：同时清周围怪兽和金矿")
                    if (liveStats != null && liveStats.stackedAuraSources > 0) add("当前已吃 ${liveStats.stackedAuraSources} 个光环加成")
                }
                if (tags.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        tags.forEach { t ->
                            Surface(
                                color = Color(0xFF183629),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    t,
                                    color = accent,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // 5. Upgrade & Refund Info Bar when inspecting a live tower on the map
                if (placedTower != null && upgradeCost != null && sellRefund != null) {
                    val estNextDmg = dmg * 1.42
                    Surface(
                        color = Color(0xFF283A26),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ImperialGoldBright.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (type.emitsAura) {
                                    "Lv.${placedTower.level} → Lv.${placedTower.level + 1}：攻击约 ${BalanceFormulas.formatCompact(dmg)} → ${BalanceFormulas.formatCompact(estNextDmg)} 且光环增强"
                                } else {
                                    "Lv.${placedTower.level} → Lv.${placedTower.level + 1}：攻击约 ${BalanceFormulas.formatCompact(dmg)} → ${BalanceFormulas.formatCompact(estNextDmg)}"
                                },
                                color = Color(0xFFFFE599),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                "升级 ${BalanceFormulas.formatInt(upgradeCost)}金 · 卖塔返 ${BalanceFormulas.formatInt(sellRefund)}金",
                                color = Color(0xFFCDE8D4),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                // 6. Actions
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, Color(0xFF9AC9A6)),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(if (onSelectToBuild != null) "返回" else "知道了", color = Color.White)
                    }
                    if (onSelectToBuild != null) {
                        Button(
                            onClick = onSelectToBuild,
                            colors = ButtonDefaults.buttonColors(containerColor = Vermilion, contentColor = Color.White),
                            modifier = Modifier.weight(1.3f).height(48.dp)
                        ) {
                            Text("选它建造 (${type.cost}金)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AbilityStarBar(label: String, level: Int, color: Color) {
    val clamped = level.coerceIn(1, 5)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            label,
            color = Color(0xFFCDE8D4),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.width(34.dp)
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            repeat(5) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (idx < clamped) color else Color(0xFF283E36))
                )
            }
        }
    }
}

@Composable
private fun StatMiniChip(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        color = Color(0xFF1A2826),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0x449AC9A6)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = valueColor, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1)
            Text(label, color = Color(0xFFA8CEB4), style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

@Composable
internal fun TowerArtBadge(type: TowerType, size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    val tint = Color(type.accentHex)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.30f))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFFFFF), Color(0xFFFFF5DE), tint.copy(alpha = 0.22f))
                )
            )
            .border(1.2.dp, tint.copy(alpha = 0.72f), RoundedCornerShape(size * 0.30f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.06f)) {
            drawTowerTurretArt(
                cx = this.size.width * 0.5f,
                cy = this.size.height * 0.5f,
                s = this.size.minDimension,
                type = type
            )
        }
    }
}

