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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PlayerProfileEntity
import com.example.game.BossType
import com.example.game.MitamaGenerator
import com.example.game.MitamaSet
import com.example.game.MitamaSoul
import com.example.game.MonsterAffix
import com.example.game.MonsterKind
import com.example.game.RoguelikeRelic
import com.example.game.TowerInstance
import com.example.game.TowerType
import com.example.game.UiControlState
import com.example.ui.theme.ChocoInk
import com.example.ui.theme.ChocoMuted
import com.example.ui.theme.ChocoOutline
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamPanel
import com.example.ui.theme.ImperialGold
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

@Composable
fun MitamaShrineScreen(
    souls: List<MitamaSoul>,
    profile: PlayerProfileEntity,
    ui: UiControlState,
    targetTower: TowerInstance?,
    equippedMap: Map<String, Map<Int, String>>,
    onBack: () -> Unit,
    onSelectSoul: (String?) -> Unit,
    onFilterChange: (MitamaSet?, Int?) -> Unit,
    onEquipSoul: (MitamaSoul, Int?) -> Unit,
    onUnequipSoul: (String) -> Unit,
    onEnhanceSoul: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onForgeRandom: (MitamaSet?) -> Unit,
    onSalvageSingle: (String) -> Unit,
    onSalvageCommon: () -> Unit,
    onSalvageRare: () -> Unit,
    onCraftEquipment: (String, String) -> Unit = { _, _ -> },
    onCraftByRecipe: (MitamaSet) -> Unit = {},
    onAutoCraftAll: () -> Unit = {},
    onToggleAutoCraft: () -> Unit = {},
    onOpenShop: () -> Unit,
    onAutoEquipTarget: (String) -> Unit
) {
    BackHandler { onBack() }

    val byId = remember(souls) { souls.associateBy { it.id } }
    val equippedIds = remember(equippedMap) {
        equippedMap.values.flatMap { it.values }.toSet()
    }
    val targetSlots = targetTower?.let { equippedMap[it.id] } ?: emptyMap()
    val targetEquippedSouls = remember(targetSlots, byId) {
        targetSlots.entries.sortedBy { it.key }.mapNotNull { byId[it.value] }.take(3)
    }

    // Filter mode: 0=全部, 1=散件, 2=成装, 3=光明, 4=配方
    var filterTab by remember { mutableIntStateOf(0) }
    var focusedSlot by remember(targetTower?.id) { mutableStateOf<Int?>(null) }

    val freeComponents = remember(souls, equippedIds) {
        souls.filter { it.set.isComponent && !it.locked && it.id !in equippedIds }
    }
    val craftablePairs = freeComponents.size / 2

    val selectedSoul = souls.firstOrNull { it.id == ui.selectedSoulId } ?: souls.firstOrNull()

    val filteredSouls = remember(souls, filterTab, ui.soulFilterSet) {
        souls.filter { soul ->
            val setOk = ui.soulFilterSet == null || soul.set == ui.soulFilterSet
            val tabOk = when (filterTab) {
                1 -> soul.set.isComponent
                2 -> !soul.set.isComponent
                3 -> soul.isRadiant
                else -> true
            }
            setOk && tabOk
        }.sortedWith(
            compareByDescending<MitamaSoul> { it.isRadiant }
                .thenByDescending { !it.set.isComponent }
                .thenBy { it.set.displayName }
        )
    }

    CarrotScreenBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Bright Storybook Cream Header Bar
            Surface(
                color = CreamPanel,
                border = BorderStroke(2.dp, ChocoOutline),
                shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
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
                            .testTag("shrine_back_button")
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

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "装备工坊",
                            color = ChocoInk,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            maxLines = 1
                        )
                        Text(
                            targetTower?.let { "正在装配：${it.type.displayName} Lv.${it.level} (${targetEquippedSouls.size}/3格)" }
                                ?: "背包 ${souls.size} 件 · 二合一合成成装",
                            color = ChocoMuted,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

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

                    CarrotJellyButton(
                        onClick = onOpenShop,
                        topColor = JellyYellow,
                        bottomColor = JellyYellowDark,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("open_shop_from_shrine_button")
                    ) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = ChocoInk, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("换光明装", color = ChocoInk, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                    }

                    CarrotJellyButton(
                        onClick = { onForgeRandom(null) },
                        topColor = JellyOrange,
                        bottomColor = JellyOrangeDark,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("forge_soul_button")
                    ) {
                        Text("抽散件 35尘", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                    }

                    CarrotJellyButton(
                        onClick = onSalvageCommon,
                        topColor = JellyGreen,
                        bottomColor = JellyGreenDark,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("salvage_souls_button")
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("拆散件", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                    }

                    CarrotJellyButton(
                        onClick = onSalvageRare,
                        topColor = JellyPurple,
                        bottomColor = JellyPurpleDark,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("salvage_rare_souls_button")
                    ) {
                        Text("拆成装", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), maxLines = 1)
                    }
                }
            }

            // 2-Column Landscape Body
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // LEFT COLUMN: 3-Slot Equipment Rack + 2-into-1 Craft Bench + Selected Item Detail
                Column(
                    modifier = Modifier
                        .weight(0.96f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 1. 3-Slot Equipment Rack
                    CarrotCreamCard(
                        containerColor = CreamPanel,
                        borderColor = ChocoOutline,
                        borderWidth = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    when {
                                        targetTower == null -> "装备槽位（进入战斗放塔后可穿戴）"
                                        focusedSlot != null -> "点右侧装备穿到第${focusedSlot}格"
                                        else -> "点格子可直接穿/换（最多3件）"
                                    },
                                    color = if (focusedSlot != null) JellyOrangeDark else ChocoInk,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (targetTower != null) {
                                    Surface(
                                        onClick = { onAutoEquipTarget(targetTower.id) },
                                        color = JellyGreen,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.5.dp, ChocoOutline),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("auto_equip_shrine_button")
                                    ) {
                                        Text(
                                            "一键快装",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (slot in 1..3) {
                                    val eq = targetSlots[slot]?.let { byId[it] }
                                    val isFocused = targetTower != null && focusedSlot == slot
                                    val isSelectedItemEquippedHere = eq != null && selectedSoul?.id == eq.id
                                    val isSelectedWornOnTarget = selectedSoul != null && targetSlots.values.contains(selectedSoul.id)
                                    val canTapToEquipSelected = targetTower != null && selectedSoul != null && !isSelectedWornOnTarget
                                    val borderCol = when {
                                        isFocused -> JellyOrangeDark
                                        isSelectedItemEquippedHere -> JellyGreenDark
                                        eq?.isRadiant == true -> JellyYellowDark
                                        eq != null -> Color(eq.set.colorHex)
                                        canTapToEquipSelected -> JellyGreen
                                        else -> CreamBorder
                                    }
                                    val bgCol = when {
                                        isFocused -> Color(0xFFFFEBD2)
                                        eq?.isRadiant == true -> Color(0xFFFFF4C2)
                                        eq != null -> Color(eq.set.colorHex).copy(alpha = 0.14f)
                                        canTapToEquipSelected -> Color(0xFFE9FBE9)
                                        else -> Color(0xFFFFFDF7)
                                    }
                                    Surface(
                                        onClick = {
                                            if (targetTower == null) {
                                                if (eq != null) onSelectSoul(eq.id)
                                            } else if (eq == null) {
                                                if (selectedSoul != null && !targetSlots.values.contains(selectedSoul.id)) {
                                                    onEquipSoul(selectedSoul, slot)
                                                    focusedSlot = null
                                                } else {
                                                    focusedSlot = slot
                                                }
                                            } else {
                                                if (selectedSoul != null && !targetSlots.values.contains(selectedSoul.id)) {
                                                    // Swap/equip the selected unequipped/other-tower item directly into this tapped slot
                                                    onEquipSoul(selectedSoul, slot)
                                                    focusedSlot = null
                                                } else if (selectedSoul?.id == eq.id) {
                                                    // Already selected this equipped item: unequip it cleanly
                                                    onUnequipSoul(eq.id)
                                                    focusedSlot = slot
                                                } else {
                                                    // Inspect this occupied slot's item
                                                    onSelectSoul(eq.id)
                                                    focusedSlot = null
                                                }
                                            }
                                        },
                                        color = bgCol,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            if (isFocused || isSelectedItemEquippedHere || eq?.isRadiant == true) 2.5.dp else 1.8.dp,
                                            borderCol
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(66.dp)
                                            .testTag("equip_slot_$slot")
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                if (eq != null) {
                                                    Text(eq.set.emoji, fontSize = 20.sp)
                                                    Text(
                                                        eq.set.displayName,
                                                        color = ChocoInk,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                } else {
                                                    Text(
                                                        "${slot}格",
                                                        color = if (isFocused) JellyOrangeDark else if (canTapToEquipSelected) JellyGreenDark else ChocoMuted,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                                                    )
                                                    Text(
                                                        when {
                                                            isFocused -> "待穿戴"
                                                            canTapToEquipSelected -> "点此穿"
                                                            else -> "空槽位"
                                                        },
                                                        color = if (isFocused) JellyOrangeDark else if (canTapToEquipSelected) JellyGreenDark else ChocoMuted.copy(alpha = 0.65f),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                    )
                                                }
                                            }
                                            if (eq != null && targetTower != null) {
                                                Text(
                                                    if (canTapToEquipSelected) "换" else "×",
                                                    color = if (canTapToEquipSelected) JellyOrangeDark else ChocoMuted,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(top = 3.dp, end = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Minimalist Auto-Craft & One-Tap Fuse Bar
                    CarrotCreamCard(
                        containerColor = Color(0xFFFFF5DF),
                        borderColor = if (ui.autoCraftEnabled) JellyGreenDark else CreamBorder,
                        borderWidth = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = JellyOrangeDark, modifier = Modifier.size(16.dp))
                                    Text(
                                        "极简合成",
                                        color = ChocoInk,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                    )
                                }
                                Text(
                                    if (craftablePairs > 0) "可立即合成 $craftablePairs 件成装" else "新散件凑满 2 件自动合",
                                    color = if (craftablePairs > 0) JellyOrangeDark else ChocoMuted,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }

                            CarrotJellyButton(
                                onClick = onToggleAutoCraft,
                                topColor = if (ui.autoCraftEnabled) JellyGreen else Color(0xFFE7DDD0),
                                bottomColor = if (ui.autoCraftEnabled) JellyGreenDark else Color(0xFFCBBFAF),
                                cornerRadius = 12.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("toggle_auto_craft_button")
                            ) {
                                Text(
                                    if (ui.autoCraftEnabled) "自动:开" else "自动:关",
                                    color = if (ui.autoCraftEnabled) Color.White else ChocoInk,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }

                            CarrotJellyButton(
                                onClick = onAutoCraftAll,
                                enabled = craftablePairs > 0,
                                topColor = JellyOrange,
                                bottomColor = JellyOrangeDark,
                                cornerRadius = 12.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("auto_craft_all_button")
                            ) {
                                Text(
                                    if (craftablePairs > 0) "一键合×$craftablePairs" else "一键合成",
                                    color = if (craftablePairs > 0) Color.White else ChocoMuted,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // 3. Selected Equipment Detail Card
                    if (selectedSoul != null) {
                        val isEquippedOnTarget = targetSlots.values.contains(selectedSoul.id)
                        val equippedElsewhere = equippedMap.entries.any { (tid, slots) ->
                            tid != targetTower?.id && slots.values.contains(selectedSoul.id)
                        }
                        val canSalvage = !selectedSoul.locked && !isEquippedOnTarget && !equippedElsewhere
                        val canUpgradeRadiant = !selectedSoul.set.isComponent && !selectedSoul.isRadiant

                        val accentColor = when {
                            selectedSoul.isRadiant -> JellyYellowDark
                            else -> Color(selectedSoul.set.colorHex)
                        }

                        CarrotCreamCard(
                            containerColor = CreamCard,
                            borderColor = if (selectedSoul.isRadiant) JellyYellowDark else accentColor,
                            borderWidth = 2.2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(accentColor.copy(alpha = 0.16f))
                                            .border(2.dp, accentColor, RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(selectedSoul.set.emoji, fontSize = 24.sp)
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                color = when {
                                                    selectedSoul.isRadiant -> JellyYellow
                                                    selectedSoul.set.isComponent -> JellyGreen
                                                    else -> JellyBlue
                                                },
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(1.dp, ChocoOutline)
                                            ) {
                                                Text(
                                                    selectedSoul.tierLabel,
                                                    color = if (selectedSoul.isRadiant) ChocoInk else Color.White,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                selectedSoul.set.displayName,
                                                color = ChocoInk,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            selectedSoul.summaryLine(),
                                            color = JellyOrangeDark,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Black),
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                        Text(
                                            when {
                                                selectedSoul.set.isComponent -> selectedSoul.set.fourPieceDesc
                                                selectedSoul.isRadiant -> "✨已达光明顶阶(1.5倍技能威力) · 配方：${selectedSoul.set.recipeLabel()}"
                                                else -> "${selectedSoul.set.fourPieceDesc} · 配方：${selectedSoul.set.recipeLabel()}"
                                            },
                                            color = ChocoMuted,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    IconButton(
                                        onClick = { onToggleLock(selectedSoul.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            if (selectedSoul.locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                            contentDescription = "锁定装备",
                                            tint = if (selectedSoul.locked) JellyOrangeDark else ChocoMuted
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (canUpgradeRadiant) {
                                        CarrotJellyButton(
                                            onClick = { onEnhanceSoul(selectedSoul.id) },
                                            topColor = JellyYellow,
                                            bottomColor = JellyYellowDark,
                                            cornerRadius = 12.dp,
                                            contentPadding = PaddingValues(horizontal = 8.dp),
                                            modifier = Modifier
                                                .weight(1.1f)
                                                .height(48.dp)
                                                .testTag("enhance_soul_button")
                                        ) {
                                            Icon(Icons.Rounded.Upgrade, contentDescription = null, tint = ChocoInk, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(2.dp))
                                            Text(
                                                "升光明(100尘)",
                                                color = ChocoInk,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                maxLines = 1
                                            )
                                        }
                                    } else {
                                        CarrotJellyButton(
                                            onClick = onAutoCraftAll,
                                            enabled = selectedSoul.set.isComponent && craftablePairs > 0,
                                            topColor = JellyOrange,
                                            bottomColor = JellyOrangeDark,
                                            cornerRadius = 12.dp,
                                            contentPadding = PaddingValues(horizontal = 8.dp),
                                            modifier = Modifier
                                                .weight(1.1f)
                                                .height(48.dp)
                                                .testTag("enhance_soul_button")
                                        ) {
                                            Text(
                                                when {
                                                    selectedSoul.isRadiant -> "已达光明顶阶"
                                                    craftablePairs > 0 -> "一键合成"
                                                    else -> "凑2件自动合"
                                                },
                                                color = if (selectedSoul.set.isComponent && craftablePairs > 0) Color.White else ChocoMuted,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    CarrotJellyButton(
                                        onClick = { onSalvageSingle(selectedSoul.id) },
                                        enabled = canSalvage,
                                        topColor = JellyRed,
                                        bottomColor = JellyRedDark,
                                        cornerRadius = 12.dp,
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("salvage_single_soul_button")
                                    ) {
                                        Icon(
                                            Icons.Rounded.DeleteSweep,
                                            contentDescription = "分解装备",
                                            tint = if (canSalvage) Color.White else ChocoMuted,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(2.dp))
                                        Text(
                                            "分解",
                                            color = if (canSalvage) Color.White else ChocoMuted,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                            maxLines = 1
                                        )
                                    }

                                    if (targetTower != null) {
                                        CarrotJellyButton(
                                            onClick = {
                                                if (isEquippedOnTarget) {
                                                    onUnequipSoul(selectedSoul.id)
                                                } else {
                                                    onEquipSoul(selectedSoul, focusedSlot)
                                                    focusedSlot = null
                                                }
                                            },
                                            topColor = if (isEquippedOnTarget) JellyPink else JellyGreen,
                                            bottomColor = if (isEquippedOnTarget) JellyPinkDark else JellyGreenDark,
                                            cornerRadius = 12.dp,
                                            contentPadding = PaddingValues(horizontal = 12.dp),
                                            modifier = Modifier
                                                .weight(0.95f)
                                                .height(48.dp)
                                                .testTag("equip_soul_button")
                                        ) {
                                            Text(
                                                when {
                                                    isEquippedOnTarget -> "卸下"
                                                    equippedElsewhere -> "转移"
                                                    focusedSlot != null -> "穿${focusedSlot}格"
                                                    else -> "穿戴"
                                                },
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // RIGHT COLUMN: Category Filter Pills + Inventory OR Recipe Book
                Column(
                    modifier = Modifier
                        .weight(1.04f)
                        .fillMaxHeight()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val tabs = listOf("全部", "散件", "成装", "光明", "合成表")
                        tabs.forEachIndexed { idx, label ->
                            val active = filterTab == idx
                            val topCol = when (idx) {
                                1 -> JellyGreen
                                2 -> JellyBlue
                                3 -> JellyYellow
                                4 -> JellyOrange
                                else -> JellyPink
                            }
                            val botCol = when (idx) {
                                1 -> JellyGreenDark
                                2 -> JellyBlueDark
                                3 -> JellyYellowDark
                                4 -> JellyOrangeDark
                                else -> JellyPinkDark
                            }
                            Surface(
                                onClick = {
                                    filterTab = idx
                                    if (ui.soulFilterSet != null) onFilterChange(null, null)
                                },
                                color = if (active) topCol else CreamCard,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(if (active) 2.dp else 1.5.dp, if (active) ChocoOutline else botCol.copy(alpha = 0.65f)),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    label,
                                    color = when {
                                        active && idx == 3 -> ChocoInk
                                        active -> Color.White
                                        else -> ChocoInk
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    if (filterTab == 4) {
                        // Recipe Book: All 16 simple Chinese completed items with one-tap crafting
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(bottom = 10.dp)
                        ) {
                            items(MitamaSet.COMPLETED, key = { it.id }) { recipe ->
                                val canCraft = canCraftRecipe(recipe, freeComponents)
                                val accent = Color(recipe.colorHex)
                                CarrotCreamCard(
                                    containerColor = if (canCraft) Color(0xFFFFF8E1) else CreamCard,
                                    borderColor = if (canCraft) JellyOrangeDark else accent.copy(alpha = 0.5f),
                                    borderWidth = if (canCraft) 2.dp else 1.5.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(accent.copy(alpha = 0.16f))
                                                .border(1.8.dp, accent, RoundedCornerShape(12.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(recipe.emoji, fontSize = 21.sp)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                recipe.displayName,
                                                color = ChocoInk,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black)
                                            )
                                            Text(
                                                recipe.recipeLabel(),
                                                color = JellyOrangeDark,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1
                                            )
                                            Text(
                                                recipe.fourPieceDesc,
                                                color = ChocoMuted,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        CarrotJellyButton(
                                            onClick = { onCraftByRecipe(recipe) },
                                            enabled = canCraft,
                                            topColor = JellyOrange,
                                            bottomColor = JellyOrangeDark,
                                            cornerRadius = 12.dp,
                                            contentPadding = PaddingValues(horizontal = 10.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text(
                                                if (canCraft) "一键合成" else "缺散件",
                                                color = if (canCraft) Color.White else ChocoMuted,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Inventory List
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(bottom = 10.dp)
                        ) {
                            if (filteredSouls.isEmpty()) {
                                item {
                                    CarrotCreamCard(
                                        containerColor = CreamPanel,
                                        borderColor = CreamBorder,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            "当前分类暂无装备，快去「抽散件」或「合成表」打造吧！",
                                            color = ChocoMuted,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(24.dp)
                                        )
                                    }
                                }
                            }

                            items(filteredSouls, key = { it.id }) { soul ->
                                val isSelected = selectedSoul?.id == soul.id
                                val isEquipped = soul.id in equippedIds
                                val accent = if (soul.isRadiant) JellyYellowDark else Color(soul.set.colorHex)

                                CarrotCreamCard(
                                    onClick = { onSelectSoul(soul.id) },
                                    containerColor = when {
                                        isSelected -> Color(0xFFFFF3C7)
                                        soul.isRadiant -> Color(0xFFFFFAE5)
                                        else -> CreamCard
                                    },
                                    borderColor = when {
                                        isSelected -> ChocoOutline
                                        soul.isRadiant -> JellyYellowDark
                                        else -> accent.copy(alpha = 0.65f)
                                    },
                                    borderWidth = if (isSelected) 2.2.dp else 1.5.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 9.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(accent.copy(alpha = 0.16f))
                                                .border(2.dp, accent, RoundedCornerShape(12.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(soul.set.emoji, fontSize = 21.sp)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    soul.set.displayName,
                                                    color = ChocoInk,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                                    maxLines = 1
                                                )
                                                Surface(
                                                    color = when {
                                                        soul.isRadiant -> JellyYellow
                                                        soul.set.isComponent -> JellyGreen
                                                        else -> JellyBlue
                                                    },
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        soul.tierLabel,
                                                        color = if (soul.isRadiant) ChocoInk else Color.White,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                    )
                                                }
                                                if (isEquipped) {
                                                    Surface(color = Jade, shape = RoundedCornerShape(50)) {
                                                        Text(
                                                            "已装",
                                                            color = Color.White,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                soul.summaryLine(),
                                                color = ChocoMuted,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        val isEquippedOnTargetRow = targetSlots.values.contains(soul.id)
                                        val isEquippedElsewhereRow = isEquipped && !isEquippedOnTargetRow
                                        if (soul.isRadiant && targetTower == null) {
                                            Icon(
                                                Icons.Rounded.AutoAwesome,
                                                contentDescription = "光明",
                                                tint = JellyYellowDark,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        if (targetTower != null) {
                                            Surface(
                                                onClick = {
                                                    onSelectSoul(soul.id)
                                                    if (isEquippedOnTargetRow) {
                                                        onUnequipSoul(soul.id)
                                                    } else {
                                                        onEquipSoul(soul, focusedSlot)
                                                        focusedSlot = null
                                                    }
                                                },
                                                color = when {
                                                    isEquippedOnTargetRow -> JellyPink
                                                    isEquippedElsewhereRow -> JellyBlue
                                                    else -> JellyGreen
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.6.dp, ChocoOutline),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .height(48.dp)
                                                    .testTag("quick_equip_${soul.id}")
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 11.dp)
                                                ) {
                                                    Text(
                                                        when {
                                                            isEquippedOnTargetRow -> "卸下"
                                                            isEquippedElsewhereRow -> "转移"
                                                            focusedSlot != null -> "穿${focusedSlot}格"
                                                            else -> "穿戴"
                                                        },
                                                        color = Color.White,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                        maxLines = 1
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
        }
    }
}

private fun canCraftRecipe(recipe: MitamaSet, freeComponents: List<MitamaSoul>): Boolean {
    if (recipe == MitamaSet.SPATULA_CROWN) {
        val hasSpatula = freeComponents.any { it.set == MitamaSet.COMP_SPATULA }
        return hasSpatula && freeComponents.size >= 2
    }
    val ra = recipe.recipeA ?: return false
    val rb = recipe.recipeB ?: return false
    return if (ra == rb) {
        freeComponents.count { it.set.id == ra } >= 2
    } else {
        freeComponents.any { it.set.id == ra } && freeComponents.any { it.set.id == rb }
    }
}

@Composable
fun CodexDialog(onDismiss: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = CreamPanel,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.5.dp, ChocoOutline),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .fillMaxHeight(0.88f)
                .widthIn(max = 740.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "果园图鉴",
                        color = ChocoInk,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    ) {
                        listOf("${TowerType.BUILDABLE.size}种炮塔", "技能装备", "${MonsterAffix.entries.size}种词条", "怪兽首领").forEachIndexed { i, title ->
                            val active = tab == i
                            Surface(
                                onClick = { tab = i },
                                color = if (active) JellyOrange else CreamCard,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(if (active) 2.dp else 1.4.dp, if (active) ChocoOutline else CreamBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        title,
                                        color = if (active) Color.White else ChocoInk,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    Surface(
                        onClick = onDismiss,
                        color = JellyRed,
                        shape = CircleShape,
                        border = BorderStroke(2.dp, ChocoOutline),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, contentDescription = "关闭", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    when (tab) {
                        0 -> items(TowerType.BUILDABLE, key = { it.id }) { t ->
                            CarrotCreamCard(
                                containerColor = CreamCard,
                                borderColor = Color(t.accentHex).copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TowerArtBadge(type = t, size = 40.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            "${t.displayName} [${t.category.label}] · ${t.cost}金" +
                                                if (t.minRangeTiles > 0f) " · 盲区${t.minRangeTiles}格" else "",
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                        )
                                        Text(t.desc, color = ChocoMuted, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        1 -> items(MitamaSet.COMPLETED, key = { it.id }) { s ->
                            CarrotCreamCard(
                                containerColor = CreamCard,
                                borderColor = Color(s.colorHex).copy(alpha = 0.8f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(s.colorHex).copy(alpha = 0.16f))
                                            .border(1.8.dp, Color(s.colorHex), RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(s.emoji, fontSize = 20.sp)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            "${s.displayName}  (${s.recipeLabel()})",
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black)
                                        )
                                        Text(
                                            "${s.twoPieceDesc} · ${s.fourPieceDesc}",
                                            color = ChocoMuted,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                        2 -> items(MonsterAffix.entries, key = { it.id }) { af ->
                            CarrotCreamCard(
                                containerColor = CreamCard,
                                borderColor = Color(af.colorHex).copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(af.colorHex)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(af.shortTag, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            "${af.label} · 第${af.minWave}波起解锁",
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                        )
                                        Text(af.desc, color = ChocoMuted, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        else -> {
                            items(MonsterKind.entries.filter { it != MonsterKind.BOSS }, key = { it.name }) { k ->
                                CarrotCreamCard(
                                    containerColor = CreamCard,
                                    borderColor = Color(k.accentHex).copy(alpha = 0.7f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CodexMonsterArtBadge(kind = k, boss = null, accentHex = k.accentHex)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                "${k.label} · 掉金×${k.goldMult}",
                                                color = ChocoInk,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                            )
                                            Text(
                                                "血量×${k.hpMult} · 护甲×${k.armorMult} · 移速×${k.speedMult}",
                                                color = ChocoMuted,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                            items(BossType.entries, key = { it.order }) { b ->
                                CarrotCreamCard(
                                    containerColor = Color(0xFFFFF8E8),
                                    borderColor = Color(b.accentHex),
                                    borderWidth = 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CodexMonsterArtBadge(kind = MonsterKind.BOSS, boss = b, accentHex = b.accentHex)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                "第${b.order * 10}波轮换 · ${b.displayName} (${b.title})",
                                                color = ChocoInk,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                            )
                                            Text(
                                                "专属技能【${b.skillName}】CD ${b.skillCooldown}s · 2~3圈巡行 · 半血狂暴",
                                                color = JellyOrangeDark,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                            Text(
                                                b.skillDesc,
                                                color = ChocoMuted,
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(top = 2.dp)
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
}

@Composable
private fun CodexMonsterArtBadge(kind: MonsterKind, boss: BossType?, accentHex: Long) {
    val accent = Color(accentHex)
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFFF5DE), accent.copy(alpha = 0.25f)))
            )
            .border(1.4.dp, accent.copy(alpha = 0.78f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
        ) {
            drawCodexMonsterBadgeArt(size.width * 0.5f, size.height * 0.5f, size.minDimension, kind, boss)
        }
    }
}

@Composable
fun RelicsListDialog(relics: List<RoguelikeRelic>, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = CreamPanel,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.5.dp, ChocoOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "已获肉鸽祝福",
                        color = ChocoInk,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                    )
                    Surface(
                        onClick = onDismiss,
                        color = JellyRed,
                        shape = CircleShape,
                        border = BorderStroke(2.dp, ChocoOutline),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, contentDescription = "关闭", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(relics, key = { it.id.name }) { r ->
                        val rColor = Color(r.rarity.colorHex)
                        CarrotCreamCard(
                            containerColor = if (r.isCursed) Color(0xFFFFF1F2) else CreamCard,
                            borderColor = Color(r.accentHex),
                            borderWidth = if (r.isCursed) 2.2.dp else 1.6.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(rColor.copy(alpha = 0.18f))
                                        .border(1.5.dp, rColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(r.emoji, fontSize = 20.sp)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(r.name, color = ChocoInk, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
                                        Surface(color = rColor, shape = RoundedCornerShape(50)) {
                                            Text(
                                                r.rarity.label,
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                        if (r.stacks > 1) {
                                            Surface(color = ImperialGoldBright, shape = RoundedCornerShape(50)) {
                                                Text(
                                                    "×${r.stacks}",
                                                    color = ChocoInk,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(r.desc, color = ChocoMuted, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
