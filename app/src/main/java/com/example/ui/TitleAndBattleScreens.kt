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
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlayerProfileEntity
import com.example.game.ActiveSynergy
import com.example.game.BalanceFormulas
import com.example.game.BossType
import com.example.game.DamageType
import com.example.game.DifficultyMode
import com.example.game.GameEngine
import com.example.game.GameSnapshot
import com.example.game.GameStatus
import com.example.game.MapDefinitions
import com.example.game.MitamaSet
import com.example.game.MitamaSoul
import com.example.game.Monster
import com.example.game.ObstacleKind
import com.example.game.RelicRarity
import com.example.game.RoguelikeRelic
import com.example.game.TerrainTileKind
import com.example.game.TowerCategory
import com.example.game.TowerEvolution
import com.example.game.TowerInstance
import com.example.game.TowerType
import com.example.game.UiControlState
import com.example.game.WaveEvent
import com.example.game.WaveFormation
import com.example.ui.theme.CarrotSkyTop
import com.example.ui.theme.ChocoInk
import com.example.ui.theme.ChocoMuted
import com.example.ui.theme.ChocoOutline
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamPanel
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.InkDark
import com.example.ui.theme.Jade
import com.example.ui.theme.JellyBlue
import com.example.ui.theme.JellyBlueDark
import com.example.ui.theme.JellyGreen
import com.example.ui.theme.JellyGreenDark
import com.example.ui.theme.JellyOrange
import com.example.ui.theme.JellyOrangeDark
import com.example.ui.theme.JellyPink
import com.example.ui.theme.JellyPinkDark
import com.example.ui.theme.JellyPurple
import com.example.ui.theme.JellyPurpleDark
import com.example.ui.theme.JellyRed
import com.example.ui.theme.JellyRedDark
import com.example.ui.theme.JellyYellow
import com.example.ui.theme.JellyYellowDark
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
    selectedDifficulty: DifficultyMode = DifficultyMode.STANDARD,
    onSelectDifficulty: (DifficultyMode) -> Unit = {},
    bgmEnabled: Boolean = true,
    sfxEnabled: Boolean = true,
    onToggleBgm: () -> Unit = {},
    onToggleSfx: () -> Unit = {},
    onPlayClick: () -> Unit = {},
    onSelectMap: (String) -> Unit,
    onStartGame: (String) -> Unit,
    onStartSurvival: () -> Unit = {},
    onOpenShrine: () -> Unit,
    onOpenHub: (HubTab) -> Unit,
    onOpenCodex: () -> Unit
) {
    val selectedMap = MapDefinitions.ALL_MAPS.firstOrNull { it.id == profile.selectedMapId }
        ?: MapDefinitions.SAKURA_GARDEN
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_carrot_lobby_1798361200780) else null
    val unclaimed = profile.unclaimedAchievementCount()
    val unclaimedStory = profile.unclaimedStoryRewardCount()
    val dupSkinCount = profile.totalDuplicateSkins()

    Box(modifier = Modifier.fillMaxSize().background(CarrotSkyTop)) {
        // Full-bleed bright sunny Carrot Fantasy 4 lobby hero illustration
        AsyncImage(
            model = R.drawable.img_carrot_lobby_1798361200780,
            contentDescription = "萝卜保卫战主场景",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Very light airy sky tint solely so white/cream title cards pop crisply
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0x00FFFFFF),
                        0.50f to Color(0x10FFFFFF),
                        0.72f to Color(0x28D4F5FF),
                        1f to Color(0x45B8EEFF)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Sunny Storybook Header + Rounded Cream Resource Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CreamPanel,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(2.2.dp, ChocoOutline),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(JellyOrange, JellyOrangeDark)))
                                .border(1.5.dp, ChocoOutline, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                        Text(
                            "萝卜保卫战",
                            color = ChocoInk,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                        )
                        Surface(
                            color = JellyGreen,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.2.dp, ChocoOutline)
                        ) {
                            Text(
                                "无尽版",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    CarrotResourcePill(Icons.Rounded.Diamond, "${profile.magatama}", "钻石", Color(0xFF00B4D8))
                    CarrotResourcePill(Icons.Rounded.AutoAwesome, "${profile.soulEssence}", "星尘", Color(0xFF9B5DE5))
                    CarrotResourcePill(Icons.Rounded.Star, "${profile.runeDust}", "金晶", Color(0xFFFF9F1C))
                    CarrotResourcePill(Icons.Rounded.Shield, "$soulCount", "装备", JellyGreenDark)
                    Surface(
                        onClick = onToggleBgm,
                        color = CreamPanel,
                        shape = CircleShape,
                        border = BorderStroke(1.8.dp, ChocoOutline),
                        modifier = Modifier.size(48.dp).testTag("lobby_bgm_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (bgmEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                contentDescription = "背景音乐开关",
                                tint = if (bgmEnabled) JellyGreenDark else Color(0xFF9E8D7A),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = onToggleSfx,
                        color = CreamPanel,
                        shape = CircleShape,
                        border = BorderStroke(1.8.dp, ChocoOutline),
                        modifier = Modifier.size(48.dp).testTag("lobby_sfx_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (sfxEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = "音效开关",
                                tint = if (sfxEnabled) JellyOrangeDark else Color(0xFF9E8D7A),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Main Body: Left Carrot Mascot Showcase + Map Selector | Right Glossy Candy Menu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Left Showcase: Keeps adorable carrot hero totally unobstructed, floats cute cream badge + map strip at bottom!
                Column(
                    modifier = Modifier.weight(0.95f).padding(bottom = 2.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Surface(
                        color = Color(0xE8FFFBF0),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(2.2.dp, ChocoOutline),
                        shadowElevation = 3.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Text("最佳波数", color = ChocoMuted, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                Text(
                                    text = "W${profile.bestWave}",
                                    color = JellyOrangeDark,
                                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp, fontWeight = FontWeight.Black)
                                )
                            }
                            Box(modifier = Modifier.width(2.dp).height(34.dp).clip(RoundedCornerShape(50)).background(CreamBorder))
                            Column {
                                Text("累计击破", color = ChocoMuted, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                Text(
                                    text = BalanceFormulas.formatInt(profile.totalKills),
                                    color = JellyGreenDark,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, fontWeight = FontWeight.Black)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    // Cute rounded Cream/Candy Map Selector Strip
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
                                color = if (active) Color(0xFFFFF6C7) else Color(0xE8FFFDF5),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    if (active) 2.5.dp else 1.8.dp,
                                    if (active) ChocoOutline else CreamBorder
                                ),
                                shadowElevation = if (active) 3.dp else 1.dp,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("map_card_${mapDef.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(themeAccent)
                                            .border(1.4.dp, ChocoOutline, CircleShape)
                                    )
                                    Column(verticalArrangement = Arrangement.Center) {
                                        Text(
                                            mapDef.name,
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                            maxLines = 1
                                        )
                                        Text(
                                            if (mapBest > 0) "${mapDef.spawnPoints.size}口 · W$mapBest" else "${mapDef.spawnPoints.size}口 · 新关卡",
                                            color = if (active) JellyOrangeDark else ChocoMuted,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Surface(
                        color = Color(0xE8FFFBF0),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, Color(selectedMap.theme.accentHex)),
                        modifier = Modifier.padding(top = 5.dp)
                    ) {
                        Text(
                            selectedMap.mechanicTag,
                            color = ChocoInk,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Right Column: Big Sunny Candy Jelly Buttons Matrix
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterVertically)
                ) {
                    // NEW: Don't Starve Roguelike Wilderness Survival Mode Hero Button!
                    CarrotJellyButton(
                        onClick = onStartSurvival,
                        topColor = Color(0xFF2A9D8F),
                        bottomColor = Color(0xFF1B4332),
                        cornerRadius = 24.dp,
                        borderWidth = 2.8.dp,
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .testTag("start_survival_button")
                    ) {
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "🔥 饥荒·🏠 泰拉造房",
                                    color = Color(0xFFFFD166),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, fontSize = 23.sp)
                                )
                                Surface(
                                    color = Color(0xFFFF4D6D),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.2.dp, Color.White)
                                ) {
                                    Text(
                                        "造房/NPC",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                "昼夜饥荒生存 · 泰拉瑞亚盖房验房 · 向导护士军火商NPC入住守家",
                                color = Color(0xFFD8F3DC),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFD166))
                                .border(2.dp, ChocoOutline, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🏕️", fontSize = 24.sp)
                        }
                    }

                    // Difficulty Mode Selector (Standard / Challenge / Inferno)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DifficultyMode.entries.forEach { mode ->
                            val isSel = selectedDifficulty == mode
                            val mColor = Color(mode.accentHex)
                            Surface(
                                onClick = { onSelectDifficulty(mode) },
                                color = if (isSel) mColor else Color(0xF0FFFDF5),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(if (isSel) 2.2.dp else 1.5.dp, if (isSel) ChocoOutline else mColor.copy(alpha = 0.65f)),
                                shadowElevation = if (isSel) 3.dp else 1.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("difficulty_${mode.name}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        mode.label,
                                        color = if (isSel) Color.White else ChocoInk,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                        maxLines = 1
                                    )
                                    Text(
                                        mode.desc.substringBefore(" ·"),
                                        color = if (isSel) Color(0xFFFFF8E1) else ChocoMuted,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Classic TD Button
                    CarrotJellyButton(
                        onClick = { onStartGame(selectedMap.id) },
                        topColor = Color(0xFFFFAE3B),
                        bottomColor = JellyOrangeDark,
                        cornerRadius = 18.dp,
                        borderWidth = 2.2.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_game_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "经典关卡塔防",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                )
                                Text(
                                    "· ${selectedMap.name} [${selectedDifficulty.label}]",
                                    color = Color(0xFFFFF6DE),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }

                    // Middle Row: 3 Big Candy Feature Tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CarrotLobbyCandyTile(
                            title = if (unclaimedStory > 0) "剧情·$unclaimedStory" else "主线剧情",
                            subtitle = if (unclaimedStory > 0) "有奖励可领!" else "5章故事/奖励",
                            topColor = Color(0xFFFFDD4D),
                            bottomColor = Color(0xFFEB9B00),
                            icon = Icons.Rounded.MenuBook,
                            onClick = { onOpenHub(HubTab.STORY) },
                            badgeDot = unclaimedStory > 0,
                            modifier = Modifier.weight(1f).height(66.dp).testTag("open_story_button")
                        )
                        CarrotLobbyCandyTile(
                            title = "装备工坊",
                            subtitle = "合成/装配($soulCount)",
                            topColor = Color(0xFFC084FC),
                            bottomColor = JellyPurpleDark,
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = onOpenShrine,
                            modifier = Modifier.weight(1f).height(66.dp).testTag("open_shrine_button")
                        )
                        CarrotLobbyCandyTile(
                            title = "幸运扭蛋",
                            subtitle = "抽装备/外观",
                            topColor = Color(0xFFFF8FBE),
                            bottomColor = JellyPinkDark,
                            icon = Icons.Rounded.Diamond,
                            onClick = { onOpenHub(HubTab.GACHA) },
                            modifier = Modifier.weight(1f).height(66.dp).testTag("open_gacha_button")
                        )
                    }

                    // Bottom Row: 4 Compact Candy Utility Tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CarrotLobbyCandyTile(
                            title = if (dupSkinCount > 0) "商店·拆" else "商店",
                            subtitle = if (dupSkinCount > 0) "${dupSkinCount}重复" else "换光明装",
                            topColor = Color(0xFFFFBE4D),
                            bottomColor = Color(0xFFE07600),
                            icon = Icons.Rounded.Storefront,
                            onClick = { onOpenHub(HubTab.SHOP) },
                            badgeDot = dupSkinCount > 0 || profile.runeDust >= 100,
                            compact = true,
                            modifier = Modifier.weight(1f).height(58.dp).testTag("open_shop_button")
                        )
                        CarrotLobbyCandyTile(
                            title = "图鉴",
                            subtitle = "塔/怪兽",
                            topColor = Color(0xFF5AD4FF),
                            bottomColor = JellyBlueDark,
                            icon = Icons.Rounded.MenuBook,
                            onClick = onOpenCodex,
                            compact = true,
                            modifier = Modifier.weight(1f).height(58.dp).testTag("open_codex_button")
                        )
                        CarrotLobbyCandyTile(
                            title = if (dupSkinCount > 0) "外观·$dupSkinCount" else "外观",
                            subtitle = if (dupSkinCount > 0) "可分解" else "12皮肤",
                            topColor = Color(0xFF6FE385),
                            bottomColor = JellyGreenDark,
                            icon = Icons.Rounded.Palette,
                            onClick = { onOpenHub(HubTab.SKINS) },
                            badgeDot = dupSkinCount > 0,
                            compact = true,
                            modifier = Modifier.weight(1f).height(58.dp).testTag("open_skins_button")
                        )
                        CarrotLobbyCandyTile(
                            title = if (unclaimed > 0) "成就·$unclaimed" else "成就",
                            subtitle = if (unclaimed > 0) "可领奖!" else "总览",
                            topColor = Color(0xFFFF8888),
                            bottomColor = JellyRedDark,
                            icon = Icons.Rounded.EmojiEvents,
                            onClick = { onOpenHub(HubTab.ACHIEVEMENTS) },
                            badgeDot = unclaimed > 0,
                            compact = true,
                            modifier = Modifier.weight(1f).height(58.dp).testTag("open_ach_button")
                        )
                    }
                }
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
    onActivateStorm: () -> Unit = {},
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
    onRerollRelic: () -> Unit = {},
    onToggleRelicSheet: (Boolean) -> Unit,
    onToggleCodexSheet: (Boolean) -> Unit,
    onOpenHub: (HubTab) -> Unit,
    onRestart: () -> Unit,
    onExitToTitle: () -> Unit,
    onDismissStoryIntro: () -> Unit = {},
    onConfirmBuild: () -> Unit = {},
    onClearPlacement: () -> Unit = {},
    onOpenEvolution: (String) -> Unit = {},
    onDismissEvolution: () -> Unit = {},
    onPickEvolution: (String, TowerEvolution) -> Unit = { _, _ -> }
) {
    var resetSignal by remember { mutableIntStateOf(0) }
    var showMiniMap by remember { mutableStateOf(false) }
    var showSynergySheet by remember { mutableStateOf(false) }
    var inspectBuildType by remember { mutableStateOf<TowerType?>(null) }
    var inspectPlacedTower by remember { mutableStateOf<TowerInstance?>(null) }
    val haptic = LocalHapticFeedback.current
    val selectedTower = snapshot.towers.firstOrNull { it.id == ui.selectedTowerId }

    BackHandler { onExitToTitle() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF7FD14C))
    ) {
        // 1. Bright Sunny Carrot Fantasy Cream Top HUD Bar
        Surface(
            color = CreamPanel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    .height(48.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Left: Wave & Core Resources (scrollable so right controls never clip)
                Row(
                    modifier = Modifier
                        .weight(0.92f)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        color = JellyOrange,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.8.dp, ChocoOutline)
                    ) {
                        Text(
                            "第${snapshot.wave}波",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        color = Color(snapshot.difficulty.accentHex),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.4.dp, ChocoOutline)
                    ) {
                        Text(
                            snapshot.difficulty.label.take(2),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    HudBadge(Icons.Rounded.Favorite, "${snapshot.coreHp}", JellyRedDark)
                    HudBadge(Icons.Rounded.MonetizationOn, BalanceFormulas.formatInt(snapshot.gold), Color(0xFFE08B00))
                    HudBadge(Icons.Rounded.Bolt, "${snapshot.plantFood}", JellyGreenDark)
                    HudBadge(Icons.Rounded.Shield, "${snapshot.lawnmowersLeft}", JellyOrangeDark)
                    HudBadge(Icons.Rounded.AutoAwesome, "${profile.soulEssence}", JellyPurpleDark)
                    Text(
                        "×${String.format("%.1f", snapshot.monsterHpMultPreview)} 甲${BalanceFormulas.formatCompact(snapshot.monsterArmorPreview)}",
                        color = ChocoMuted,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }

                // Middle-Right: Scrollable tactical tools + God Thunder + Synergies (never covers map tiles!)
                val stormCharged = snapshot.stormCharge >= 100f
                val stormReady = stormCharged && (snapshot.monsters.isNotEmpty() || snapshot.obstacles.any { it.kind == ObstacleKind.BOSS_BLOCK }) &&
                    (snapshot.status == GameStatus.RUNNING || snapshot.status == GameStatus.PREPARING)
                val activeSynCount = snapshot.activeSynergies.count { it.tier > 0 }
                Row(
                    modifier = Modifier
                        .weight(1.08f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmallActionPill(
                        label = when {
                            stormReady -> "⚡神雷!"
                            stormCharged -> "⚡就绪"
                            else -> "⚡${snapshot.stormCharge.toInt()}%"
                        },
                        color = if (stormCharged) Color(0xFFD97706) else Color(0xFF475569),
                        onClick = onActivateStorm,
                        testTag = "carrot_storm_button"
                    )
                    SmallActionPill(
                        label = if (activeSynCount > 0) "羁绊$activeSynCount" else "羁绊",
                        color = if (activeSynCount > 0) JellyOrangeDark else Color(0xFF8B6F4E),
                        onClick = { showSynergySheet = true },
                        testTag = "synergy_pill"
                    )
                    if (snapshot.relics.isNotEmpty()) {
                        SmallActionPill(
                            label = "祝福${snapshot.relics.sumOf { it.stacks }}",
                            color = JellyPurple,
                            onClick = { onToggleRelicSheet(true) },
                            testTag = "relics_pill"
                        )
                    }
                    SmallActionPill(
                        label = "扭蛋",
                        color = JellyPink,
                        onClick = { onOpenHub(HubTab.GACHA) },
                        testTag = "battle_gacha_pill"
                    )
                    SmallActionPill(
                        label = "外观",
                        color = JellyGreen,
                        onClick = { onOpenHub(HubTab.SKINS) },
                        testTag = "battle_skins_pill"
                    )
                    SmallActionPill(
                        label = "图鉴",
                        color = JellyBlue,
                        onClick = { onToggleCodexSheet(true) },
                        testTag = "codex_pill"
                    )
                    SmallActionPill(
                        label = if (showMiniMap) "收图" else "小图",
                        color = if (showMiniMap) JellyOrange else Color(0xFF6B8E5B),
                        onClick = { showMiniMap = !showMiniMap },
                        testTag = "minimap_toggle_pill"
                    )
                    SmallActionPill(
                        label = "视角",
                        color = Color(0xFF66B856),
                        onClick = { resetSignal++ },
                        testTag = "reset_zoom_pill"
                    )
                    SmallActionPill(
                        label = "${snapshot.speedMultiplier}x",
                        color = if (snapshot.speedMultiplier > 1) JellyOrange else Color(0xFF66B856),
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
                            tint = if (ui.bgmEnabled) JellyGreenDark else Color(0xFF9C8B76),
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
                            tint = if (ui.sfxEnabled) JellyOrangeDark else Color(0xFF9C8B76),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Pinned Far-Right Pause & Exit (ALWAYS visible without scrolling!)
                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier.size(48.dp).testTag("pause_button")
                ) {
                    Icon(
                        if (snapshot.status == GameStatus.PAUSED) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = "暂停或继续",
                        tint = ChocoInk,
                        modifier = Modifier.size(21.dp)
                    )
                }
                SmallActionPill(
                    label = "退出",
                    color = JellyRed,
                    onClick = onExitToTitle,
                    testTag = "exit_battle_pill"
                )
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(2.5.dp).background(ChocoOutline))

        // 2. Unobstructed Center Playfield Viewport (left & right edges 100% clear for building!)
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
                activeCarrotOutfit = profile.activeCarrotOutfit(),
                resetSignal = resetSignal,
                showMiniMap = showMiniMap,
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

            // Compact Centered Transient HUD (Boss / Event / Combo) — leaves left & right build zones 100% clear!
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
                    .widthIn(max = 260.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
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
                        border = BorderStroke(1.dp, ImperialGoldBright)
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedVisibility(visible = snapshot.status == GameStatus.PREPARING && snapshot.nextWaveFormation != WaveFormation.BALANCED) {
                        val wf = snapshot.nextWaveFormation
                        Surface(
                            color = Color(wf.colorHex).copy(alpha = 0.94f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.4.dp, ChocoOutline),
                            shadowElevation = 2.dp
                        ) {
                            Text(
                                text = "${wf.emoji} 预告:${wf.displayName}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                                maxLines = 1,
                                modifier = Modifier.padding(vertical = 2.5.dp, horizontal = 8.dp)
                            )
                        }
                    }
                    AnimatedVisibility(visible = snapshot.activeWaveEvent != WaveEvent.NONE) {
                        val ev = snapshot.activeWaveEvent
                        Surface(
                            color = Color(ev.colorHex).copy(alpha = 0.94f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.4.dp, ChocoOutline),
                            shadowElevation = 2.dp
                        ) {
                            Text(
                                text = "${ev.emoji} ${ev.displayName}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                                maxLines = 1,
                                modifier = Modifier.padding(vertical = 2.5.dp, horizontal = 8.dp)
                            )
                        }
                    }
                    AnimatedVisibility(visible = snapshot.comboCount >= 3, enter = fadeIn(), exit = fadeOut()) {
                        val comboColor = when {
                            snapshot.comboCount >= 100 -> Color(0xFFFF3E6C)
                            snapshot.comboCount >= 50 -> Color(0xFFFF6B35)
                            snapshot.comboCount >= 25 -> Color(0xFFFFB703)
                            else -> Color(0xFF4ADE80)
                        }
                        Surface(
                            color = Color(0xE6261414),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.2.dp, comboColor)
                        ) {
                            Text(
                                "${snapshot.comboCount} 连击",
                                color = comboColor,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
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

            // Roguelike 3-Choose-1 Relic Dialog (Wave 1 opener + every 3 waves)
            if (snapshot.status == GameStatus.RELIC_PICK && snapshot.pendingRelicChoices.isNotEmpty()) {
                RelicChoiceDialog(
                    wave = snapshot.wave,
                    choices = snapshot.pendingRelicChoices,
                    rerollsLeft = snapshot.relicRerollsLeft,
                    gold = snapshot.gold,
                    onPick = onChooseRelic,
                    onReroll = onRerollRelic
                )
            }

            // Tower Evolution 3-Choose-1 Dialog (unlocked at Lv.5 & Lv.10!)
            val evoTower = ui.evolutionDialogTowerId?.let { tid -> snapshot.towers.firstOrNull { it.id == tid } }
            if (evoTower != null && evoTower.canEvolveNow()) {
                TowerEvolutionDialog(
                    tower = evoTower,
                    onPick = { evo -> onPickEvolution(evoTower.id, evo) },
                    onDismiss = onDismissEvolution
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

        // 3. Sunny Cream Bottom Tower Dock (~60dp)
        Box(modifier = Modifier.fillMaxWidth().height(2.5.dp).background(ChocoOutline))
        Surface(
            color = CreamPanel,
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
                        onOpenEvolution = { onOpenEvolution(selectedTower.id) },
                        onClose = onClearPlacement
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                    // Playful Category Selector Pills
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TowerCategory.entries.forEach { cat ->
                            val active = ui.selectedCategory == cat
                            Surface(
                                onClick = { onSelectCategory(cat) },
                                color = if (active) JellyOrange else CreamCard,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(if (active) 2.dp else 1.5.dp, if (active) ChocoOutline else CreamBorder),
                                modifier = Modifier.height(48.dp).testTag("cat_${cat.name}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                ) {
                                    Text(
                                        text = cat.label,
                                        color = if (active) Color.White else ChocoInk,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Divider
                    Box(modifier = Modifier.width(2.dp).height(34.dp).clip(RoundedCornerShape(50)).background(CreamBorder))

                    // Sunny Cream Horizontal Tower Cards
                    val towersInCat = remember(ui.selectedCategory) {
                        TowerType.BUILDABLE.filter { it.category == ui.selectedCategory }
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
                                    selected -> Color(0xFFFFF3B8)
                                    affordable -> CreamCard
                                    else -> Color(0xFFEEE6D8)
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    if (selected) 2.4.dp else 1.6.dp,
                                    when {
                                        selected -> ChocoOutline
                                        affordable -> Color(type.accentHex)
                                        else -> Color(0xFFCBBBA4)
                                    }
                                ),
                                shadowElevation = if (selected) 3.dp else 1.dp,
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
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
                                    modifier = Modifier.padding(horizontal = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    TowerArtBadge(type = type, size = 32.dp)
                                    Column(verticalArrangement = Arrangement.Center) {
                                        Text(
                                            type.displayName,
                                            color = if (affordable) ChocoInk else Color(0xFF8C7B68),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                            maxLines = 1
                                        )
                                        Text(
                                            "${type.cost}金",
                                            color = if (affordable) JellyOrangeDark else JellyRedDark,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Compact Build Inspect & Cancel Pills inside Bottom Dock (never covers left map tiles!)
                    ui.selectedBuildType?.let { activeBuild ->
                        IconButton(
                            onClick = { inspectBuildType = activeBuild },
                            modifier = Modifier.size(48.dp).testTag("placement_info_button")
                        ) {
                            Icon(
                                Icons.Rounded.Info,
                                contentDescription = "查看${activeBuild.displayName}详情",
                                tint = Color(activeBuild.accentHex),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = onClearPlacement,
                            modifier = Modifier.size(48.dp).testTag("cancel_placement_button")
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "取消建造",
                                tint = JellyRedDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Pinned Right Next Wave Jelly CTA (Wave 1 only!) / Auto-Wave & Monster Counter
                    if (snapshot.status == GameStatus.PREPARING && snapshot.wave == 1) {
                        CarrotJellyButton(
                            onClick = onStartNextWave,
                            topColor = JellyGreen,
                            bottomColor = JellyGreenDark,
                            cornerRadius = 16.dp,
                            borderWidth = 2.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.height(48.dp).testTag("next_wave_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(
                                "出怪!",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                maxLines = 1
                            )
                        }
                    } else {
                        val isPreparingLaterWave = snapshot.status == GameStatus.PREPARING
                        Surface(
                            color = Color(0xFFFFF3C7),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.8.dp, ChocoOutline),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    if (isPreparingLaterWave) {
                                        "${snapshot.nextWaveFormation.emoji} 下波 ${String.format("%.1f", snapshot.nextWaveTimer.coerceAtLeast(0f))}s"
                                    } else {
                                        "余 ${snapshot.monsters.size + snapshot.remainingToSpawn} 怪"
                                    },
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                                Text(
                                    "${snapshot.nextWaveFormation.displayName} · 王W${snapshot.nextBossWave}",
                                    color = JellyOrangeDark,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }

        // Synergy Sheet Dialog (opened from Top Bar '羁绊' pill)
        if (showSynergySheet) {
            SynergySheetDialog(
                synergies = snapshot.activeSynergies,
                onDismiss = { showSynergySheet = false }
            )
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
private fun SynergySheetDialog(
    synergies: List<ActiveSynergy>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = CreamPanel,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.6.dp, ChocoOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "✨ 炮塔阵容羁绊",
                        color = ChocoInk,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "关闭", tint = ChocoInk)
                    }
                }
                synergies.forEach { syn ->
                    val active = syn.tier > 0
                    val accent = Color(syn.accentHex)
                    CarrotCreamCard(
                        containerColor = if (active) accent.copy(alpha = 0.14f) else CreamCard,
                        borderColor = if (active) accent else CreamBorder,
                        borderWidth = if (active) 2.dp else 1.4.dp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(syn.emoji, fontSize = 22.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${syn.name} (${syn.count}/${syn.nextThreshold})",
                                    color = if (active) accent else ChocoInk,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                )
                                Text(
                                    syn.desc,
                                    color = ChocoMuted,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Surface(
                                color = if (active) accent else Color(0xFFEDE0C8),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    if (active) "${syn.tier}阶" else "未激活",
                                    color = if (active) Color.White else ChocoMuted,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HudBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, tint: Color) {
    Surface(
        color = CreamCard,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.4.dp, ChocoOutline.copy(alpha = 0.72f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(2.dp))
            Text(text, color = ChocoInk, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black), maxLines = 1)
        }
    }
}

@Composable
private fun SmallActionPill(label: String, color: Color, onClick: () -> Unit, testTag: String) {
    Surface(
        onClick = onClick,
        color = color,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.6.dp, ChocoOutline),
        modifier = Modifier.minimumInteractiveComponentSize().testTag(testTag)
    ) {
        Text(
            label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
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
                    "${info.displayName}${if (boss.enrageTriggered) " 🔥狂暴" else ""} · 第${(boss.maxLaps - boss.lapsRemaining).coerceAtLeast(1)}/${boss.maxLaps}圈",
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
            if (boss.physShield > 0.0 || boss.magicShield > 0.0 || boss.trueShield > 0.0) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (boss.physShield > 0.0 && boss.maxPhysShield > 0.0) {
                        val f = (boss.physShield / boss.maxPhysShield).toFloat().coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF28303D))
                        ) {
                            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(f).background(Color(0xFFCBD5E1)))
                        }
                    }
                    if (boss.magicShield > 0.0 && boss.maxMagicShield > 0.0) {
                        val f = (boss.magicShield / boss.maxMagicShield).toFloat().coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF152C3E))
                        ) {
                            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(f).background(Color(0xFF38BDF8)))
                        }
                    }
                    if (boss.trueShield > 0.0 && boss.maxTrueShield > 0.0) {
                        val f = (boss.trueShield / boss.maxTrueShield).toFloat().coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF3B2809))
                        ) {
                            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(f).background(Color(0xFFFBBF24)))
                        }
                    }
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
    onOpenEvolution: () -> Unit = {},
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
        TowerArtBadge(type = tower.type, size = 38.dp)

        Column(modifier = Modifier.widthIn(min = 136.dp, max = 216.dp), verticalArrangement = Arrangement.Center) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tower.type.displayName, color = ChocoInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                Surface(color = JellyYellow, shape = RoundedCornerShape(50), border = BorderStroke(1.2.dp, ChocoOutline)) {
                    Text(
                        "Lv.${tower.level}${"★".repeat(tower.evolutions.size.coerceAtMost(2))}",
                        color = ChocoInk,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                if (tower.overdriveTimer > 0f) {
                    Surface(color = JellyGreen, shape = RoundedCornerShape(50)) {
                        Text("狂暴${String.format("%.1f", tower.overdriveTimer)}s", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                    }
                }
                if (stats.stackedAuraSources > 0) {
                    val auraLabel = if (stats.stackedAuraSources > 3) "环×3(限3)" else "环×${stats.stackedAuraSources}"
                    Surface(color = JellyBlue, shape = RoundedCornerShape(50)) {
                        Text(auraLabel, color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                    }
                }
                if (tower.sealTimer > 0f) {
                    Surface(color = Color(0xFF90E0EF), shape = RoundedCornerShape(50)) {
                        Text("封${String.format("%.1f", tower.sealTimer)}s", color = ChocoInk, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                    }
                }
                if (stats.terrainTile != null) {
                    Surface(color = Color(stats.terrainTile.borderHex), shape = RoundedCornerShape(50)) {
                        Text(
                            stats.terrainTile.shortTag,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                if (stats.isLoneWolf) {
                    Surface(color = Color(0xFF7C3AED), shape = RoundedCornerShape(50)) {
                        Text("狼", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                    }
                }
                if (equippedSouls.isNotEmpty()) {
                    Text(
                        equippedSouls.joinToString("") { it.set.emoji },
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
            Text(
                buildString {
                    val critStr = if (stats.overcappedCrit > 0f) {
                        val convTag = if (MitamaSet.CRIT_CONVERTER in stats.activeTwoSets) "→攻" else ""
                        "暴100%(溢${(stats.overcappedCrit * 100).toInt()}%$convTag)"
                    } else {
                        "暴${(stats.critRate * 100).toInt()}%"
                    }
                    append("攻${BalanceFormulas.formatCompact(stats.damage)} 速${String.format("%.2f", stats.attackRate)} $critStr 破${(stats.pierce * 100).toInt()}%")
                    if (tower.type.minRangeTiles > 0f) {
                        append(" · 盲区${tower.type.minRangeTiles}格")
                    }
                    if (stats.terrainTile != null) {
                        append(" · ${stats.terrainTile.label}")
                    }
                    if (tower.type.emitsAura) {
                        if (stats.emitAtkBonus > 0f) append(" · 环+${(stats.emitAtkBonus * 100).toInt()}%攻/+${(stats.emitSpdBonus * 100).toInt()}%速")
                        if (stats.emitCritRateBonus > 0f) append(" · 环+${(stats.emitCritRateBonus * 100).toInt()}%暴/+${(stats.emitCritDmgBonus * 100).toInt()}%暴伤")
                    }
                    if (equippedSouls.isNotEmpty()) {
                        append(" · 技:${equippedSouls.joinToString("/") { it.set.displayName }}")
                    }
                },
                color = ChocoMuted,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Single-Row Glossy Candy Action Buttons
        Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.End)
        ) {
            CarrotJellyButton(
                onClick = onUsePlantFood,
                enabled = plantFood > 0 && tower.overdriveTimer <= 0f,
                topColor = JellyGreen,
                bottomColor = JellyGreenDark,
                cornerRadius = 14.dp,
                borderWidth = 1.8.dp,
                contentPadding = PaddingValues(horizontal = 9.dp),
                modifier = Modifier.height(48.dp).testTag("plant_food_button")
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(2.dp))
                Text(
                    if (tower.overdriveTimer > 0f) "狂暴中" else "能量豆($plantFood)",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                    maxLines = 1
                )
            }
            if (tower.canEvolveNow()) {
                CarrotJellyButton(
                    onClick = onOpenEvolution,
                    topColor = JellyOrange,
                    bottomColor = JellyOrangeDark,
                    cornerRadius = 14.dp,
                    borderWidth = 1.8.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.height(48.dp).testTag("evolve_tower_button")
                ) {
                    Text("★进化!", color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black), maxLines = 1)
                }
            }
            CarrotJellyButton(
                onClick = onUpgrade,
                enabled = canUpgrade,
                topColor = JellyYellow,
                bottomColor = JellyYellowDark,
                cornerRadius = 14.dp,
                borderWidth = 1.8.dp,
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.height(48.dp).testTag("upgrade_tower_button")
            ) {
                Icon(Icons.Rounded.Upgrade, contentDescription = null, tint = ChocoInk, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(2.dp))
                Text("升级 ${BalanceFormulas.formatInt(upCost)}金", color = ChocoInk, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black), maxLines = 1)
            }
            Surface(
                onClick = onOpenShrine,
                color = Color(0xFFF3E8FF),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.8.dp, JellyPurpleDark),
                modifier = Modifier.height(48.dp).testTag("tower_mitama_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                    Text("装备 ${equippedSouls.size}/3", color = JellyPurpleDark, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                }
            }
            Surface(
                onClick = onAutoEquip,
                color = Color(0xFFDCFCE7),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.8.dp, JellyGreenDark),
                modifier = Modifier.height(48.dp).testTag("auto_equip_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                    Text("快装", color = JellyGreenDark, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                }
            }
            Surface(
                onClick = onCycleTarget,
                color = CreamCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.6.dp, ChocoOutline),
                modifier = Modifier.height(48.dp).testTag("target_mode_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                    Text(tower.targetMode.label, color = ChocoInk, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                }
            }
            IconButton(
                onClick = onSell,
                modifier = Modifier.size(48.dp).testTag("sell_tower_button")
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = "出售", tint = JellyRedDark, modifier = Modifier.size(20.dp))
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(48.dp).testTag("close_inspector_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "收起", tint = ChocoMuted, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun TowerEvolutionDialog(
    tower: TowerInstance,
    onPick: (TowerEvolution) -> Unit,
    onDismiss: () -> Unit
) {
    val choices = remember(tower.type) { TowerEvolution.forTower(tower.type) }
    val isSecondPick = tower.evolutions.isNotEmpty()

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        CarrotCreamCard(
            containerColor = CreamPanel,
            borderColor = ChocoOutline,
            borderWidth = 3.dp,
            cornerRadius = 24.dp,
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .widthIn(max = 680.dp)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TowerArtBadge(type = tower.type, size = 38.dp)
                        Column {
                            Text(
                                if (isSecondPick) "★★ ${tower.type.displayName} 二次觉醒（三选一）" else "★ ${tower.type.displayName} 进阶进化（三选一）",
                                color = ChocoInk,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                if (isSecondPick) "可叠加相同分支升至 Lv.2，或组合新流派！" else "到达 Lv.4 解锁专属流派，Lv.8 可二次觉醒！",
                                color = ChocoMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "稍后进化", tint = ChocoMuted)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    choices.forEach { evo ->
                        val ownedStacks = tower.evolutionStacks(evo)
                        val accent = Color(evo.accentHex)
                        CarrotCreamCard(
                            onClick = { onPick(evo) },
                            containerColor = Color(0xFFFFFDF7),
                            borderColor = accent,
                            borderWidth = 2.4.dp,
                            cornerRadius = 18.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("evo_choice_${evo.name}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.16f))
                                        .border(2.dp, accent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(evo.emoji, fontSize = 26.sp)
                                }
                                Text(
                                    evo.displayName,
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                                if (ownedStacks > 0) {
                                    Surface(color = JellyYellow, shape = RoundedCornerShape(50)) {
                                        Text(
                                            "升至 Lv.${ownedStacks + 1} MAX",
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    evo.shortDesc,
                                    color = ChocoMuted,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    textAlign = TextAlign.Center,
                                    maxLines = 3
                                )
                                Surface(
                                    color = accent,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.5.dp, ChocoOutline),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Text(
                                        "选择进化",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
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
private fun RelicChoiceDialog(
    wave: Int,
    choices: List<RoguelikeRelic>,
    rerollsLeft: Int,
    gold: Int,
    onPick: (RoguelikeRelic) -> Unit,
    onReroll: () -> Unit
) {
    val isOpener = wave <= 1
    val canReroll = rerollsLeft > 0 || gold >= 45
    Dialog(
        onDismissRequest = {},
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = CreamPanel,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(3.dp, ChocoOutline),
            modifier = Modifier.fillMaxWidth(0.90f).widthIn(max = 760.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = if (isOpener) JellyGreenDark else JellyOrange,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(2.dp, ChocoOutline)
                ) {
                    Text(
                        if (isOpener) "开局流派抉择 · 任选其一!" else "第 $wave 波通关卡 · 肉鸽赐福三选一!",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }
                Text(
                    if (isOpener) "决定本局构筑核心玩法 · 之后每3波再选一次赐福!" else "流派联动远强于单堆数值 · 红框禁忌契约高收益伴随高风险!",
                    color = ChocoMuted,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    choices.forEach { relic ->
                        val rColor = Color(relic.rarity.colorHex)
                        Surface(
                            onClick = { onPick(relic) },
                            color = if (relic.isCursed) Color(0xFFFFF1F2) else CreamCard,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(if (relic.isCursed) 2.8.dp else 2.2.dp, Color(relic.accentHex)),
                            shadowElevation = 3.dp,
                            modifier = Modifier.weight(1f).testTag("relic_${relic.id.name}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = rColor,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.2.dp, ChocoOutline)
                                ) {
                                    Text(
                                        relic.rarity.label,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(relic.accentHex).copy(alpha = 0.22f))
                                        .border(2.2.dp, Color(relic.accentHex), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(relic.emoji, fontSize = 24.sp)
                                }
                                Text(
                                    relic.name,
                                    color = if (relic.isCursed) Color(0xFFB91C1C) else ChocoInk,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                                Text(
                                    relic.desc,
                                    color = ChocoMuted,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    textAlign = TextAlign.Center,
                                    maxLines = 4
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                CarrotJellyButton(
                    onClick = onReroll,
                    enabled = canReroll,
                    topColor = if (rerollsLeft > 0) JellyBlue else JellyYellow,
                    bottomColor = if (rerollsLeft > 0) JellyBlueDark else JellyYellowDark,
                    cornerRadius = 16.dp,
                    borderWidth = 2.dp,
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    modifier = Modifier.height(48.dp).testTag("reroll_relic_button")
                ) {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = if (rerollsLeft > 0) Color.White else ChocoInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (rerollsLeft > 0) "换一批祝福 (免费剩${rerollsLeft}次)" else "换一批祝福 (消耗 45 金币)",
                        color = if (rerollsLeft > 0) Color.White else ChocoInk,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                    )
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
            color = CreamPanel,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(3.dp, ChocoOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = JellyRed,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(2.dp, ChocoOutline)
                ) {
                    Text(
                        "萝卜被啃啦!",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("抵达波数：第 ${snapshot.wave} 波", color = JellyOrangeDark, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black))
                Text("击败怪兽：${snapshot.kills} · 获得装备：${snapshot.droppedSoulsThisRun} 件", color = ChocoInk, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(top = 4.dp))
                Text("怪物血甲倍率：×${String.format("%.2f", snapshot.monsterHpMultPreview)}", color = ChocoMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(14.dp))
                CarrotJellyButton(
                    onClick = onRestart,
                    topColor = JellyOrange,
                    bottomColor = JellyOrangeDark,
                    cornerRadius = 18.dp,
                    borderWidth = 2.2.dp,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text("再战一把!", color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CarrotJellyButton(
                        onClick = onOpenShrine,
                        topColor = JellyPurple,
                        bottomColor = JellyPurpleDark,
                        cornerRadius = 16.dp,
                        borderWidth = 2.dp,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("合成装备", color = Color.White, fontWeight = FontWeight.Black)
                    }
                    Surface(
                        onClick = onExit,
                        color = CreamCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, ChocoOutline),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("返回主页", color = ChocoInk, fontWeight = FontWeight.Black)
                        }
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
    val overcapped = liveStats?.overcappedCrit ?: 0f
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
            color = CreamPanel,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.6.dp, ChocoOutline),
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
                // 1. Header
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
                            Text(type.displayName, color = ChocoInk, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black))
                            Surface(color = accent.copy(alpha = 0.20f), shape = RoundedCornerShape(50), border = BorderStroke(1.2.dp, accent)) {
                                Text(
                                    guide.roleTag,
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Surface(color = Color(type.colorHex), shape = RoundedCornerShape(50)) {
                                Text(
                                    type.category.label,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            if (placedTower != null) {
                                Surface(color = JellyYellow, shape = RoundedCornerShape(50), border = BorderStroke(1.2.dp, ChocoOutline)) {
                                    Text(
                                        "Lv.${placedTower.level}",
                                        color = ChocoInk,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            guide.plainSummary,
                            color = ChocoMuted,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                    Surface(
                        color = Color(0xFFFFF5CC),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.8.dp, ChocoOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("${type.cost}金", color = JellyOrangeDark, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black))
                            Text("建造价", color = ChocoMuted, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                        }
                    }
                }

                // 2. Placement Tip Box
                Surface(
                    color = Color(0xFFFFF7E0),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.4.dp, CreamBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            "摆放技巧：${guide.placementTip}",
                            color = JellyOrangeDark,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                        )
                        Text(
                            if (type.emitsAura) "辅助兼输出：既能打怪拆矿，还能给周围炮塔叠加光环!"
                            else "贴心机制：没怪时会主动打周围金矿与宝箱赚钱!",
                            color = JellyGreenDark,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                // 3. Ability Bars + Stats Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        color = CreamCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.4.dp, CreamBorder),
                        modifier = Modifier.weight(0.95f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AbilityStarBar("伤害", guide.dmgStars, JellyOrange)
                            AbilityStarBar("射程", guide.rangeStars, JellyBlue)
                            AbilityStarBar("攻速", guide.speedStars, JellyGreen)
                            AbilityStarBar(guide.utilityLabel, guide.utilityStars, accent)
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1.25f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatMiniChip("单发伤害", BalanceFormulas.formatCompact(dmg), JellyOrangeDark, Modifier.weight(1f))
                            StatMiniChip("每秒秒伤", BalanceFormulas.formatCompact(dps), JellyRedDark, Modifier.weight(1f))
                            StatMiniChip("射程", "${String.format("%.1f", rng)}格", JellyBlueDark, Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatMiniChip("攻速", "${String.format("%.2f", spd)}次/秒", JellyGreenDark, Modifier.weight(1f))
                            val critLabel = if (overcapped > 0f) "100%+溢${(overcapped * 100).toInt()}% (${(critDmg * 100).toInt()}%)" else "${(crit * 100).toInt()}% (${(critDmg * 100).toInt()}%)"
                            StatMiniChip("暴击", critLabel, JellyPinkDark, Modifier.weight(1f))
                            StatMiniChip("无视护甲", "${(pierce * 100).toInt()}%", JellyPurpleDark, Modifier.weight(1f))
                        }
                    }
                }

                // 4. Special Effect Pills
                val tags = buildList {
                    val eAtk = liveStats?.emitAtkBonus ?: type.auraAtkBonus
                    val eSpd = liveStats?.emitSpdBonus ?: type.auraSpdBonus
                    val eCRate = liveStats?.emitCritRateBonus ?: type.auraCritRateBonus
                    val eCDmg = liveStats?.emitCritDmgBonus ?: type.auraCritDmgBonus
                    val ePierce = liveStats?.emitPierceBonus ?: type.auraPierceBonus
                    val eRange = liveStats?.emitRangeBonus ?: type.auraRangeBonus
                    if (eAtk > 0f) add("光环：攻击+${(eAtk * 100).toInt()}%")
                    if (eSpd > 0f) add("光环：攻速+${(eSpd * 100).toInt()}%")
                    if (eCRate > 0f) add("光环：暴击+${(eCRate * 100).toInt()}%")
                    if (eCDmg > 0f) add("光环：暴伤+${(eCDmg * 100).toInt()}%")
                    if (ePierce > 0f) add("光环：破甲+${(ePierce * 100).toInt()}%")
                    if (eRange > 0f) add("光环：射程+${(eRange * 100).toInt()}%")
                    if (type.minRangeTiles > 0f) add("⚠️ 近身${type.minRangeTiles}格盲区")
                    if (liveStats?.terrainTile != null) add("✨${liveStats.terrainTile.label}")
                    if (liveStats?.isLoneWolf == true) add("🐺孤狼+65%攻")
                    if (type.splashRadiusTiles > 0f) add("范围溅射 ${String.format("%.1f", type.splashRadiusTiles)}格")
                    if (type.chainCount > 0) add("闪电弹射 ${type.chainCount}只")
                    if (type.multiTargets > 1) add("同时齐射 ${type.multiTargets}发")
                    if (type.slowPercent > 0f) add("减速-${(type.slowPercent * 100).toInt()}%")
                    if (type.freezeChance > 0f) add("冰冻${(type.freezeChance * 100).toInt()}%")
                    val effDmgType = if (type.isTrueDamage) DamageType.TRUE else type.damageType
                    add("伤害：${effDmgType.label}")
                    if (type.burnDpsRatio > 0f) add("真伤灼烧(叠3层)")
                    if (type.poisonDpsRatio > 0f) add("共用剧毒·满5层立刻爆3.5%当前生命法伤")
                    if (type.armorShredRatio > 0f) add("碎甲-${(type.armorShredRatio * 100).toInt()}%")
                    if (type.stunChance > 0f) add("眩晕${(type.stunChance * 100).toInt()}%")
                    if (type.goldPerHit > 0) add("命中+${type.goldPerHit}金 · 每波生金")
                    if (type.isHoming) add("必中追踪")
                    if (type.isLaser) add("激光升温")
                    if (type.isPulse) add("全周攻击")
                    if (liveStats != null && liveStats.stackedAuraSources > 0) {
                        val auraTag = if (liveStats.stackedAuraSources > 3) "已吃${liveStats.stackedAuraSources}个光环 (限效前3个)" else "已吃${liveStats.stackedAuraSources}个光环"
                        add(auraTag)
                    }
                    if (liveStats != null && liveStats.overcappedCrit > 0f && MitamaSet.CRIT_CONVERTER in liveStats.activeTwoSets) {
                        add("溢暴${(liveStats.overcappedCrit * 100).toInt()}%已转攻击")
                    }
                    liveStats?.activeTwoSets?.distinct()?.forEach { eq ->
                        add("${eq.emoji}${eq.displayName}")
                    }
                }
                if (tags.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        tags.forEach { t ->
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.2.dp, accent)
                            ) {
                                Text(
                                    t,
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                if (placedTower != null && upgradeCost != null && sellRefund != null) {
                    val estNextDmg = dmg * 1.42
                    Surface(
                        color = Color(0xFFFFF3C7),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.4.dp, ChocoOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Lv.${placedTower.level}→${placedTower.level + 1}：攻击 ${BalanceFormulas.formatCompact(dmg)}→${BalanceFormulas.formatCompact(estNextDmg)}",
                                color = JellyOrangeDark,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                "升级${BalanceFormulas.formatInt(upgradeCost)}金 · 卖返${BalanceFormulas.formatInt(sellRefund)}金",
                                color = ChocoMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                // Actions
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onDismiss,
                        color = CreamCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.8.dp, ChocoOutline),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(if (onSelectToBuild != null) "返回" else "知道了", color = ChocoInk, fontWeight = FontWeight.Black)
                        }
                    }
                    if (onSelectToBuild != null) {
                        CarrotJellyButton(
                            onClick = onSelectToBuild,
                            topColor = JellyOrange,
                            bottomColor = JellyOrangeDark,
                            cornerRadius = 16.dp,
                            borderWidth = 2.dp,
                            modifier = Modifier.weight(1.3f).height(48.dp)
                        ) {
                            Text("选它建造 (${type.cost}金)", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black))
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
            color = ChocoInk,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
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
                        .height(9.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (idx < clamped) color else Color(0xFFEADFCC))
                )
            }
        }
    }
}

@Composable
private fun StatMiniChip(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        color = CreamCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.3.dp, CreamBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = valueColor, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black), maxLines = 1)
            Text(label, color = ChocoMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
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

