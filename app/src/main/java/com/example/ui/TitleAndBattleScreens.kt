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
                    // Current Map Selector Strip (crystal clear switching!)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MapDefinitions.ALL_MAPS.forEach { mapDef ->
                            val active = mapDef.id == selectedMap.id
                            Surface(
                                onClick = { onSelectMap(mapDef.id) },
                                color = if (active) Color(0xF0FFFFFF) else Color(0xAA162422),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(
                                    if (active) 2.dp else 1.dp,
                                    if (active) Vermilion else Color(0x55FFFFFF)
                                ),
                                modifier = Modifier.testTag("map_card_${mapDef.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (active) {
                                        Box(modifier = Modifier.size(6.dp).background(Vermilion))
                                    }
                                    Text(
                                        mapDef.name,
                                        color = if (active) Color(0xFF182422) else Color.White,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
                                    )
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

                    // Middle Row: 2 Big Feature Tiles (芯片工坊 / 幸运扭蛋)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArknightsLobbyTile(
                            title = "芯片工坊",
                            subtitle = "强化 / 搭配套装 ($soulCount)",
                            accent = Color(0xFF9B5DE5),
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = onOpenShrine,
                            modifier = Modifier.weight(1f).height(64.dp).testTag("open_shrine_button")
                        )
                        ArknightsLobbyTile(
                            title = "幸运扭蛋",
                            subtitle = "抽芯片 / 祝福 / 外观",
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
    onExitToTitle: () -> Unit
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
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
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
                    .height(48.dp)
                    .padding(horizontal = 8.dp),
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
                        "×${String.format("%.1f", snapshot.monsterHpMultPreview)} 甲${BalanceFormulas.formatCompact(snapshot.monsterArmorPreview)} 词${snapshot.unlockedAffixCount}/20",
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
                equippedMap = equippedMap,
                activeSkin = profile.activeSkin(),
                resetSignal = resetSignal,
                onTileTap = onTileTap,
                onTileLongPress = { gx, gy ->
                    val tower = snapshot.towers.firstOrNull { it.gx == gx && it.gy == gy }
                    if (tower != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        inspectPlacedTower = tower
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Live Boss HP & Exclusive Skill Bar (compact floating top-center)
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(0.58f)
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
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
                        color = Color(0xEE8C2018),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.2.dp, ImperialGoldBright),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = snapshot.bossSkillBanner.orEmpty(),
                            color = Color(0xFFFFF8E8),
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 10.dp)
                        )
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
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
                    val towersInCat = TowerType.entries.filter { it.category == ui.selectedCategory }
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF3A1D1B))
                    .border(1.5.dp, Color(0xFF1F0E0D), RoundedCornerShape(50))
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
                    ) {
                        // Top glossy highlight strip
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.38f)
                                .padding(horizontal = 3.dp, vertical = 1.dp)
                                .background(Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                        )
                    }
                }
                // 4-segment notches
                Row(modifier = Modifier.fillMaxSize()) {
                    repeat(3) {
                        Spacer(Modifier.weight(1f))
                        Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color(0xAA26100E)))
                    }
                    Spacer(Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "技能【${info.skillName}】${String.format("%.1f", boss.skillCooldown.coerceAtLeast(0f))}s",
                    color = Color(0xFFFFE066),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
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
                if (tower.type.category == TowerCategory.AURA) {
                    "攻+${(stats.auraAtkBonus * 100).toInt()}% 速+${(stats.auraSpdBonus * 100).toInt()}% 暴+${(stats.auraCritRateBonus * 100).toInt()}%"
                } else {
                    "攻${BalanceFormulas.formatCompact(stats.damage)} 速${String.format("%.2f", stats.attackRate)} 暴${(stats.critRate * 100).toInt()}% 破${(stats.pierce * 100).toInt()}%"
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
    val liveStats = placedTower?.let { engine.computeTowerStats(it) }
    val dmg = liveStats?.damage ?: type.baseDamage
    val spd = liveStats?.attackRate ?: type.attackRate
    val rng = liveStats?.rangeTiles ?: type.rangeTiles
    val crit = liveStats?.critRate ?: 0.05f
    val critDmg = liveStats?.critDmg ?: 1.5f
    val pierce = liveStats?.pierce ?: type.basePierce
    val dps = if (type.category == TowerCategory.AURA) 0.0 else dmg * spd * type.multiTargets.coerceAtLeast(1)

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ShrineNightSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, Color(type.accentHex)),
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .widthIn(max = 520.dp)
                .testTag("tower_detail_dialog")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TowerArtBadge(type = type, size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(type.displayName, color = Color.White, style = MaterialTheme.typography.titleLarge)
                            Surface(color = Color(type.colorHex), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    type.category.label,
                                    color = Color(type.accentHex),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (placedTower != null) {
                                Surface(color = ImperialGold, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        "Lv.${placedTower.level}",
                                        color = InkDark,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            type.desc,
                            color = Color(0xFFD6EEDD),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Surface(color = Color(0xFF183629), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, ImperialGoldBright)) {
                        Text(
                            "${type.cost}金",
                            color = ImperialGoldBright,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Crisp Stat Grid
                if (type.category == TowerCategory.AURA) {
                    val atk = liveStats?.auraAtkBonus ?: type.auraAtkBonus
                    val spdB = liveStats?.auraSpdBonus ?: type.auraSpdBonus
                    val cRate = liveStats?.auraCritRateBonus ?: type.auraCritRateBonus
                    val cDmg = liveStats?.auraCritDmgBonus ?: type.auraCritDmgBonus
                    val pB = liveStats?.auraPierceBonus ?: type.auraPierceBonus
                    val rB = liveStats?.auraRangeBonus ?: type.auraRangeBonus
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatMiniChip("光环射程", "${String.format("%.1f", rng)}格", Color(0xFF78E3F2), Modifier.weight(1f))
                        if (atk > 0f) StatMiniChip("攻击加成", "+${(atk * 100).toInt()}%", ImperialGoldBright, Modifier.weight(1f))
                        if (spdB > 0f) StatMiniChip("攻速加成", "+${(spdB * 100).toInt()}%", Color(0xFF7CF0A8), Modifier.weight(1f))
                        if (cRate > 0f) StatMiniChip("暴击加成", "+${(cRate * 100).toInt()}%", Color(0xFFFFB085), Modifier.weight(1f))
                        if (cDmg > 0f) StatMiniChip("暴伤加成", "+${(cDmg * 100).toInt()}%", Color(0xFFFF8FAB), Modifier.weight(1f))
                        if (pB > 0f) StatMiniChip("破甲加成", "+${(pB * 100).toInt()}%", Color(0xFFE0B8FF), Modifier.weight(1f))
                        if (rB > 0f) StatMiniChip("射程加成", "+${(rB * 100).toInt()}%", Color(0xFFFFF0A5), Modifier.weight(1f))
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatMiniChip("攻击力", BalanceFormulas.formatCompact(dmg), ImperialGoldBright, Modifier.weight(1f))
                        StatMiniChip("攻速", "${String.format("%.2f", spd)}/秒", Color(0xFF7CF0A8), Modifier.weight(1f))
                        StatMiniChip("射程", "${String.format("%.1f", rng)}格", Color(0xFF78E3F2), Modifier.weight(1f))
                        StatMiniChip("秒伤DPS", BalanceFormulas.formatCompact(dps), Color(0xFFFFB085), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatMiniChip("暴击率", "${(crit * 100).toInt()}%", Color(0xFFFF8FAB), Modifier.weight(1f))
                        StatMiniChip("暴击伤害", "${(critDmg * 100).toInt()}%", Color(0xFFFF8FAB), Modifier.weight(1f))
                        StatMiniChip("护甲穿透", "${(pierce * 100).toInt()}%", Color(0xFFE0B8FF), Modifier.weight(1f))
                        StatMiniChip(
                            if (type.splashRadiusTiles > 0f) "溅射范围" else if (type.chainCount > 0) "连锁目标" else if (type.multiTargets > 1) "同时射击" else "攻击类型",
                            when {
                                type.splashRadiusTiles > 0f -> "${String.format("%.1f", type.splashRadiusTiles)}格"
                                type.chainCount > 0 -> "${type.chainCount}个"
                                type.multiTargets > 1 -> "${type.multiTargets}发"
                                type.isTrueDamage -> "真伤"
                                type.isLaser -> "激光"
                                type.isHoming -> "追踪"
                                else -> "单体"
                            },
                            Color(0xFFFFF0A5),
                            Modifier.weight(1f)
                        )
                    }
                }

                // Special Effect Tags
                val tags = buildList {
                    if (type.slowPercent > 0f) add("减速${(type.slowPercent * 100).toInt()}% (${type.slowDuration}s)")
                    if (type.freezeChance > 0f) add("冰冻几率${(type.freezeChance * 100).toInt()}%")
                    if (type.burnDpsRatio > 0f) add("灼烧每秒${(type.burnDpsRatio * 100).toInt()}%攻")
                    if (type.poisonDpsRatio > 0f) add("剧毒每秒${(type.poisonDpsRatio * 100).toInt()}%攻")
                    if (type.armorShredRatio > 0f) add("碎甲${(type.armorShredRatio * 100).toInt()}%")
                    if (type.stunChance > 0f) add("眩晕${(type.stunChance * 100).toInt()}% (${type.stunDuration}s)")
                    if (type.goldPerHit > 0) add("每次命中+${type.goldPerHit}金")
                    if (type.isTrueDamage) add("无视护甲真伤")
                    if (type.isHoming) add("自动追踪必中")
                    if (type.isLaser) add("锁定持续增伤")
                    if (type.isPulse) add("全周范围脉冲")
                    if (liveStats != null && liveStats.stackedAuraSources > 0) add("已受光环×${liveStats.stackedAuraSources}")
                }
                if (tags.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        tags.forEach { t ->
                            Surface(
                                color = Color(0xFF183629),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, Color(type.accentHex).copy(alpha = 0.7f))
                            ) {
                                Text(
                                    t,
                                    color = Color(type.accentHex),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, Color(0xFF9AC9A6)),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("关闭", color = Color.White)
                    }
                    if (onSelectToBuild != null) {
                        Button(
                            onClick = onSelectToBuild,
                            colors = ButtonDefaults.buttonColors(containerColor = Vermilion, contentColor = Color.White),
                            modifier = Modifier.weight(1.3f).height(48.dp)
                        ) {
                            Text("选择建造 (${type.cost}金)")
                        }
                    }
                }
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
            Text(value, color = valueColor, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            Text(label, color = Color(0xFFA8CEB4), style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

@Composable
internal fun TowerArtBadge(type: TowerType, size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(Color(0xFFFFF6DE))
            .border(1.5.dp, CartoonOutline, RoundedCornerShape(size * 0.28f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.08f)) {
            drawTowerTurretArt(
                cx = this.size.width * 0.5f,
                cy = this.size.height * 0.5f,
                s = this.size.minDimension,
                type = type
            )
        }
    }
}

