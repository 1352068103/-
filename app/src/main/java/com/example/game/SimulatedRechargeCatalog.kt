package com.example.game

enum class SimulatedPaymentMethod(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val accentHex: Long
) {
    GARDEN_CREDIT("果园花呗", "充值券结算 · 不走真实支付", "🍎", 0xFF00A8E8),
    CARROT_WALLET("萝卜零钱", "使用通关赚取的充值券", "🥕", 0xFFFF8C24),
    STARDUST_BLACK("星尘黑卡", "余额足够即可兑换", "✨", 0xFF9B5DE5)
}

data class SimulatedVipLevel(
    val level: Int,
    val title: String,
    val minYuan: Int,
    val badgeEmoji: String,
    val accentHex: Long
)

data class SimulatedRechargePack(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val priceTickets: Int,
    val diamonds: Int,
    val essence: Int,
    val runeDust: Int,
    val bonusGearRarity: MitamaRarity? = null,
    val firstPurchaseDoubleDiamonds: Boolean = true,
    val emoji: String,
    val accentHex: Long
) {
    fun effectiveDiamonds(isFirstPurchase: Boolean): Int =
        if (isFirstPurchase && firstPurchaseDoubleDiamonds) diamonds * 2 else diamonds
}

data class SimulatedRechargeReceipt(
    val packTitle: String,
    val priceTickets: Int,
    val paymentMethod: SimulatedPaymentMethod,
    val diamondsGained: Int,
    val wasFirstDouble: Boolean,
    val essenceGained: Int,
    val runeDustGained: Int,
    val bonusGearName: String? = null
)

object SimulatedRechargeCatalog {
    const val WAVE_CLEAR_REWARD_TICKETS = 3

    val VIP_LEVELS: List<SimulatedVipLevel> = listOf(
        SimulatedVipLevel(0, "萌新菜农", 0, "🌱", 0xFF6BA368),
        SimulatedVipLevel(1, "糖果小财主", 6, "🍬", 0xFF38BDF8),
        SimulatedVipLevel(2, "果园大管家", 30, "🍀", 0xFF26A65B),
        SimulatedVipLevel(3, "黄金萝卜王", 128, "🥕", 0xFFFF9F1C),
        SimulatedVipLevel(4, "星尘大领主", 328, "👑", 0xFF9B5DE5),
        SimulatedVipLevel(5, "光明神豪", 648, "💎", 0xFFFF4D8D),
        SimulatedVipLevel(6, "全园首富", 1288, "🏆", 0xFFE63946)
    )

    val PACKS: List<SimulatedRechargePack> = listOf(
        SimulatedRechargePack(
            id = "sim_6",
            title = "甜瓜零花包",
            subtitle = "轻松试水，立刻十连",
            badge = "首充双倍",
            priceTickets = 6,
            diamonds = 600,
            essence = 220,
            runeDust = 30,
            emoji = "🍈",
            accentHex = 0xFF2EC4B6
        ),
        SimulatedRechargePack(
            id = "sim_30",
            title = "糖果月卡盒",
            subtitle = "海量钻石 + 觉醒金晶",
            badge = "超值推荐",
            priceTickets = 30,
            diamonds = 1880,
            essence = 680,
            runeDust = 120,
            emoji = "🍭",
            accentHex = 0xFF38BDF8
        ),
        SimulatedRechargePack(
            id = "sim_68",
            title = "星光十连箱",
            subtitle = "畅抽扭蛋 & 萝卜新衣",
            badge = "人气热卖",
            priceTickets = 68,
            diamonds = 3880,
            essence = 1500,
            runeDust = 260,
            emoji = "🎁",
            accentHex = 0xFF9B5DE5
        ),
        SimulatedRechargePack(
            id = "sim_128",
            title = "成装助力礼盒",
            subtitle = "附赠随机金色成装 1 件",
            badge = "送成装",
            priceTickets = 128,
            diamonds = 6880,
            essence = 2800,
            runeDust = 480,
            bonusGearRarity = MitamaRarity.EPIC,
            emoji = "⚔️",
            accentHex = 0xFFFF9F1C
        ),
        SimulatedRechargePack(
            id = "sim_328",
            title = "至尊胡萝卜卡",
            subtitle = "直出 1 件光明至臻神装!",
            badge = "送光明装",
            priceTickets = 328,
            diamonds = 16800,
            essence = 6800,
            runeDust = 1280,
            bonusGearRarity = MitamaRarity.MYTHIC,
            emoji = "👑",
            accentHex = 0xFFFF4D8D
        ),
        SimulatedRechargePack(
            id = "sim_648",
            title = "天选首富满贯",
            subtitle = "全图鉴豪横起步 + 光明神装",
            badge = "首富专享",
            priceTickets = 648,
            diamonds = 38888,
            essence = 16888,
            runeDust = 3280,
            bonusGearRarity = MitamaRarity.MYTHIC,
            emoji = "💎",
            accentHex = 0xFFE63946
        )
    )

    fun vipForYuan(totalYuan: Int): SimulatedVipLevel =
        VIP_LEVELS.lastOrNull { totalYuan >= it.minYuan } ?: VIP_LEVELS.first()

    fun nextVipForYuan(totalYuan: Int): SimulatedVipLevel? =
        VIP_LEVELS.firstOrNull { it.minYuan > totalYuan }
}
