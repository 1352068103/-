package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PlayerProfileEntity
import com.example.game.AchievementId
import com.example.game.CosmeticSalvage
import com.example.game.GachaItemKind
import com.example.game.GachaPool
import com.example.game.GachaPullResult
import com.example.game.HubTab
import com.example.game.MapDefinitions
import com.example.game.MitamaSet
import com.example.game.MitamaSoul
import com.example.game.PermBuffId
import com.example.game.SimulatedPaymentMethod
import com.example.game.SimulatedRechargePack
import com.example.game.StoryCatalog
import com.example.game.StoryChapter
import com.example.game.StoryRewardTier
import com.example.game.TowerSkinId
import com.example.game.TowerSkinRarity
import com.example.game.UiControlState
import com.example.ui.theme.ChocoInk
import com.example.ui.theme.ChocoMuted
import com.example.ui.theme.ChocoOutline
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamPanel
import com.example.ui.theme.ImperialGoldBright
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HubScreen(
    profile: PlayerProfileEntity,
    ui: UiControlState,
    ownedSouls: List<MitamaSoul> = emptyList(),
    onSelectTab: (HubTab) -> Unit,
    onBack: () -> Unit,
    onPullGacha: (Int) -> Unit,
    onPullOutfitGacha: (Int) -> Unit = {},
    onClearGachaResults: () -> Unit,
    onSelectSkin: (TowerSkinId) -> Unit,
    onSelectCarrotOutfit: (String) -> Unit = {},
    onEquipCarrotMix: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onSalvageDuplicateOutfit: (String) -> Unit = {},
    onSalvageOwnedOutfit: (String) -> Unit = {},
    onSalvageAllDuplicateOutfits: () -> Unit = {},
    onSalvageExcessOutfits: (TowerSkinRarity) -> Unit = {},
    onClaimAchievement: (AchievementId) -> Unit,
    onClaimStoryReward: (StoryRewardTier) -> Unit = {},
    onStartMap: (String) -> Unit = {},
    onSalvageDuplicateSkin: (TowerSkinId) -> Unit = {},
    onSalvageOwnedSkin: (TowerSkinId) -> Unit = {},
    onSalvageAllDuplicateSkins: () -> Unit = {},
    onSalvageExcessSkins: (TowerSkinRarity) -> Unit = {},
    onExchangeRandomGolden: () -> Unit = {},
    onExchangeMythic: () -> Unit = {},
    onExchangeSetGolden: (MitamaSet, Int?) -> Unit = { _, _ -> },
    onExchangeSpecificComponent: (MitamaSet) -> Unit = {},
    onUpgradeSoulToRadiant: (String) -> Unit = {},
    onBuyPlantFood: () -> Unit = {},
    onBuyLawnmower: () -> Unit = {},
    onBuyStormCharge: () -> Unit = {},
    onExchangeDiamondsForDust: () -> Unit = {},
    onExchangeDustForEssence: () -> Unit = {},
    onSimulatedRecharge: (SimulatedRechargePack, SimulatedPaymentMethod) -> Unit = { _, _ -> },
    onDismissRechargeReceipt: () -> Unit = {}
) {
    BackHandler { onBack() }

    val unclaimedCount = profile.unclaimedAchievementCount()
    val unclaimedStory = profile.unclaimedStoryRewardCount()
    val dupOutfitCount = profile.totalDuplicateCarrotOutfits()
    val dupTowerSkinCount = profile.totalDuplicateSkins()

    CarrotScreenBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Sleek Single-Row Storybook Header: Back + Glossy Candy Tabs + Resource Pills
            Surface(
                color = CreamPanel,
                shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
                border = BorderStroke(1.4.dp, CreamBorder),
                shadowElevation = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onBack,
                        color = JellyYellow,
                        shape = CircleShape,
                        border = BorderStroke(2.dp, ChocoOutline),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hub_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "返回",
                                tint = ChocoInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Middle sleek pill tab bar (scrollable on compact phones, crisp single-row!)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HubTab.entries.forEach { tab ->
                            val active = ui.hubTab == tab
                            val shortName = when (tab) {
                                HubTab.STORY -> "📖 剧情"
                                HubTab.GACHA -> "🎁 扭蛋"
                                HubTab.SHOP -> "🏪 商店"
                                HubTab.RECHARGE -> "💳 充钱"
                                HubTab.WARDROBE -> "🥕 衣柜"
                                HubTab.SKINS -> "🎨 塔皮"
                                HubTab.ACHIEVEMENTS -> "🏆 成就"
                            }
                            val badge = when {
                                tab == HubTab.STORY && unclaimedStory > 0 -> "·$unclaimedStory"
                                tab == HubTab.WARDROBE && dupOutfitCount > 0 -> "·$dupOutfitCount"
                                tab == HubTab.SKINS && dupTowerSkinCount > 0 -> "·$dupTowerSkinCount"
                                tab == HubTab.ACHIEVEMENTS && unclaimedCount > 0 -> "·$unclaimedCount"
                                else -> ""
                            }
                            val (topCol, botCol) = when (tab) {
                                HubTab.STORY -> JellyGreen to JellyGreenDark
                                HubTab.GACHA -> JellyPink to JellyPinkDark
                                HubTab.SHOP -> JellyOrange to JellyOrangeDark
                                HubTab.RECHARGE -> Color(0xFFF59E0B) to Color(0xFFB45309)
                                HubTab.WARDROBE -> JellyPink to JellyPinkDark
                                HubTab.SKINS -> JellyBlue to JellyBlueDark
                                HubTab.ACHIEVEMENTS -> JellyPurple to JellyPurpleDark
                            }
                            if (active) {
                                CarrotJellyButton(
                                    onClick = { onSelectTab(tab) },
                                    topColor = topCol,
                                    bottomColor = botCol,
                                    cornerRadius = 14.dp,
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .height(44.dp)
                                        .testTag("hub_tab_${tab.name}")
                                ) {
                                    Text(
                                        "$shortName$badge",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                        maxLines = 1
                                    )
                                }
                            } else {
                                Surface(
                                    onClick = { onSelectTab(tab) },
                                    color = CreamCard,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.6.dp, CreamBorder),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("hub_tab_${tab.name}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            "$shortName$badge",
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Right Resource Pills
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CarrotResourcePill(
                            icon = Icons.Rounded.Diamond,
                            value = "${profile.magatama} +",
                            label = "钻石(点此模拟充钱)",
                            iconTint = JellyPink,
                            compact = true,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onSelectTab(HubTab.RECHARGE) }
                                .testTag("hub_recharge_pill")
                        )
                        CarrotResourcePill(
                            icon = Icons.Rounded.AutoAwesome,
                            value = "${profile.soulEssence}尘",
                            label = "星尘",
                            iconTint = JellyPurple,
                            compact = true
                        )
                        CarrotResourcePill(
                            icon = Icons.Rounded.Star,
                            value = "${profile.runeDust}金",
                            label = "金晶",
                            iconTint = JellyYellowDark,
                            compact = true
                        )
                    }
                }
            }

            // Body content
            Box(modifier = Modifier.weight(1f)) {
                when (ui.hubTab) {
                    HubTab.STORY -> StoryTabContent(
                        profile = profile,
                        onClaimReward = onClaimStoryReward,
                        onStartMap = onStartMap
                    )
                    HubTab.GACHA -> {
                        var showOutfitPool by remember { mutableStateOf(false) }
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = { showOutfitPool = false },
                                    color = if (!showOutfitPool) JellyOrange else CreamCard,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(if (!showOutfitPool) 2.dp else 1.4.dp, if (!showOutfitPool) ChocoOutline else CreamBorder),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("pool_tab_equipment")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "🎁 装备祝福池",
                                            color = if (!showOutfitPool) Color.White else ChocoInk,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { showOutfitPool = true },
                                    color = if (showOutfitPool) JellyPink else CreamCard,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(if (showOutfitPool) 2.dp else 1.4.dp, if (showOutfitPool) ChocoOutline else CreamBorder),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("pool_tab_carrot_outfit")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "👗 萝卜换装池 (100件)",
                                            color = if (showOutfitPool) Color.White else ChocoInk,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                        )
                                    }
                                }
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                if (showOutfitPool) {
                                    CarrotOutfitGachaContent(
                                        profile = profile,
                                        onPullOutfitGacha = onPullOutfitGacha,
                                        onOpenWardrobe = { onSelectTab(HubTab.WARDROBE) }
                                    )
                                } else {
                                    GachaTabContent(profile = profile, onPullGacha = onPullGacha)
                                }
                            }
                        }
                    }
                    HubTab.SHOP -> ShopTabContent(
                        profile = profile,
                        ownedSouls = ownedSouls,
                        onSalvageAllDuplicateSkins = onSalvageAllDuplicateSkins,
                        onSalvageAllDuplicateOutfits = onSalvageAllDuplicateOutfits,
                        onExchangeRandomGolden = onExchangeRandomGolden,
                        onExchangeMythic = onExchangeMythic,
                        onExchangeSetGolden = onExchangeSetGolden,
                        onExchangeSpecificComponent = onExchangeSpecificComponent,
                        onUpgradeSoulToRadiant = onUpgradeSoulToRadiant,
                        onBuyPlantFood = onBuyPlantFood,
                        onBuyLawnmower = onBuyLawnmower,
                        onBuyStormCharge = onBuyStormCharge,
                        onExchangeDiamondsForDust = onExchangeDiamondsForDust,
                        onExchangeDustForEssence = onExchangeDustForEssence
                    )
                    HubTab.RECHARGE -> SimulatedRechargeTabContent(
                        profile = profile,
                        lastReceipt = ui.lastRechargeReceipt,
                        onPurchase = onSimulatedRecharge,
                        onDismissReceipt = onDismissRechargeReceipt
                    )
                    HubTab.WARDROBE -> CarrotWardrobeContent(
                        profile = profile,
                        onSelectCarrotOutfit = onSelectCarrotOutfit,
                        onEquipMix = onEquipCarrotMix,
                        onSalvageDuplicateOutfit = onSalvageDuplicateOutfit,
                        onSalvageOwnedOutfit = onSalvageOwnedOutfit,
                        onSalvageAllDuplicateOutfits = onSalvageAllDuplicateOutfits,
                        onSalvageExcessOutfits = onSalvageExcessOutfits,
                        onOpenOutfitGacha = { onSelectTab(HubTab.GACHA) }
                    )
                    HubTab.SKINS -> SkinsTabContent(
                        profile = profile,
                        onSelectSkin = onSelectSkin,
                        onSalvageDuplicateSkin = onSalvageDuplicateSkin,
                        onSalvageOwnedSkin = onSalvageOwnedSkin,
                        onSalvageAllDuplicateSkins = onSalvageAllDuplicateSkins,
                        onSalvageExcessSkins = onSalvageExcessSkins
                    )
                    HubTab.ACHIEVEMENTS -> AchievementsTabContent(profile = profile, onClaim = onClaimAchievement)
                }
            }
        }
    }
}

