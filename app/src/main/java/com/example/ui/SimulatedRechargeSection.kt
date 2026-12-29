package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PlayerProfileEntity
import com.example.game.BalanceFormulas
import com.example.game.SimulatedPaymentMethod
import com.example.game.SimulatedRechargeCatalog
import com.example.game.SimulatedRechargePack
import com.example.game.SimulatedRechargeReceipt
import com.example.ui.theme.ChocoInk
import com.example.ui.theme.ChocoMuted
import com.example.ui.theme.ChocoOutline
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamCard
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.JellyBlue
import com.example.ui.theme.JellyBlueDark
import com.example.ui.theme.JellyGreen
import com.example.ui.theme.JellyGreenDark
import com.example.ui.theme.JellyOrange
import com.example.ui.theme.JellyOrangeDark
import com.example.ui.theme.JellyPink
import com.example.ui.theme.JellyPinkDark
import com.example.ui.theme.JellyPurple
import com.example.ui.theme.JellyYellow
import com.example.ui.theme.JellyYellowDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SimulatedRechargeTabContent(
    profile: PlayerProfileEntity,
    lastReceipt: SimulatedRechargeReceipt?,
    onPurchase: (SimulatedRechargePack, SimulatedPaymentMethod) -> Unit,
    onClaimSandboxRichPack: () -> Unit,
    onDismissReceipt: () -> Unit
) {
    val vip = profile.simulatedVipLevel()
    val nextVip = SimulatedRechargeCatalog.nextVipForYuan(profile.simulatedRechargeYuan)
    val firstBought = profile.simulatedFirstPurchasedIds()
    var pendingPack by remember { mutableStateOf<SimulatedRechargePack?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. VIP & Simulated Wallet Hero Banner
        item {
            val vipColor = Color(vip.accentHex)
            CarrotCreamCard(
                containerColor = Color(0xFFFFF7DC),
                borderColor = vipColor,
                borderWidth = 2.4.dp,
                cornerRadius = 20.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(JellyYellow, vipColor)))
                            .border(2.2.dp, ChocoOutline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(vip.badgeEmoji, fontSize = 26.sp)
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = vipColor,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.5.dp, ChocoOutline)
                            ) {
                                Text(
                                    text = "VIP ${vip.level} · ${vip.title}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                                )
                            }
                            Surface(
                                color = Color(0xFFE7F9EC),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.2.dp, JellyGreenDark)
                            ) {
                                Text(
                                    text = "纯单机模拟充钱 · 实付¥0",
                                    color = JellyGreenDark,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        val nextText = if (nextVip != null) {
                            "已模拟充值 ¥${profile.simulatedRechargeYuan} · 再充 ¥${nextVip.minYuan - profile.simulatedRechargeYuan} 升至 VIP ${nextVip.level} (${nextVip.title})"
                        } else {
                            "已模拟充值 ¥${profile.simulatedRechargeYuan} · 已登顶全园首富!"
                        }
                        Text(
                            text = nextText,
                            color = ChocoInk,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        val progress = if (nextVip != null) {
                            val span = (nextVip.minYuan - vip.minYuan).coerceAtLeast(1)
                            ((profile.simulatedRechargeYuan - vip.minYuan).toFloat() / span).coerceIn(0f, 1f)
                        } else 1f
                        LinearProgressIndicator(
                            progress = { progress },
                            color = vipColor,
                            trackColor = Color(0xFFEADFC6),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }

                    CarrotJellyButton(
                        onClick = onClaimSandboxRichPack,
                        topColor = JellyPurple,
                        bottomColor = Color(0xFF6B21A8),
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("recharge_sandbox_rich_button")
                    ) {
                        Text(
                            text = "👑 一键 +9999钻",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 2. 6 Simulated Top-Up Packs in 2-column rows
        val rows = SimulatedRechargeCatalog.PACKS.chunked(2)
        items(rows.size) { rowIdx ->
            val pair = rows[rowIdx]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { pack ->
                    val isFirst = pack.id !in firstBought
                    SimulatedPackCard(
                        pack = pack,
                        isFirstPurchase = isFirst,
                        onSelect = { pendingPack = pack },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }

    pendingPack?.let { pack ->
        SimulatedCheckoutDialog(
            pack = pack,
            isFirstPurchase = pack.id !in firstBought,
            onDismiss = { pendingPack = null },
            onConfirmPay = { method ->
                pendingPack = null
                onPurchase(pack, method)
            }
        )
    }

    lastReceipt?.let { receipt ->
        SimulatedReceiptDialog(
            receipt = receipt,
            onDismiss = onDismissReceipt
        )
    }
}

@Composable
private fun SimulatedPackCard(
    pack: SimulatedRechargePack,
    isFirstPurchase: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(pack.accentHex)
    val totalDiamonds = pack.effectiveDiamonds(isFirstPurchase)

    CarrotCreamCard(
        containerColor = CreamCard,
        borderColor = accent,
        borderWidth = 2.2.dp,
        cornerRadius = 18.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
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
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.18f))
                            .border(1.6.dp, accent, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(pack.emoji, fontSize = 21.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pack.title,
                            color = ChocoInk,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = pack.subtitle,
                            color = ChocoMuted,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = if (isFirstPurchase) Color(0xFFFF3B6B) else accent,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.2.dp, ChocoOutline)
                ) {
                    Text(
                        text = if (isFirstPurchase) "首充双倍" else pack.badge,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.5.sp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            // Reward breakdown row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFFEAF9FF),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF8EDDFF)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Diamond, contentDescription = null, tint = JellyBlueDark, modifier = Modifier.size(14.dp))
                        Column {
                            Text(
                                text = "+${BalanceFormulas.formatInt(totalDiamonds)} 钻",
                                color = ChocoInk,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                maxLines = 1
                            )
                            if (isFirstPurchase && pack.firstPurchaseDoubleDiamonds) {
                                Text(
                                    text = "原${BalanceFormulas.formatInt(pack.diamonds)}",
                                    color = ChocoMuted,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        textDecoration = TextDecoration.LineThrough
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = Color(0xFFFFF5DF),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFFFD07B))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = JellyOrangeDark, modifier = Modifier.size(13.dp))
                        Text(
                            text = "+${pack.runeDust}金",
                            color = ChocoInk,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    color = Color(0xFFF3EBFF),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFD2B4FF))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = JellyPurple, modifier = Modifier.size(13.dp))
                        Text(
                            text = "+${BalanceFormulas.formatInt(pack.essence)}尘",
                            color = ChocoInk,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            maxLines = 1
                        )
                    }
                }
            }

            if (pack.bonusGearRarity != null) {
                Surface(
                    color = if (pack.bonusGearRarity.name == "MYTHIC") Color(0xFFFFF1C7) else Color(0xFFFFF7E8),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, JellyOrangeDark)
                ) {
                    Text(
                        text = if (pack.bonusGearRarity.name == "MYTHIC") "✨ 额外赠：光明至臻神装 1 件" else "⚔️ 额外赠：随机金色成装 1 件",
                        color = JellyOrangeDark,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            CarrotJellyButton(
                onClick = onSelect,
                topColor = accent,
                bottomColor = accent.copy(red = (accent.red * 0.72f), green = (accent.green * 0.72f), blue = (accent.blue * 0.72f)),
                cornerRadius = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("recharge_pack_${pack.id}")
            ) {
                Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "¥${pack.priceYuan} 模拟充值",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SimulatedCheckoutDialog(
    pack: SimulatedRechargePack,
    isFirstPurchase: Boolean,
    onDismiss: () -> Unit,
    onConfirmPay: (SimulatedPaymentMethod) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(SimulatedPaymentMethod.GARDEN_CREDIT) }
    var isProcessing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val totalDiamonds = pack.effectiveDiamonds(isFirstPurchase)

    Dialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = CreamCard,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.8.dp, ChocoOutline),
            shadowElevation = 10.dp,
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.9f)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(pack.emoji, fontSize = 22.sp)
                        Column {
                            Text(
                                text = "模拟收银台 · ${pack.title}",
                                color = ChocoInk,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                text = "零真实扣款，仅供单机快乐充钱体验",
                                color = JellyGreenDark,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    Surface(
                        color = Color(0xFFFFF2C2),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.4.dp, JellyOrangeDark)
                    ) {
                        Text(
                            text = "¥${pack.priceYuan} (模拟)",
                            color = JellyOrangeDark,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Contents summary
                Surface(
                    color = Color(0xFFFFFBF2),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.4.dp, CreamBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "到账内容：+${BalanceFormulas.formatInt(totalDiamonds)}钻石" +
                            (if (isFirstPurchase) "(首充翻倍!)" else "") +
                            " · +${pack.runeDust}金晶 · +${BalanceFormulas.formatInt(pack.essence)}星尘" +
                            (pack.bonusGearRarity?.let { " + ${if (it.name == "MYTHIC") "光明神装" else "金色成装"}×1" }.orEmpty()),
                        color = ChocoInk,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                Text(
                    text = "选择模拟支付方式：",
                    color = ChocoMuted,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SimulatedPaymentMethod.entries.forEach { method ->
                        val active = selectedMethod == method
                        val mColor = Color(method.accentHex)
                        Surface(
                            onClick = { if (!isProcessing) selectedMethod = method },
                            color = if (active) mColor.copy(alpha = 0.16f) else Color.White,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(if (active) 2.2.dp else 1.2.dp, if (active) mColor else CreamBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .testTag("pay_method_${method.name}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("${method.emoji} ${method.title}", color = ChocoInk, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black), maxLines = 1)
                                Text(method.subtitle, color = ChocoMuted, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CarrotJellyButton(
                        onClick = onDismiss,
                        enabled = !isProcessing,
                        topColor = Color.White,
                        bottomColor = Color(0xFFE7DAC1),
                        cornerRadius = 14.dp,
                        modifier = Modifier
                            .weight(0.7f)
                            .height(48.dp)
                    ) {
                        Text("再想想", color = ChocoInk, fontWeight = FontWeight.Black)
                    }
                    CarrotJellyButton(
                        onClick = {
                            if (isProcessing) return@CarrotJellyButton
                            isProcessing = true
                            scope.launch {
                                delay(520L)
                                onConfirmPay(selectedMethod)
                            }
                        },
                        topColor = JellyGreen,
                        bottomColor = JellyGreenDark,
                        cornerRadius = 14.dp,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("confirm_simulated_pay_button")
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("模拟到账中…", color = Color.White, fontWeight = FontWeight.Black)
                        } else {
                            Text("确认模拟支付 ¥${pack.priceYuan} (实付¥0)", color = Color.White, fontWeight = FontWeight.Black, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimulatedReceiptDialog(
    receipt: SimulatedRechargeReceipt,
    onDismiss: () -> Unit
) {
    val pop = remember { Animatable(0.75f) }
    LaunchedEffect(receipt) {
        pop.snapTo(0.75f)
        pop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = CreamCard,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(3.dp, ImperialGoldBright),
            shadowElevation = 12.dp,
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(0.86f)
                .graphicsLayer {
                    scaleX = pop.value
                    scaleY = pop.value
                }
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(JellyGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Text(
                    text = "🎉 模拟支付成功！",
                    color = ChocoInk,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                )
                Text(
                    text = "${receipt.paymentMethod.emoji} ${receipt.paymentMethod.title} · ${receipt.packTitle}" +
                        if (receipt.priceYuan > 0) " (模拟¥${receipt.priceYuan} · 实付¥0)" else " (免费体验)",
                    color = ChocoMuted,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )

                Surface(
                    color = Color(0xFFFFF8E1),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.6.dp, JellyYellowDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "💎 +${BalanceFormulas.formatInt(receipt.diamondsGained)} 钻石" +
                                if (receipt.wasFirstDouble) " (含首充双倍!)" else "",
                            color = JellyBlueDark,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                        )
                        Text(
                            text = "⭐ +${receipt.runeDustGained} 金晶   ·   ✨ +${BalanceFormulas.formatInt(receipt.essenceGained)} 星尘",
                            color = JellyOrangeDark,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                        )
                        receipt.bonusGearName?.let { gear ->
                            Text(
                                text = "🎁 获赠神装：$gear",
                                color = JellyPinkDark,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                            )
                        }
                    }
                }

                CarrotJellyButton(
                    onClick = onDismiss,
                    topColor = JellyOrange,
                    bottomColor = JellyOrangeDark,
                    cornerRadius = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("receipt_confirm_button")
                ) {
                    Text("开心收下！", color = Color.White, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black))
                }
            }
        }
    }
}
