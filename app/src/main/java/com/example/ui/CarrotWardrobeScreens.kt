package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProfileEntity
import com.example.game.ApparelCategory
import com.example.game.CarrotApparelCatalog
import com.example.game.CarrotApparelItem
import com.example.game.CarrotOutfit
import com.example.game.CarrotOutfitCatalog
import com.example.game.CarrotOutfitGachaPool
import com.example.game.CarrotOutfitTheme
import com.example.game.CosmeticSalvage
import com.example.game.TowerSkinRarity
import com.example.ui.theme.FantasyWardrobePalette.Ink
import com.example.ui.theme.FantasyWardrobePalette.MutedInk
import com.example.ui.theme.FantasyWardrobePalette.Border
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.FantasyWardrobePalette.Paper
import com.example.ui.theme.FantasyWardrobePalette.Cream
import com.example.ui.theme.FantasyWardrobePalette.Sky
import com.example.ui.theme.FantasyWardrobePalette.SkyDeep
import com.example.ui.theme.JellyGreen
import com.example.ui.theme.JellyGreenDark
import com.example.ui.theme.JellyOrange
import com.example.ui.theme.JellyOrangeDark
import com.example.ui.theme.FantasyWardrobePalette.Rose
import com.example.ui.theme.FantasyWardrobePalette.RoseDeep
import com.example.ui.theme.FantasyWardrobePalette.Lavender
import com.example.ui.theme.FantasyWardrobePalette.Lavender
import com.example.ui.theme.JellyRed
import com.example.ui.theme.JellyRedDark
import com.example.ui.theme.JellyYellow
import com.example.ui.theme.JellyYellowDark
import kotlinx.coroutines.delay

/**
 * 奇迹暖暖式衣服配件大混池 (Grand Apparel Mix Gacha Pool)
 */