@Composable
private fun StoryTabContent(
    profile: PlayerProfileEntity,
    onClaimReward: (StoryRewardTier) -> Unit,
    onStartMap: (String) -> Unit
) {
    val claimed = profile.claimedStoryRewards()
    val allTiers = StoryCatalog.allTiers()
    val clearedChapters = StoryCatalog.CHAPTERS.count { profile.bestWaveForMap(it.mapId) >= 10 }
    var previewChapter by remember { mutableStateOf<StoryChapter?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
        item {
            CarrotCreamCard(
                containerColor = Color(0xFFFFF6DB),
                borderColor = JellyOrangeDark,
                borderWidth = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(JellyGreen)
                                .border(1.8.dp, ChocoOutline, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "萝卜保卫战 · 主线剧情",
                                color = ChocoInk,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "已通关 $clearedChapters / ${StoryCatalog.CHAPTERS.size} 章 · 已领奖励 ${claimed.size} / ${allTiers.size}",
                                color = ChocoMuted,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                StoryCatalog.PROLOGUE,
                                color = ChocoMuted.copy(alpha = 0.92f),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = JellyYellow,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, ChocoOutline)
                    ) {
                        Text(
                            "成装/光明奖励",
                            color = ChocoInk,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        items(StoryCatalog.CHAPTERS, key = { it.mapId }) { chapter ->
            val mapDef = MapDefinitions.ALL_MAPS.firstOrNull { it.id == chapter.mapId } ?: MapDefinitions.SUNNY_ORCHARD
            val bestWave = profile.bestWaveForMap(chapter.mapId)
            val accent = Color(chapter.accentHex)
            val hasClaimable = chapter.rewardTiers.any { bestWave >= it.targetWave && it.id !in claimed }

            CarrotCreamCard(
                containerColor = CreamCard,
                borderColor = if (hasClaimable) JellyOrangeDark else accent.copy(alpha = 0.8f),
                borderWidth = if (hasClaimable) 2.4.dp else 1.8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(accent)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        chapter.title,
                                        color = ChocoInk,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(color = accent.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                                        Text(
                                            "${chapter.mapName} · ${mapDef.spawnPoints.size}口",
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (bestWave > 0) {
                                        Surface(color = Color(0xFFDCF8DF), shape = RoundedCornerShape(50)) {
                                            Text(
                                                "最佳 W$bestWave",
                                                color = JellyGreenDark,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    chapter.introLine,
                                    color = ChocoMuted,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                Text(
                                    "目标提示：${chapter.climaxLine}",
                                    color = JellyOrangeDark,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(top = 1.dp)
                                )
                                if (chapter.chapterNumber == StoryCatalog.CHAPTERS.size) {
                                    Text(
                                        StoryCatalog.FINALE_REVEAL,
                                        color = JellyPurpleDark,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            CarrotJellyButton(
                                onClick = { previewChapter = chapter },
                                topColor = Color(0xFFFFFFFF),
                                bottomColor = Color(0xFFE7DAC1),
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("story_replay_${chapter.mapId}")
                            ) {
                                Icon(Icons.Rounded.Movie, contentDescription = null, tint = ChocoInk, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("动画", color = ChocoInk, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black), maxLines = 1)
                            }
                            CarrotJellyButton(
                                onClick = { onStartMap(chapter.mapId) },
                                topColor = JellyOrange,
                                bottomColor = JellyOrangeDark,
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .widthIn(min = 84.dp)
                                    .testTag("story_start_${chapter.mapId}")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("出战", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black), maxLines = 1)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chapter.rewardTiers.forEach { tier ->
                            val isClaimed = tier.id in claimed
                            val canClaim = bestWave >= tier.targetWave && !isClaimed
                            val progress = (bestWave.toFloat() / tier.targetWave).coerceIn(0f, 1f)
                            val remaining = (tier.targetWave - bestWave).coerceAtLeast(0)

                            Surface(
                                color = if (canClaim) Color(0xFFFFF3C7) else Color(0xFFFFFBF0),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    if (canClaim) 1.8.dp else 1.2.dp,
                                    if (canClaim) JellyOrangeDark else CreamBorder
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            tier.label,
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            buildString {
                                                append("钻+${tier.rewardDiamonds} 尘+${tier.rewardEssence}")
                                                tier.rewardChipRarity?.let {
                                                    val label = if (it.stars >= 6) "光明装" else "成装"
                                                    append(" · $label")
                                                }
                                            },
                                            color = JellyOrangeDark,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            color = if (bestWave >= tier.targetWave) Jade else accent,
                                            trackColor = Color(0xFFEDE0C8),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 4.dp)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50))
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    when {
                                        isClaimed -> Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "已领取",
                                            tint = Jade,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        canClaim -> CarrotJellyButton(
                                            onClick = { onClaimReward(tier) },
                                            topColor = JellyYellow,
                                            bottomColor = JellyYellowDark,
                                            cornerRadius = 12.dp,
                                            contentPadding = PaddingValues(horizontal = 12.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .widthIn(min = 66.dp)
                                                .testTag("claim_story_${tier.id}")
                                        ) {
                                            Text("领取", color = ChocoInk, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black), maxLines = 1)
                                        }
                                        else -> Surface(color = Color(0xFFF0E4CE), shape = RoundedCornerShape(8.dp)) {
                                            Text(
                                                "差${remaining}波",
                                                color = ChocoMuted,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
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
    }

    previewChapter?.let { ch ->
        val mapDef = MapDefinitions.ALL_MAPS.firstOrNull { it.id == ch.mapId } ?: MapDefinitions.SUNNY_ORCHARD
        Dialog(
            onDismissRequest = { previewChapter = null },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            StoryCutsceneOverlay(
                chapter = ch,
                spawnCount = mapDef.spawnPoints.size,
                isReplay = true,
                onStartBattle = {
                    previewChapter = null
                    onStartMap(ch.mapId)
                },
                onDismiss = { previewChapter = null }
            )
        }
    }
}
}

@Composable
private fun GachaTabContent(profile: PlayerProfileEntity, onPullGacha: (Int) -> Unit) {
    val permBuffs = profile.permBuffLevels()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Bright Joyful Carrot Candy Capsule Machine Banner
        Surface(
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.5.dp, ChocoOutline),
            color = Color.Transparent,
            shadowElevation = 4.dp,
            modifier = Modifier
                .weight(1.22f)
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFE1EC), Color(0xFFFFF4D2), Color(0xFFD6F6FF))
                        )
                    )
            ) {
                // Playful candy sparkles & pastel gashapon emblem
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.78f
                    val cy = size.height * 0.42f
                    val r = size.minDimension * 0.34f
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xAAFFFFFF), Color(0x44FFD86B), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = r * 1.45f
                        ),
                        radius = r * 1.45f,
                        center = Offset(cx, cy)
                    )
                    // Glossy two-tone capsule ball
                    drawCircle(color = Color(0xFFFF76AD), radius = r, center = Offset(cx, cy))
                    drawArc(
                        color = Color(0xFFFFFDF5),
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - r, cy - r),
                        size = Size(r * 2f, r * 2f)
                    )
                    drawLine(
                        color = Color(0xFF5E341A),
                        start = Offset(cx - r, cy),
                        end = Offset(cx + r, cy),
                        strokeWidth = 6f
                    )
                    drawCircle(
                        color = Color(0xFF5E341A),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 6f)
                    )
                    drawCircle(color = Color(0xFFFFD83B), radius = r * 0.28f, center = Offset(cx, cy))
                    drawCircle(color = Color(0xFF5E341A), radius = r * 0.28f, center = Offset(cx, cy), style = Stroke(width = 4.5f))
                    // Specular gloss dot
                    drawCircle(color = Color(0x99FFFFFF), radius = r * 0.16f, center = Offset(cx - r * 0.35f, cy - r * 0.38f))
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = JellyPink,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.5.dp, ChocoOutline)
                            ) {
                                Text(
                                    "🍬 糖果扭蛋机",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                color = CreamCard,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.5.dp, ChocoOutline)
                            ) {
                                Text(
                                    "保底 ${profile.pityCounter}/${GachaPool.PITY_LIMIT} · 必出金品",
                                    color = JellyOrangeDark,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.fillMaxWidth(0.72f).padding(top = 4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "幸运糖果扭蛋",
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, fontSize = 21.sp)
                                )
                                Surface(
                                    color = Color(0xFFFFECEB),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.2.dp, Color(0xFFE63946))
                                ) {
                                    Text(
                                        "金装已移除·只在商店换",
                                        color = Color(0xFFD90429),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                "新增金色肉鸽天赋(局外携带) · 基础合成散件 · 永久祝福 · 炮塔皮肤",
                                color = ChocoMuted,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(top = 5.dp)
                            ) {
                                PoolPill("金色肉鸽天赋 10%(0.1)", Color(0xFFD97706))
                                PoolPill("散件装备 48%", JellyPurple)
                                PoolPill("永久祝福 30%", JellyGreenDark)
                                PoolPill("外观 12%", JellyOrangeDark)
                            }
                        }
                    }

                    // Pinned bottom pity bar + Gacha Pull Buttons (always visible!)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        LinearProgressIndicator(
                            progress = { (profile.pityCounter / GachaPool.PITY_LIMIT.toFloat()).coerceIn(0f, 1f) },
                            color = JellyOrange,
                            trackColor = Color(0xFFFFFFFF),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                                .border(1.2.dp, ChocoOutline, RoundedCornerShape(50))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CarrotJellyButton(
                                onClick = { onPullGacha(1) },
                                topColor = JellyBlue,
                                bottomColor = JellyBlueDark,
                                cornerRadius = 50.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("gacha_pull_1_button")
                            ) {
                                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "扭 1 次 · ${GachaPool.SINGLE_COST}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }
                            CarrotJellyButton(
                                onClick = { onPullGacha(10) },
                                topColor = JellyYellow,
                                bottomColor = JellyYellowDark,
                                cornerRadius = 50.dp,
                                modifier = Modifier
                                    .weight(1.22f)
                                    .height(48.dp)
                                    .testTag("gacha_pull_10_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ChocoInk, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "十连抽 · ${GachaPool.TEN_COST}",
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Right: Permanent Blessing List on warm cream cards
        Column(modifier = Modifier.weight(0.78f)) {
            Text(
                "永久糖果祝福 (${profile.totalPulls}抽)",
                color = ChocoInk,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                modifier = Modifier.padding(bottom = 6.dp)
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(PermBuffId.entries, key = { it.name }) { buff ->
                    val lv = permBuffs[buff] ?: 0
                    CarrotCreamCard(
                        containerColor = CreamCard,
                        borderColor = if (lv > 0) Color(buff.accentHex) else CreamBorder,
                        borderWidth = if (lv > 0) 1.8.dp else 1.2.dp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color(buff.accentHex))
                                    .border(1.2.dp, ChocoOutline.copy(alpha = 0.4f), RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("L$lv", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                            }
                            Spacer(Modifier.width(7.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    buff.displayName,
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                                Text(
                                    buff.descPerLevel,
                                    color = ChocoMuted,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                "$lv/${buff.maxLevel}",
                                color = if (lv > 0) JellyOrangeDark else ChocoMuted,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PoolPill(text: String, color: Color) {
    Surface(
        color = color,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.2.dp, ChocoOutline)
    ) {
        Text(
            text,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ShopTabContent(
    profile: PlayerProfileEntity,
    ownedSouls: List<MitamaSoul>,
    onSalvageAllDuplicateSkins: () -> Unit,
    onSalvageAllDuplicateOutfits: () -> Unit,
    onExchangeRandomGolden: () -> Unit,
    onExchangeMythic: () -> Unit,
    onExchangeSetGolden: (MitamaSet, Int?) -> Unit,
    onExchangeSpecificComponent: (MitamaSet) -> Unit,
    onUpgradeSoulToRadiant: (String) -> Unit,
    onBuyPlantFood: () -> Unit,
    onBuyLawnmower: () -> Unit,
    onBuyStormCharge: () -> Unit,
    onExchangeDiamondsForDust: () -> Unit,
    onExchangeDustForEssence: () -> Unit
) {
    var isComponentMode by remember { mutableStateOf(true) }
    var selectedComponent by remember { mutableStateOf(MitamaSet.COMP_SPATULA) }
    var selectedCompleted by remember { mutableStateOf(MitamaSet.INFINITY_EDGE) }

    val skinDups = profile.skinDuplicates()
    val outfitDups = profile.carrotOutfitDuplicates()
    val dupSkinCount = skinDups.values.sum()
    val dupOutfitCount = outfitDups.values.sum()
    val totalDupCount = dupSkinCount + dupOutfitCount
    val totalDupDust = skinDups.entries.sumOf { (s, c) -> s.rarity.salvageDust * c } +
        outfitDups.entries.sumOf { (id, c) -> com.example.game.CarrotOutfitCatalog.findById(id).rarity.salvageDust * c }
    val totalDupDia = skinDups.entries.sumOf { (s, c) -> s.rarity.salvageDiamonds * c } +
        outfitDups.entries.sumOf { (id, c) -> com.example.game.CarrotOutfitCatalog.findById(id).rarity.salvageDiamonds * c }

    val upgradableSouls = remember(ownedSouls) {
        ownedSouls.filter { !it.set.isComponent && !it.isRadiant }
    }
    var selectedUpgradeSoulId by remember(upgradableSouls) {
        mutableStateOf(upgradableSouls.firstOrNull()?.id)
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // LEFT COLUMN: Radiant Forge + Tactical Supplies + Duplicate Salvage + Currency Exchange
        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (totalDupCount > 0) {
                CarrotCreamCard(
                    containerColor = Color(0xFFFFF1C7),
                    borderColor = JellyOrangeDark,
                    borderWidth = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "可分解 $totalDupCount 件重复外观",
                                color = ChocoInk,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                "可得 +$totalDupDust 金晶 · +$totalDupDia 钻石",
                                color = JellyOrangeDark,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        CarrotJellyButton(
                            onClick = {
                                if (dupSkinCount > 0) onSalvageAllDuplicateSkins()
                                if (dupOutfitCount > 0) onSalvageAllDuplicateOutfits()
                            },
                            topColor = JellyOrange,
                            bottomColor = JellyOrangeDark,
                            cornerRadius = 12.dp,
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("shop_salvage_dups_button")
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("一键分解", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                        }
                    }
                }
            }

            // 1. ✨ 光明觉醒工坊 (Radiant Forge: Upgrade any owned completed gear to Radiant!)
            CarrotCreamCard(
                containerColor = Color(0xFFFFF7ED),
                borderColor = JellyOrangeDark,
                borderWidth = 2.dp,
                cornerRadius = 18.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("✨ 光明觉醒工坊", color = ChocoInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black))
                        Surface(color = JellyOrange, shape = RoundedCornerShape(50)) {
                            Text("80 金晶", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Text(
                        "将已有成装注入神圣星能，升级为【光明至臻版】(技能威力 ×1.50 倍)！",
                        color = ChocoMuted,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    if (upgradableSouls.isEmpty()) {
                        Surface(
                            color = Color(0xFFFFFDF5),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CreamBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "暂无待觉醒成装，请在右侧兑换散件合成神装后再来觉醒！",
                                color = ChocoMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    } else {
                        // Horizontal scrollable chips of upgradable gear
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            upgradableSouls.forEach { soul ->
                                val isSelected = soul.id == selectedUpgradeSoulId
                                Surface(
                                    onClick = { selectedUpgradeSoulId = soul.id },
                                    color = if (isSelected) JellyOrange else Color.White,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(if (isSelected) 2.dp else 1.2.dp, if (isSelected) ChocoOutline else Color(soul.set.colorHex)),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(soul.set.emoji, fontSize = 14.sp)
                                        Text(
                                            soul.set.displayName,
                                            color = if (isSelected) Color.White else ChocoInk,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                                        )
                                    }
                                }
                            }
                        }
                        CarrotJellyButton(
                            onClick = { selectedUpgradeSoulId?.let { onUpgradeSoulToRadiant(it) } },
                            enabled = profile.runeDust >= 80 && selectedUpgradeSoulId != null,
                            topColor = JellyOrange,
                            bottomColor = JellyOrangeDark,
                            cornerRadius = 12.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            val selSoul = upgradableSouls.firstOrNull { it.id == selectedUpgradeSoulId }
                            val label = if (profile.runeDust < 80) "金晶不足 (拥有${profile.runeDust}/80)"
                                else if (selSoul != null) "80金晶 觉醒【光明·${selSoul.set.displayName}】"
                                else "请先选择装备"
                            Text(label, color = if (profile.runeDust >= 80) Color.White else ChocoMuted, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            // 2. 🛡️ 高波救援战备特供 (Tactical High-Wave Supplies)
            CarrotCreamCard(
                containerColor = Color(0xFFF0FDF4),
                borderColor = JellyGreenDark,
                borderWidth = 2.dp,
                cornerRadius = 18.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🛡️ 高波救援战备特供", color = ChocoInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black))
                    Text("用于深渊高波次突围：快速补充能量豆、割草机与终极神雷！", color = ChocoMuted, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Plant Food
                        Surface(
                            onClick = onBuyPlantFood,
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, JellyGreenDark),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("🍬 能量豆+1", color = ChocoInk, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                                Text("25金晶", color = JellyGreenDark, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp))
                            }
                        }
                        // Lawnmower
                        Surface(
                            onClick = onBuyLawnmower,
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, JellyRedDark),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("🚜 割草机+1", color = ChocoInk, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                                Text("45金晶", color = JellyRedDark, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp))
                            }
                        }
                        // Storm Charge
                        Surface(
                            onClick = onBuyStormCharge,
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, JellyYellowDark),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("⚡ 神雷满充", color = ChocoInk, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                                Text("35金晶", color = JellyOrangeDark, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp))
                            }
                        }
                    }
                }
            }

            // 3. Currency conversions (Diamond -> Dust, Dust -> Essence)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CarrotCreamCard(containerColor = CreamCard, borderColor = JellyBlue, borderWidth = 1.8.dp, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("💎 钻石换金晶", color = ChocoInk, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black))
                        Text("120 钻 → 45 金晶", color = JellyBlueDark, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        CarrotJellyButton(
                            onClick = onExchangeDiamondsForDust,
                            enabled = profile.magatama >= 120,
                            topColor = JellyBlue,
                            bottomColor = JellyBlueDark,
                            cornerRadius = 12.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(if (profile.magatama >= 120) "立即兑换" else "钻石不足", color = if (profile.magatama >= 120) Color.White else ChocoMuted, fontWeight = FontWeight.Black)
                        }
                    }
                }
                CarrotCreamCard(containerColor = CreamCard, borderColor = JellyPurple, borderWidth = 1.8.dp, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("⭐ 金晶换星尘", color = ChocoInk, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black))
                        Text("40 金晶 → 120 星尘", color = JellyPurpleDark, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        CarrotJellyButton(
                            onClick = onExchangeDustForEssence,
                            enabled = profile.runeDust >= 40,
                            topColor = JellyPurple,
                            bottomColor = JellyPurpleDark,
                            cornerRadius = 12.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(if (profile.runeDust >= 40) "立即兑换" else "金晶不足", color = if (profile.runeDust >= 40) Color.White else ChocoMuted, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        // RIGHT COLUMN: Targeted Selection Emporium (Sub-tabs: 🍳 自选基础散件 (40金) vs 👑 自选二合一成装 (120金))
        val currentTarget = if (isComponentMode) selectedComponent else selectedCompleted
        val selAccent = Color(currentTarget.colorHex)

        CarrotCreamCard(
            containerColor = CreamPanel,
            borderColor = selAccent,
            borderWidth = 2.2.dp,
            cornerRadius = 20.dp,
            modifier = Modifier
                .weight(1.06f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Sub-tabs at top
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = { isComponentMode = true },
                        color = if (isComponentMode) JellyYellow else CreamCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(if (isComponentMode) 2.dp else 1.2.dp, if (isComponentMode) ChocoOutline else CreamBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🍳 自选基础散件 (40金)", color = ChocoInk, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black))
                        }
                    }
                    Surface(
                        onClick = { isComponentMode = false },
                        color = if (!isComponentMode) JellyOrange else CreamCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(if (!isComponentMode) 2.dp else 1.2.dp, if (!isComponentMode) ChocoOutline else CreamBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("👑 自选成装 (120金)", color = if (!isComponentMode) Color.White else ChocoInk, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black))
                        }
                    }
                }

                // Selected Item Detail & Buy CTA Header
                CarrotCreamCard(
                    containerColor = Color(0xFFFFFDF7),
                    borderColor = selAccent.copy(alpha = 0.7f),
                    borderWidth = 1.6.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(selAccent.copy(alpha = 0.16f))
                                .border(2.dp, selAccent, RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(currentTarget.emoji, fontSize = 23.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(currentTarget.displayName, color = ChocoInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                                Surface(
                                    color = if (isComponentMode) Color(0xFFE0F2FE) else Color(0xFFFFF1C7),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, if (isComponentMode) JellyBlueDark.copy(alpha = 0.5f) else JellyOrangeDark.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        if (isComponentMode) "散件·随心合" else "成装·纯技能",
                                        color = if (isComponentMode) JellyBlueDark else JellyOrangeDark,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                currentTarget.twoPieceDesc,
                                color = ChocoMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val cost = if (isComponentMode) 40 else 120
                        val canAfford = profile.runeDust >= cost
                        CarrotJellyButton(
                            onClick = {
                                if (isComponentMode) onExchangeSpecificComponent(selectedComponent)
                                else onExchangeSetGolden(selectedCompleted, null)
                            },
                            enabled = canAfford,
                            topColor = if (isComponentMode) JellyYellow else JellyOrange,
                            bottomColor = if (isComponentMode) JellyYellowDark else JellyOrangeDark,
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .widthIn(min = 96.dp)
                        ) {
                            Text(
                                if (canAfford) "${cost}金兑换" else "差${cost - profile.runeDust}金",
                                color = if (canAfford) (if (isComponentMode) ChocoInk else Color.White) else ChocoMuted,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                maxLines = 1
                            )
                        }
                    }
                }

                // Notice for gold equipment exchange exclusivity
                if (!isComponentMode) {
                    Surface(
                        color = Color(0xFFFFF9E6),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, JellyOrange.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "👑 卡池已移除金装备！全部 16 种成装神装已全部入驻商店，金晶随心兑换！",
                            color = JellyOrangeDark,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Grid of items: 8 components OR 16 completed items
                val itemsList = if (isComponentMode) MitamaSet.COMPONENTS else MitamaSet.COMPLETED
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(itemsList, key = { it.name }) { item ->
                        val active = if (isComponentMode) item == selectedComponent else item == selectedCompleted
                        val accent = Color(item.colorHex)
                        Surface(
                            onClick = {
                                if (isComponentMode) selectedComponent = item
                                else selectedCompleted = item
                            },
                            color = if (active) Color(0xFFFFF3C7) else Color(0xFFFFFDF7),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                if (active) 2.2.dp else 1.3.dp,
                                if (active) ChocoOutline else accent.copy(alpha = 0.45f)
                            ),
                            shadowElevation = if (active) 3.dp else 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(item.emoji, fontSize = 18.sp)
                                Text(
                                    item.displayName,
                                    color = if (active) JellyOrangeDark else ChocoInk,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (active) FontWeight.Black else FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
private fun ShopChestCard(
    emoji: String,
    badge: String,
    title: String,
    desc: String,
    currentDust: Int,
    costDust: Int,
    bgColor: Color,
    accentColor: Color,
    btnTop: Color,
    btnBottom: Color,
    btnTextColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canBuy = currentDust >= costDust
    CarrotCreamCard(
        containerColor = bgColor,
        borderColor = accentColor,
        borderWidth = 2.dp,
        cornerRadius = 18.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.85f))
                            .border(1.5.dp, accentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 18.sp)
                    }
                    Surface(
                        color = accentColor,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ChocoOutline)
                    ) {
                        Text(
                            badge,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1
                        )
                    }
                }
                Text(
                    title,
                    color = ChocoInk,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    maxLines = 1
                )
                Text(
                    desc,
                    color = ChocoMuted,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                LinearProgressIndicator(
                    progress = { (currentDust.toFloat() / costDust).coerceIn(0f, 1f) },
                    color = accentColor,
                    trackColor = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                )
            }

            Spacer(Modifier.height(6.dp))
            CarrotJellyButton(
                onClick = onClick,
                enabled = canBuy,
                topColor = btnTop,
                bottomColor = btnBottom,
                cornerRadius = 13.dp,
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Text(
                    if (canBuy) "$costDust 金晶兑换" else "$currentDust/$costDust 金晶",
                    color = if (canBuy) btnTextColor else ChocoMuted,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SkinsTabContent(
    profile: PlayerProfileEntity,
    onSelectSkin: (TowerSkinId) -> Unit,
    onSalvageDuplicateSkin: (TowerSkinId) -> Unit,
    onSalvageOwnedSkin: (TowerSkinId) -> Unit,
    onSalvageAllDuplicateSkins: () -> Unit,
    onSalvageExcessSkins: (TowerSkinRarity) -> Unit
) {
    val unlocked = profile.unlockedSkins()
    val active = profile.activeSkin()
    val dups = profile.skinDuplicates()
    val totalDup = dups.values.sum()
    val salvageableSkins = remember(unlocked, dups) {
        TowerSkinId.entries.filter { CosmeticSalvage.isTowerSkinSalvageable(profile, it) }
    }

    var filterMode by remember { mutableStateOf("ALL") } // "ALL", "OWNED", "SALVAGE"
    var confirmSalvageSkin by remember { mutableStateOf<TowerSkinId?>(null) }
    var showBatchSalvageDialog by remember { mutableStateOf(false) }

    val displayedSkins = remember(filterMode, unlocked, dups) {
        when (filterMode) {
            "OWNED" -> TowerSkinId.entries.filter { it in unlocked }
            "SALVAGE" -> TowerSkinId.entries.filter { CosmeticSalvage.isTowerSkinSalvageable(profile, it) }
            else -> TowerSkinId.entries
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Cosmetic Salvage Header Bar (always accessible for both duplicate & owned skin dismantling)
        CarrotCreamCard(
            containerColor = Color(0xFFFFF1C7),
            borderColor = if (totalDup > 0) JellyOrangeDark else CreamBorder,
            borderWidth = if (totalDup > 0) 2.dp else 1.4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "🎨 炮塔外观工坊 · 已解锁 ${unlocked.size}/${TowerSkinId.entries.size}",
                        color = ChocoInk,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        maxLines = 1
                    )
                    Text(
                        if (totalDup > 0) {
                            val sumDust = dups.entries.sumOf { (s, c) -> s.rarity.salvageDust * c }
                            val sumDia = dups.entries.sumOf { (s, c) -> s.rarity.salvageDiamonds * c }
                            "拥有 $totalDup 件重复外观，全部分解可得 +$sumDust 金晶 +$sumDia 钻石"
                        } else {
                            "不常用的非默认炮塔皮肤也可点击「拆分」换取金晶与钻石！"
                        },
                        color = ChocoMuted,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (totalDup > 0) {
                    CarrotJellyButton(
                        onClick = onSalvageAllDuplicateSkins,
                        topColor = JellyOrange,
                        bottomColor = JellyOrangeDark,
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("skins_salvage_all_dups_button")
                    ) {
                        Text("一键拆重复", color = Color.White, fontWeight = FontWeight.Black, maxLines = 1)
                    }
                }
                CarrotJellyButton(
                    onClick = { showBatchSalvageDialog = true },
                    topColor = JellyRed,
                    bottomColor = JellyRedDark,
                    cornerRadius = 12.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("skins_batch_salvage_button")
                ) {
                    Icon(Icons.Rounded.ContentCut, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("批量拆分", color = Color.White, fontWeight = FontWeight.Black, maxLines = 1)
                }
            }
        }

        // Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                Triple("ALL", "全部(${TowerSkinId.entries.size})", JellyBlue),
                Triple("OWNED", "已拥有(${unlocked.size})", JellyGreen),
                Triple("SALVAGE", "✂️ 可拆分(${salvageableSkins.size})", JellyRed)
            ).forEach { (key, label, color) ->
                val isSel = filterMode == key
                Surface(
                    onClick = { filterMode = key },
                    color = if (isSel) color else CreamCard,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(if (isSel) 2.dp else 1.4.dp, if (isSel) ChocoOutline else color.copy(alpha = 0.65f)),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        label,
                        color = if (isSel) Color.White else ChocoInk,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        maxLines = 1
                    )
                }
            }
        }

        if (displayedSkins.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "暂无可拆分的炮塔外观，去扭蛋机抽取更多皮肤吧！",
                    color = ChocoMuted,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(displayedSkins, key = { it.name }) { skin ->
                    val isOwned = skin in unlocked
                    val isEquipped = skin == active
                    val dupCount = dups[skin] ?: 0
                    val canSalvage = CosmeticSalvage.isTowerSkinSalvageable(profile, skin)
                    CarrotCreamCard(
                        onClick = { onSelectSkin(skin) },
                        containerColor = if (isEquipped) Color(0xFFE3FCE7) else CreamCard,
                        borderColor = when {
                            isEquipped -> JellyGreenDark
                            dupCount > 0 -> JellyOrangeDark
                            else -> skin.rarity.color.copy(alpha = if (isOwned) 0.9f else 0.45f)
                        },
                        borderWidth = if (isEquipped || dupCount > 0) 2.2.dp else 1.5.dp,
                        modifier = Modifier.testTag("skin_card_${skin.name}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val s = size.minDimension * 0.68f
                                    if (skin.glowHex != 0L) {
                                        drawCircle(
                                            color = Color(skin.glowHex).copy(alpha = 0.35f),
                                            radius = s * 0.68f,
                                            center = Offset(cx, cy),
                                            style = Stroke(width = 3.5f)
                                        )
                                    }
                                    drawRoundRect(
                                        color = Color(skin.baseHex),
                                        topLeft = Offset(cx - s / 2f, cy - s / 2f),
                                        size = Size(s, s),
                                        cornerRadius = CornerRadius(if (skin.hasCrownRim) 18f else 12f, if (skin.hasCrownRim) 18f else 12f)
                                    )
                                    val plate = if (skin == TowerSkinId.DEFAULT) Color(0xFF3F5164) else Color(skin.plateHex)
                                    val acc = if (skin == TowerSkinId.DEFAULT) Color(0xFFE6C27A) else Color(skin.accentHex)
                                    if (skin.hasCrownRim) {
                                        drawRoundRect(
                                            color = acc,
                                            topLeft = Offset(cx - s / 2f, cy - s / 2f),
                                            size = Size(s, s),
                                            cornerRadius = CornerRadius(18f, 18f),
                                            style = Stroke(width = 2.5f)
                                        )
                                    }
                                    drawRoundRect(
                                        color = plate,
                                        topLeft = Offset(cx - s * 0.36f, cy - s * 0.36f),
                                        size = Size(s * 0.72f, s * 0.72f),
                                        cornerRadius = CornerRadius(10f, 10f)
                                    )
                                    drawCircle(color = acc, radius = s * 0.19f, center = Offset(cx, cy))
                                    if (skin.hasOrbitSparks) {
                                        for (i in 0 until 3) {
                                            val ang = i * (2f * PI.toFloat() / 3f)
                                            drawCircle(
                                                color = acc,
                                                radius = 4.5f,
                                                center = Offset(cx + cos(ang) * s * 0.56f, cy + sin(ang) * s * 0.56f)
                                            )
                                        }
                                    }
                                }
                                if (!isOwned) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xAA4A2A16)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = "未解锁", tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                } else if (dupCount > 0) {
                                    Surface(
                                        color = JellyRed,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.2.dp, Color.White),
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        Text(
                                            "×$dupCount",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = skin.rarity.color, shape = RoundedCornerShape(4.dp)) {
                                    Text(
                                        skin.rarity.label,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    skin.displayName,
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }
                            Text(
                                skin.desc,
                                color = ChocoMuted,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = when {
                                        isEquipped -> JellyGreen
                                        isOwned -> JellyYellow
                                        else -> Color(0xFFEDE0C8)
                                    },
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, ChocoOutline.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        when {
                                            isEquipped -> "使用中"
                                            isOwned -> "装备"
                                            else -> "扭蛋获取"
                                        },
                                        color = when {
                                            isEquipped -> Color.White
                                            isOwned -> ChocoInk
                                            else -> ChocoMuted
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                if (canSalvage) {
                                    Surface(
                                        onClick = {
                                            if (dupCount > 0) {
                                                onSalvageDuplicateSkin(skin)
                                            } else {
                                                confirmSalvageSkin = skin
                                            }
                                        },
                                        color = if (dupCount > 0) JellyOrangeDark else JellyRed,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, ChocoOutline),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("skin_salvage_${skin.name}")
                                    ) {
                                        Text(
                                            if (dupCount > 0) "拆重复+${skin.rarity.salvageDust}金" else "拆+${skin.rarity.salvageDust}金",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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

    confirmSalvageSkin?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmSalvageSkin = null },
            containerColor = CreamPanel,
            title = {
                Text("确认拆分【${target.displayName}】？", color = ChocoInk, fontWeight = FontWeight.Black)
            },
            text = {
                val activeNote = if (target == active) "\n当前正在使用该皮肤，拆分后将自动切回【阳光原木】。" else ""
                Text(
                    "该炮塔皮肤目前仅此 1 件，拆分后将返还：+${target.rarity.salvageDust} 金晶、+${target.rarity.salvageDiamonds} 钻石。$activeNote",
                    color = ChocoInk
                )
            },
            confirmButton = {
                CarrotJellyButton(
                    onClick = {
                        confirmSalvageSkin = null
                        onSalvageOwnedSkin(target)
                    },
                    topColor = JellyRed,
                    bottomColor = JellyRedDark,
                    cornerRadius = 12.dp,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("确认拆分", color = Color.White, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmSalvageSkin = null },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("保留外观", color = ChocoMuted, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showBatchSalvageDialog) {
        val finePreview = remember(profile) { CosmeticSalvage.salvageExcessSkins(profile, TowerSkinRarity.FINE) }
        val rarePreview = remember(profile) { CosmeticSalvage.salvageExcessSkins(profile, TowerSkinRarity.RARE) }
        AlertDialog(
            onDismissRequest = { showBatchSalvageDialog = false },
            containerColor = CreamPanel,
            title = {
                Text("✂️ 炮塔外观批量拆分", color = ChocoInk, fontWeight = FontWeight.Black)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "自动保留「阳光原木」与「正在使用的皮肤」，将闲置皮肤拆分为金晶与钻石：",
                        color = ChocoMuted,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                    CarrotJellyButton(
                        onClick = {
                            showBatchSalvageDialog = false
                            onSalvageExcessSkins(TowerSkinRarity.FINE)
                        },
                        enabled = finePreview != null,
                        topColor = JellyOrange,
                        bottomColor = JellyOrangeDark,
                        cornerRadius = 14.dp,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            if (finePreview != null) {
                                "拆全部重复 + 闲置良品(${finePreview.salvagedCount}件)：+${finePreview.dustGained}金 +${finePreview.diamondsGained}钻"
                            } else {
                                "暂无重复或闲置良品皮肤"
                            },
                            color = if (finePreview != null) Color.White else ChocoMuted,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    CarrotJellyButton(
                        onClick = {
                            showBatchSalvageDialog = false
                            onSalvageExcessSkins(TowerSkinRarity.RARE)
                        },
                        enabled = rarePreview != null,
                        topColor = JellyRed,
                        bottomColor = JellyRedDark,
                        cornerRadius = 14.dp,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            if (rarePreview != null) {
                                "拆全部重复 + 闲置稀有及以下(${rarePreview.salvagedCount}件)：+${rarePreview.dustGained}金 +${rarePreview.diamondsGained}钻"
                            } else {
                                "暂无重复或闲置稀有及以下皮肤"
                            },
                            color = if (rarePreview != null) Color.White else ChocoMuted,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showBatchSalvageDialog = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("关闭", color = ChocoInk, fontWeight = FontWeight.Black)
                }
            }
        )
    }
}

@Composable
private fun AchievementsTabContent(
    profile: PlayerProfileEntity,
    onClaim: (AchievementId) -> Unit
) {
    val claimed = profile.claimedAchievements()
    val doneCount = AchievementId.entries.count { profile.achievementProgress(it) >= it.target }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            CarrotCreamCard(
                containerColor = Color(0xFFFFF6DB),
                borderColor = JellyYellowDark,
                borderWidth = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(JellyYellow)
                            .border(1.8.dp, ChocoOutline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChocoInk, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("成就总进度", color = ChocoInk, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
                        Text(
                            "已达成 $doneCount / ${AchievementId.entries.size} · 已领取 ${claimed.size}",
                            color = ChocoMuted,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        items(AchievementId.entries, key = { it.name }) { ach ->
            val progress = profile.achievementProgress(ach).coerceAtMost(ach.target)
            val isDone = progress >= ach.target
            val isClaimed = ach in claimed

            CarrotCreamCard(
                containerColor = if (isDone && !isClaimed) Color(0xFFFFF7D6) else CreamCard,
                borderColor = if (isDone && !isClaimed) JellyOrangeDark else Color(ach.accentHex).copy(alpha = 0.65f),
                borderWidth = if (isDone && !isClaimed) 2.2.dp else 1.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                ach.displayName,
                                color = ChocoInk,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "+${ach.rewardMagatama}钻石 +${ach.rewardEssence}星尘",
                                color = JellyOrangeDark,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                            )
                        }
                        Text(ach.desc, color = ChocoMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { progress.toFloat() / ach.target.coerceAtLeast(1) },
                                color = if (isDone) Jade else Color(ach.accentHex),
                                trackColor = Color(0xFFEDE0C8),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "$progress/${ach.target}",
                                color = ChocoInk,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    when {
                        isClaimed -> Icon(Icons.Rounded.CheckCircle, contentDescription = "已领取", tint = Jade, modifier = Modifier.size(30.dp))
                        isDone -> CarrotJellyButton(
                            onClick = { onClaim(ach) },
                            topColor = JellyYellow,
                            bottomColor = JellyYellowDark,
                            cornerRadius = 12.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .widthIn(min = 72.dp)
                                .testTag("claim_ach_${ach.name}")
                        ) {
                            Text("领取", color = ChocoInk, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black), maxLines = 1)
                        }
                        else -> Surface(color = Color(0xFFF0E4CE), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                "进行中",
                                color = ChocoMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun GachaResultsDialog(
    results: List<GachaPullResult>,
    onDismiss: () -> Unit,
    onPullAgain: () -> Unit,
    title: String? = null,
    showPullAgainButton: Boolean = true
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xF64ECBFF), Color(0xF6FFF3D4), Color(0xF6B8F2A6))
                    )
                )
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CreamPanel,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(2.dp, ChocoOutline)
                    ) {
                        Text(
                            title ?: "🎉 扭蛋获得 · ${results.size} 连",
                            color = ChocoInk,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        color = CreamCard,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, ChocoOutline)
                    ) {
                        Text(
                            "金卡=金色肉鸽天赋/外观 · 蓝卡=散件",
                            color = ChocoMuted,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                // Bright Candy Capsule Result Cards
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    results.forEach { r ->
                        val outfit = r.carrotOutfitId?.let { com.example.game.CarrotOutfitCatalog.findById(it) }
                        val isGold = r.kind == GachaItemKind.GOLDEN_RELIC ||
                            r.kind == GachaItemKind.TOWER_SKIN ||
                            (outfit != null && (outfit.rarity == com.example.game.TowerSkinRarity.EPIC || outfit.rarity == com.example.game.TowerSkinRarity.MYTHIC)) ||
                            (r.soul?.rarity?.stars ?: 0) >= 5
                        val isPurple = !isGold && (r.kind == GachaItemKind.PERM_BUFF || outfit?.rarity == com.example.game.TowerSkinRarity.RARE || (r.soul?.rarity?.stars ?: 0) == 4)
                        val borderCol = when {
                            isGold -> JellyYellowDark
                            isPurple -> JellyPurpleDark
                            else -> JellyBlueDark
                        }
                        val cardBg = when {
                            isGold -> listOf(Color(0xFFFFF5B8), Color(0xFFFFD86B))
                            isPurple -> listOf(Color(0xFFF3E5FF), Color(0xFFDAB8FF))
                            else -> listOf(Color(0xFFE5F7FF), Color(0xFFB5EAFF))
                        }
                        val labelText = when (r.kind) {
                            GachaItemKind.GOLDEN_RELIC -> "金色天赋"
                            GachaItemKind.MITAMA -> r.soul?.tierLabel ?: "装备散件"
                            else -> r.kind.label
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(if (isGold) 2.6.dp else 1.8.dp, borderCol),
                            color = Color.Transparent,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .then(if (results.size == 1) Modifier.width(172.dp) else Modifier.weight(1f))
                                .height(if (results.size == 1) 220.dp else 196.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(cardBg))
                                    .padding(horizontal = 4.dp, vertical = 10.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        color = borderCol,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            labelText,
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        val soulEmoji = r.soul?.set?.emoji
                                        if (r.kind == GachaItemKind.GOLDEN_RELIC) {
                                            Text(r.relic?.emoji ?: "✨", fontSize = if (results.size == 1) 44.sp else 26.sp)
                                        } else if (outfit != null) {
                                            CarrotOutfitPreview(
                                                outfit = outfit,
                                                modifier = Modifier.size(if (results.size == 1) 82.dp else 54.dp),
                                                showPropBadge = results.size <= 3
                                            )
                                        } else if (soulEmoji != null) {
                                            Text(soulEmoji, fontSize = if (results.size == 1) 44.sp else 26.sp)
                                        } else {
                                            Icon(
                                                when (r.kind) {
                                                    GachaItemKind.GOLDEN_RELIC -> Icons.Rounded.EmojiEvents
                                                    GachaItemKind.TOWER_SKIN, GachaItemKind.CARROT_OUTFIT -> Icons.Rounded.Palette
                                                    GachaItemKind.PERM_BUFF -> Icons.Rounded.AutoAwesome
                                                    GachaItemKind.MITAMA -> Icons.Rounded.Diamond
                                                },
                                                contentDescription = null,
                                                tint = borderCol,
                                                modifier = Modifier.size(if (results.size == 1) 44.dp else 26.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            r.soul?.set?.displayName ?: r.title,
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = if (results.size == 1) 15.sp else 10.sp,
                                                fontWeight = FontWeight.Black
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (results.size <= 3) {
                                            Text(
                                                r.soul?.summaryLine() ?: r.subtitle,
                                                color = ChocoMuted,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                modifier = Modifier.padding(top = 3.dp)
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.Center) {
                                        val starCnt = when {
                                            isGold -> 5
                                            isPurple -> 4
                                            else -> 3
                                        }
                                        repeat(starCnt) {
                                            Icon(
                                                Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = if (isGold) JellyOrangeDark else borderCol,
                                                modifier = Modifier.size(if (results.size == 1) 16.dp else 10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Glossy Candy Action Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CarrotJellyButton(
                        onClick = onDismiss,
                        topColor = JellyGreen,
                        bottomColor = JellyGreenDark,
                        cornerRadius = 50.dp,
                        modifier = Modifier
                            .width(if (showPullAgainButton) 156.dp else 210.dp)
                            .height(48.dp)
                    ) {
                        Text(
                            if (showPullAgainButton) "收下!" else "开心收下!",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                        )
                    }
                    if (showPullAgainButton) {
                        CarrotJellyButton(
                            onClick = onPullAgain,
                            topColor = JellyOrange,
                            bottomColor = JellyOrangeDark,
                            cornerRadius = 50.dp,
                            modifier = Modifier
                                .width(176.dp)
                                .height(48.dp)
                        ) {
                            Text(
                                if (results.size >= 10) "再来十连!" else "再扭一次!",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                            )
                        }
                    }
                }
            }
        }
    }
}