@Composable
fun CarrotOutfitGachaContent(
    profile: PlayerProfileEntity,
    onPullOutfitGacha: (Int) -> Unit,
    onOpenWardrobe: (() -> Unit)? = null
) {
    val ownedIds = profile.unlockedCarrotOutfitIds()
    val totalPieces = remember(ownedIds) {
        CarrotApparelCatalog.ALL_ITEMS.count { CarrotApparelCatalog.isItemUnlocked(ownedIds, it.id) }
    }
    val featured = remember {
        listOf(
            CarrotOutfitCatalog.findById("maid_1"),
            CarrotOutfitCatalog.findById("swim_3"),
            CarrotOutfitCatalog.findById("det_1"),
            CarrotOutfitCatalog.findById("scifi_10")
        )
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left: Featured Apparel Mix Pool Showcase
        Surface(
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, FantasyWardrobePalette.Border),
            color = Color.Transparent,
            shadowElevation = 8.dp,
            modifier = Modifier
                .weight(1.26f)
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(FantasyWardrobePalette.Cream, Color(0xFFF5E8F0), Color(0xFFE3F0EC))
                        )
                    )
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Header Pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = FantasyWardrobePalette.Rose,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, FantasyWardrobePalette.Border)
                            ) {
                                Text(
                                    "👗 暖暖衣服大混池 · 300+件配件",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                color = FantasyWardrobePalette.Paper,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, FantasyWardrobePalette.Border)
                            ) {
                                Text(
                                    "保底 ${profile.outfitPityCounter}/${CarrotOutfitGachaPool.PITY_LIMIT} · 必出绝/极品",
                                    color = FantasyWardrobePalette.RoseDeep,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        // Featured Live Dressed-Up Carrots Row
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                featured.forEachIndexed { idx, outfit ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CarrotOutfitPreview(
                                            outfit = outfit,
                                            modifier = Modifier.size(if (idx == 3) 64.dp else 54.dp),
                                            tick = idx * 8L
                                        )
                                        Surface(
                                            color = outfit.rarity.color,
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, FantasyWardrobePalette.Border)
                                        ) {
                                            Text(
                                                outfit.theme.label,
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "👒 头部发饰 · 👗 时尚华服 · 🪄 随身手持 · ✨ 气场光环 · 🎁 整套大奖！",
                                color = FantasyWardrobePalette.Ink,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "衣服配件自由混搭 · 已收集 $totalPieces 件暖暖单品 · 出金 3.0%",
                                color = FantasyWardrobePalette.MutedInk,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    // Bottom Pinned Pity Bar + Single / 10-Pull Buttons
                    Column(modifier = Modifier.fillMaxWidth()) {
                        LinearProgressIndicator(
                            progress = { (profile.outfitPityCounter / CarrotOutfitGachaPool.PITY_LIMIT.toFloat()).coerceIn(0f, 1f) },
                            color = FantasyWardrobePalette.Rose,
                            trackColor = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CarrotJellyButton(
                                onClick = { onPullOutfitGacha(1) },
                                topColor = FantasyWardrobePalette.Sky,
                                bottomColor = FantasyWardrobePalette.SkyDeep,
                                cornerRadius = 50.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("outfit_pull_1_button")
                            ) {
                                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "单抽 · ${CarrotOutfitGachaPool.SINGLE_COST}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }
                            CarrotJellyButton(
                                onClick = { onPullOutfitGacha(10) },
                                topColor = FantasyWardrobePalette.Rose,
                                bottomColor = FantasyWardrobePalette.RoseDeep,
                                cornerRadius = 50.dp,
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("outfit_pull_10_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "大混池十连 · ${CarrotOutfitGachaPool.TEN_COST}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }
                            if (onOpenWardrobe != null) {
                                CarrotJellyButton(
                                    onClick = onOpenWardrobe,
                                    topColor = JellyYellow,
                                    bottomColor = JellyYellowDark,
                                    cornerRadius = 50.dp,
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("gacha_to_wardrobe_button")
                                ) {
                                    Text(
                                        "🥕 去衣柜配装",
                                        color = FantasyWardrobePalette.Ink,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Right: 5 Modular Category Showcase
        Column(modifier = Modifier.weight(0.74f)) {
            Text(
                "奇迹暖暖混搭配件库",
                color = FantasyWardrobePalette.Ink,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                modifier = Modifier.padding(bottom = 6.dp)
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                ApparelCategory.entries.forEach { cat ->
                    val catItems = when (cat) {
                        ApparelCategory.HAT -> CarrotApparelCatalog.HATS
                        ApparelCategory.DRESS -> CarrotApparelCatalog.DRESSES
                        ApparelCategory.PROP -> CarrotApparelCatalog.PROPS
                        ApparelCategory.AURA -> CarrotApparelCatalog.AURAS
                        ApparelCategory.SET -> CarrotApparelCatalog.SETS
                    }
                    val gotCount = catItems.count { CarrotApparelCatalog.isItemUnlocked(ownedIds, it.id) }
                    val total = catItems.size
                    item(key = cat.name) {
                        CarrotFantasyWardrobePalette.Paper(
                            containerColor = FantasyWardrobePalette.Paper,
                            borderColor = when (cat) {
                                ApparelCategory.HAT -> FantasyWardrobePalette.RoseDeep
                                ApparelCategory.DRESS -> FantasyWardrobePalette.SkyDeep
                                ApparelCategory.PROP -> JellyOrangeDark
                                ApparelCategory.AURA -> FantasyWardrobePalette.Lavender
                                ApparelCategory.SET -> JellyGreenDark
                            },
                            borderWidth = 1.6.dp,
                            cornerRadius = 14.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cat.emoji, fontSize = 20.sp)
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        cat.label,
                                        color = FantasyWardrobePalette.Ink,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                    )
                                    LinearProgressIndicator(
                                        progress = { if (total > 0) gotCount / total.toFloat() else 0f },
                                        color = when (cat) {
                                            ApparelCategory.HAT -> FantasyWardrobePalette.Rose
                                            ApparelCategory.DRESS -> FantasyWardrobePalette.Sky
                                            ApparelCategory.PROP -> JellyOrange
                                            ApparelCategory.AURA -> FantasyWardrobePalette.Lavender
                                            ApparelCategory.SET -> JellyGreen
                                        },
                                        trackColor = Color(0xFFEDE0C8),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 3.dp)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "$gotCount/$total",
                                    color = if (gotCount > 0) FantasyWardrobePalette.RoseDeep else FantasyWardrobePalette.MutedInk,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 奇迹暖暖式独立萝卜衣柜（Slotted Mix-and-Match Dressing Room）
 * 头部、服装、随身道具、气场光环四大部位自由拆支配装，亦有一键整套换装与外观拆分工坊！
 */
@Composable
fun CarrotWardrobeContent(
    profile: PlayerProfileEntity,
    onSelectCarrotOutfit: (String) -> Unit,
    onEquipMix: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onSalvageDuplicateOutfit: (String) -> Unit,
    onSalvageOwnedOutfit: (String) -> Unit = {},
    onSalvageAllDuplicateOutfits: () -> Unit,
    onSalvageExcessOutfits: (TowerSkinRarity) -> Unit = {},
    onOpenOutfitGacha: () -> Unit = {}
) {
    val ownedIds = profile.unlockedCarrotOutfitIds()
    val activeId = profile.activeCarrotOutfitId
    val dups = profile.carrotOutfitDuplicates()
    val totalDup = dups.values.sum()

    // Parse the equipped mix into 4 constituent slot IDs
    val equippedParts = remember(activeId) { CarrotApparelCatalog.parseMixId(activeId) }

    // Live dress-up state in the dressing room stage
    var currentHatId by remember(activeId) { mutableStateOf(equippedParts.hatId) }
    var currentDressId by remember(activeId) { mutableStateOf(equippedParts.dressId) }
    var currentPropId by remember(activeId) { mutableStateOf(equippedParts.propId) }
    var currentAuraId by remember(activeId) { mutableStateOf(equippedParts.auraId) }

    // Active category subtab (HAT, DRESS, PROP, AURA, SET)
    var selectedCategory by remember { mutableStateOf(ApparelCategory.DRESS) }
    var filterKey by remember { mutableStateOf<String?>(null) } // null = 全部, "OWNED" = 已拥有, "SALVAGE" = 可拆分, or Theme name

    var confirmSalvageItem by remember { mutableStateOf<CarrotApparelItem?>(null) }
    var showBatchSalvageDialog by remember { mutableStateOf(false) }

    var animTick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(80L)
            animTick++
        }
    }

    // Assemble the live preview outfit from the 4 slot selections
    val currentMixId = remember(currentHatId, currentDressId, currentPropId, currentAuraId) {
        CarrotApparelCatalog.createMixId(currentHatId, currentDressId, currentPropId, currentAuraId)
    }
    val previewOutfit = remember(currentMixId) {
        CarrotApparelCatalog.assembleFromMixId(currentMixId)
    }

    val currentHatItem = remember(currentHatId) { CarrotApparelCatalog.findItem(currentHatId) ?: CarrotApparelCatalog.DEFAULT_HAT }
    val currentDressItem = remember(currentDressId) { CarrotApparelCatalog.findItem(currentDressId) ?: CarrotApparelCatalog.DEFAULT_DRESS }
    val currentPropItem = remember(currentPropId) { CarrotApparelCatalog.findItem(currentPropId) ?: CarrotApparelCatalog.DEFAULT_PROP }
    val currentAuraItem = remember(currentAuraId) { CarrotApparelCatalog.findItem(currentAuraId) ?: CarrotApparelCatalog.DEFAULT_AURA }

    val isEquipped = activeId == currentMixId ||
        (activeId == CarrotOutfitCatalog.DEFAULT_ID &&
            currentHatId == CarrotApparelCatalog.DEFAULT_HAT_ID &&
            currentDressId == CarrotApparelCatalog.DEFAULT_DRESS_ID &&
            currentPropId == CarrotApparelCatalog.DEFAULT_PROP_ID &&
            currentAuraId == CarrotApparelCatalog.DEFAULT_AURA_ID)

    val currentCategoryItems = remember(selectedCategory) {
        when (selectedCategory) {
            ApparelCategory.HAT -> CarrotApparelCatalog.HATS
            ApparelCategory.DRESS -> CarrotApparelCatalog.DRESSES
            ApparelCategory.PROP -> CarrotApparelCatalog.PROPS
            ApparelCategory.AURA -> CarrotApparelCatalog.AURAS
            ApparelCategory.SET -> CarrotApparelCatalog.SETS
        }
    }

    val filtered = remember(currentCategoryItems, filterKey, ownedIds, dups) {
        when (filterKey) {
            null -> currentCategoryItems
            "OWNED" -> currentCategoryItems.filter { CarrotApparelCatalog.isItemUnlocked(ownedIds, it.id) }
            "SALVAGE" -> currentCategoryItems.filter { CosmeticSalvage.isCarrotOutfitSalvageable(profile, it.id) }
            else -> currentCategoryItems.filter { it.theme.name == filterKey }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ==========================================
        // LEFT: Miracle Nikki Style Live Dressing Stage
        // ==========================================
        CarrotFantasyWardrobePalette.Paper(
            containerColor = FantasyWardrobePalette.Paper,
            borderColor = FantasyWardrobePalette.Border,
            borderWidth = 1.2.dp,
            cornerRadius = 22.dp,
            modifier = Modifier
                .weight(0.38f)
                .fillMaxHeight()
                .testTag("miracle_nikki_dressing_stage")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Stage Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = FantasyWardrobePalette.Rose,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.2.dp, FantasyWardrobePalette.Border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Checkroom, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            Text(
                                "奇迹暖暖 · 试衣台",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                            )
                        }
                    }
                    Surface(
                        color = previewOutfit.rarity.color,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, FantasyWardrobePalette.Border)
                    ) {
                        Text(
                            previewOutfit.rarity.label,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                // Interactive Dressed Carrot Model
                Box(
                    modifier = Modifier
                        .size(132.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(previewOutfit.primaryHex).copy(alpha = 0.22f), Color(0xFFFFFAED))
                            )
                        )
                        .border(1.5.dp, FantasyWardrobePalette.Border, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CarrotOutfitPreview(
                        outfit = previewOutfit,
                        modifier = Modifier.size(102.dp),
                        tick = animTick,
                        showPropBadge = true
                    )
                }

                // Active 4 Slot Mini-Badges (Clicking any jumps directly to that category!)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        WardrobeSlotPill(
                            slot = "👒 头部",
                            name = currentHatItem.name,
                            active = selectedCategory == ApparelCategory.HAT,
                            accentColor = FantasyWardrobePalette.Rose,
                            modifier = Modifier.weight(1f)
                        ) { selectedCategory = ApparelCategory.HAT }

                        WardrobeSlotPill(
                            slot = "👗 服装",
                            name = currentDressItem.name,
                            active = selectedCategory == ApparelCategory.DRESS,
                            accentColor = FantasyWardrobePalette.Sky,
                            modifier = Modifier.weight(1f)
                        ) { selectedCategory = ApparelCategory.DRESS }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        WardrobeSlotPill(
                            slot = "🪄 随身",
                            name = "${currentPropItem.iconEmoji} ${currentPropItem.name.take(4)}",
                            active = selectedCategory == ApparelCategory.PROP,
                            accentColor = JellyOrange,
                            modifier = Modifier.weight(1f)
                        ) { selectedCategory = ApparelCategory.PROP }

                        WardrobeSlotPill(
                            slot = "✨ 特效",
                            name = currentAuraItem.name,
                            active = selectedCategory == ApparelCategory.AURA,
                            accentColor = FantasyWardrobePalette.Lavender,
                            modifier = Modifier.weight(1f)
                        ) { selectedCategory = ApparelCategory.AURA }
                    }
                }

                // Dressing Room Primary Action Controls
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Equip / Current status button
                    CarrotJellyButton(
                        onClick = {
                            onEquipMix(currentHatId, currentDressId, currentPropId, currentAuraId)
                        },
                        enabled = !isEquipped,
                        topColor = if (isEquipped) JellyGreen else FantasyWardrobePalette.Rose,
                        bottomColor = if (isEquipped) JellyGreenDark else FantasyWardrobePalette.RoseDeep,
                        cornerRadius = 14.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("wardrobe_save_mix_button")
                    ) {
                        Icon(if (isEquipped) Icons.Rounded.Check else Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (isEquipped) "正在穿戴这套混搭" else "换上这套暖暖混搭",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            maxLines = 1
                        )
                    }

                    // Utility row: Randomize + Reset to Classic
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CarrotJellyButton(
                            onClick = {
                                // Random Miracle Nikki mix from unlocked wardrobe
                                val unlockedHats = CarrotApparelCatalog.HATS.filter { CarrotApparelCatalog.isItemUnlocked(ownedIds, it.id) }
                                val unlockedDresses = CarrotApparelCatalog.DRESSES.filter { CarrotApparelCatalog.isItemUnlocked(ownedIds, it.id) }
                                val unlockedProps = CarrotApparelCatalog.PROPS.filter { CarrotApparelCatalog.isItemUnlocked(ownedIds, it.id) }
                                val unlockedAuras = CarrotApparelCatalog.AURAS.filter { CarrotApparelCatalog.isItemUnlocked(ownedIds, it.id) }
                                currentHatId = unlockedHats.random().id
                                currentDressId = unlockedDresses.random().id
                                currentPropId = unlockedProps.random().id
                                currentAuraId = unlockedAuras.random().id
                            },
                            topColor = JellyYellow,
                            bottomColor = JellyYellowDark,
                            cornerRadius = 12.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wardrobe_random_mix_button")
                        ) {
                            Icon(Icons.Rounded.Casino, contentDescription = null, tint = FantasyWardrobePalette.Ink, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("随机混搭", color = FantasyWardrobePalette.Ink, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                        }

                        CarrotJellyButton(
                            onClick = {
                                currentHatId = CarrotApparelCatalog.DEFAULT_HAT_ID
                                currentDressId = CarrotApparelCatalog.DEFAULT_DRESS_ID
                                currentPropId = CarrotApparelCatalog.DEFAULT_PROP_ID
                                currentAuraId = CarrotApparelCatalog.DEFAULT_AURA_ID
                                onSelectCarrotOutfit(CarrotOutfitCatalog.DEFAULT_ID)
                            },
                            topColor = FantasyWardrobePalette.Paper,
                            bottomColor = Color(0xFFDDD2BC),
                            cornerRadius = 12.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wardrobe_reset_classic_button")
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = FantasyWardrobePalette.MutedInk, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("恢复经典", color = FantasyWardrobePalette.Ink, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                        }
                    }
                }
            }
        }

        // ==========================================
        // RIGHT: 5 Category Tabs & Slotted Item Grid
        // ==========================================
        Column(modifier = Modifier.weight(0.62f).fillMaxHeight()) {
            // 5 Miracle Nikki Category Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                ApparelCategory.entries.forEach { cat ->
                    val isSel = selectedCategory == cat
                    val tabColor = when (cat) {
                        ApparelCategory.HAT -> FantasyWardrobePalette.Rose
                        ApparelCategory.DRESS -> FantasyWardrobePalette.Sky
                        ApparelCategory.PROP -> JellyOrange
                        ApparelCategory.AURA -> FantasyWardrobePalette.Lavender
                        ApparelCategory.SET -> JellyGreen
                    }
                    val catItems = when (cat) {
                        ApparelCategory.HAT -> CarrotApparelCatalog.HATS
                        ApparelCategory.DRESS -> CarrotApparelCatalog.DRESSES
                        ApparelCategory.PROP -> CarrotApparelCatalog.PROPS
                        ApparelCategory.AURA -> CarrotApparelCatalog.AURAS
                        ApparelCategory.SET -> CarrotApparelCatalog.SETS
                    }
                    val unlockedCount = catItems.count { CarrotApparelCatalog.isItemUnlocked(ownedIds, it.id) }
                    Surface(
                        onClick = { selectedCategory = cat },
                        color = if (isSel) tabColor else FantasyWardrobePalette.Paper,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(if (isSel) 2.dp else 1.3.dp, if (isSel) FantasyWardrobePalette.Border else CreamBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("apparel_cat_${cat.name}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 2.dp)) {
                            Text(
                                "${cat.emoji}${cat.label.take(2)}($unlockedCount)",
                                color = if (isSel) Color.White else FantasyWardrobePalette.Ink,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Top Workshop & Dismantle Status Bar
            CarrotFantasyWardrobePalette.Paper(
                containerColor = Color(0xFFFFF4D9),
                borderColor = if (totalDup > 0) JellyOrangeDark else CreamBorder,
                borderWidth = if (totalDup > 0) 2.dp else 1.3.dp,
                cornerRadius = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "👗 衣服大混池单品库 · ${selectedCategory.label}",
                            color = FantasyWardrobePalette.Ink,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                            maxLines = 1
                        )
                        Text(
                            if (totalDup > 0) "拥有 $totalDup 件重复配件，可分解为金晶与钻石！" else "点击任意配件即可实时替换左侧暖暖对应部位试穿！",
                            color = FantasyWardrobePalette.MutedInk,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (totalDup > 0) {
                        CarrotJellyButton(
                            onClick = onSalvageAllDuplicateOutfits,
                            topColor = JellyOrange,
                            bottomColor = JellyOrangeDark,
                            cornerRadius = 12.dp,
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.height(48.dp).testTag("wardrobe_salvage_dups_button")
                        ) {
                            Text("一键拆重复", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                        }
                    }
                    CarrotJellyButton(
                        onClick = { showBatchSalvageDialog = true },
                        topColor = JellyRed,
                        bottomColor = JellyRedDark,
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.height(48.dp).testTag("wardrobe_batch_salvage_button")
                    ) {
                        Icon(Icons.Rounded.ContentCut, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("批量拆分", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                    }
                }
            }

            // Filter Pills Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                val allCount = currentCategoryItems.size
                val ownedCount = currentCategoryItems.count { CarrotApparelCatalog.isItemUnlocked(ownedIds, it.id) }
                val salvageCount = currentCategoryItems.count { CosmeticSalvage.isCarrotOutfitSalvageable(profile, it.id) }
                OutfitFilterPill("全部($allCount)", filterKey == null, FantasyWardrobePalette.Rose) { filterKey = null }
                OutfitFilterPill("已拥有($ownedCount)", filterKey == "OWNED", JellyGreen) { filterKey = "OWNED" }
                OutfitFilterPill("✂️ 可拆分($salvageCount)", filterKey == "SALVAGE", JellyRed) { filterKey = "SALVAGE" }
                CarrotOutfitTheme.entries.forEach { t ->
                    OutfitFilterPill("${t.emoji}${t.label}", filterKey == t.name, Color(t.accentHex)) {
                        filterKey = if (filterKey == t.name) null else t.name
                    }
                }
            }

            // Slotted Apparel Grid
            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (filterKey == "SALVAGE") "暂无可拆分的该部位配件" else "该分类下暂无配件，去大混池抽卡吧！",
                        color = FantasyWardrobePalette.MutedInk,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 132.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filtered, key = { it.id }) { item ->
                        val isOwned = CarrotApparelCatalog.isItemUnlocked(ownedIds, item.id)
                        val isWearing = when (item.category) {
                            ApparelCategory.HAT -> currentHatId == item.id
                            ApparelCategory.DRESS -> currentDressId == item.id
                            ApparelCategory.PROP -> currentPropId == item.id
                            ApparelCategory.AURA -> currentAuraId == item.id
                            ApparelCategory.SET -> currentHatId == (item.parentSetId ?: item.id).let { "hat_$it" } &&
                                currentDressId == (item.parentSetId ?: item.id).let { "dress_$it" }
                        }
                        val dupCount = dups[item.id] ?: 0
                        val canSalvage = CosmeticSalvage.isCarrotOutfitSalvageable(profile, item.id)
                        val previewOutfitForItem = remember(item) { CarrotApparelCatalog.previewOutfitForItem(item) }

                        CarrotFantasyWardrobePalette.Paper(
                            onClick = {
                                // Swap ONLY this slot in the dressing room!
                                when (item.category) {
                                    ApparelCategory.HAT -> currentHatId = item.id
                                    ApparelCategory.DRESS -> currentDressId = item.id
                                    ApparelCategory.PROP -> currentPropId = item.id
                                    ApparelCategory.AURA -> currentAuraId = item.id
                                    ApparelCategory.SET -> {
                                        val parts = CarrotApparelCatalog.parseMixId(item.parentSetId ?: item.id)
                                        currentHatId = parts.hatId
                                        currentDressId = parts.dressId
                                        currentPropId = parts.propId
                                        currentAuraId = parts.auraId
                                    }
                                }
                            },
                            containerColor = if (isWearing) Color(0xFFFFEBF4) else FantasyWardrobePalette.Paper,
                            borderColor = when {
                                isWearing -> FantasyWardrobePalette.RoseDeep
                                dupCount > 0 -> JellyOrangeDark
                                isOwned -> item.rarity.color
                                else -> CreamBorder
                            },
                            borderWidth = if (isWearing || dupCount > 0) 2.2.dp else 1.3.dp,
                            cornerRadius = 16.dp,
                            modifier = Modifier.testTag("apparel_card_${item.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(modifier = Modifier.size(66.dp), contentAlignment = Alignment.Center) {
                                    CarrotOutfitPreview(
                                        outfit = previewOutfitForItem,
                                        modifier = Modifier.fillMaxSize(),
                                        tick = if (isWearing) 6L else 0L,
                                        showPropBadge = item.category == ApparelCategory.PROP || item.category == ApparelCategory.SET
                                    )
                                    if (!isOwned) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(Color(0xBB4A2A16)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Lock, contentDescription = "未解锁", tint = Color.White, modifier = Modifier.size(13.dp))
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

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Surface(color = item.rarity.color, shape = RoundedCornerShape(4.dp)) {
                                        Text(
                                            item.rarity.label,
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                    Text(
                                        item.name,
                                        color = FantasyWardrobePalette.Ink,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                Spacer(Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = when {
                                            isWearing -> FantasyWardrobePalette.Rose
                                            isOwned -> JellyYellow
                                            else -> Color(0xFFEDE0C8)
                                        },
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, FantasyWardrobePalette.Border.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            when {
                                                isWearing -> "已试穿"
                                                isOwned -> "试穿"
                                                else -> "混池抽取"
                                            },
                                            color = when {
                                                isWearing -> Color.White
                                                isOwned -> FantasyWardrobePalette.Ink
                                                else -> FantasyWardrobePalette.MutedInk
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (canSalvage) {
                                        Surface(
                                            onClick = {
                                                if (dupCount > 0) {
                                                    onSalvageDuplicateOutfit(item.id)
                                                } else {
                                                    confirmSalvageItem = item
                                                }
                                            },
                                            color = if (dupCount > 0) JellyOrangeDark else JellyRed,
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, FantasyWardrobePalette.Border),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("apparel_salvage_${item.id}")
                                        ) {
                                            Text(
                                                if (dupCount > 0) "拆重复" else "拆分",
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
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

    // Confirm dialog when dismantling the last owned copy of a piece
    confirmSalvageItem?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmSalvageItem = null },
            containerColor = FantasyWardrobePalette.Cream,
            title = {
                Text(
                    "确认拆分【${target.name}】？",
                    color = FantasyWardrobePalette.Ink,
                    fontWeight = FontWeight.Black
                )
            },
            text = {
                Text(
                    "该配件目前仅此 1 件，拆分后将返还：+${target.rarity.salvageDust} 金晶、+${target.rarity.salvageDiamonds} 钻石。如当前正在穿戴，该部位将自动换回经典造型。",
                    color = FantasyWardrobePalette.Ink
                )
            },
            confirmButton = {
                CarrotJellyButton(
                    onClick = {
                        confirmSalvageItem = null
                        if (currentHatId == target.id) currentHatId = CarrotApparelCatalog.DEFAULT_HAT_ID
                        if (currentDressId == target.id) currentDressId = CarrotApparelCatalog.DEFAULT_DRESS_ID
                        if (currentPropId == target.id) currentPropId = CarrotApparelCatalog.DEFAULT_PROP_ID
                        if (currentAuraId == target.id) currentAuraId = CarrotApparelCatalog.DEFAULT_AURA_ID
                        onSalvageOwnedOutfit(target.id)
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
                    onClick = { confirmSalvageItem = null },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("保留配件", color = FantasyWardrobePalette.MutedInk, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Batch Salvage Dialog
    if (showBatchSalvageDialog) {
        val finePreview = remember(profile) { CosmeticSalvage.salvageExcessCarrotOutfits(profile, TowerSkinRarity.FINE) }
        val rarePreview = remember(profile) { CosmeticSalvage.salvageExcessCarrotOutfits(profile, TowerSkinRarity.RARE) }
        AlertDialog(
            onDismissRequest = { showBatchSalvageDialog = false },
            containerColor = FantasyWardrobePalette.Cream,
            title = {
                Text("✂️ 暖暖外观批量拆分工坊", color = FantasyWardrobePalette.Ink, fontWeight = FontWeight.Black)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "自动保留经典初始造型与当前穿戴部件，将闲置配件拆分为金晶与钻石：",
                        color = FantasyWardrobePalette.MutedInk,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                    CarrotJellyButton(
                        onClick = {
                            showBatchSalvageDialog = false
                            onSalvageExcessOutfits(TowerSkinRarity.FINE)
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
                                "暂无重复或闲置良品装扮"
                            },
                            color = if (finePreview != null) Color.White else FantasyWardrobePalette.MutedInk,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    CarrotJellyButton(
                        onClick = {
                            showBatchSalvageDialog = false
                            onSalvageExcessOutfits(TowerSkinRarity.RARE)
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
                                "暂无重复或闲置稀有及以下装扮"
                            },
                            color = if (rarePreview != null) Color.White else FantasyWardrobePalette.MutedInk,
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
                    Text("关闭", color = FantasyWardrobePalette.Ink, fontWeight = FontWeight.Black)
                }
            }
        )
    }
}

@Composable
private fun WardrobeSlotPill(
    slot: String,
    name: String,
    active: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (active) accentColor.copy(alpha = 0.18f) else Color.White,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(if (active) 1.8.dp else 1.2.dp, if (active) accentColor else CreamBorder),
        modifier = modifier.height(34.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(slot, color = accentColor, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black))
            Text(name, color = FantasyWardrobePalette.Ink, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun OutfitFilterPill(
    label: String,
    active: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (active) color else FantasyWardrobePalette.Paper,
        shape = RoundedCornerShape(50),
        border = BorderStroke(if (active) 2.dp else 1.4.dp, if (active) FantasyWardrobePalette.Border else color.copy(alpha = 0.65f)),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Text(
            label,
            color = if (active) Color.White else FantasyWardrobePalette.Ink,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            maxLines = 1
        )
    }
}
