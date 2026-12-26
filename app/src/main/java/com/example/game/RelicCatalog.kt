package com.example.game

object RelicCatalog {
    val ALL: List<RoguelikeRelic> = listOf(
        RoguelikeRelic(RelicId.GLOBAL_ATK, "超级能量", "全体防御塔攻击力 +18%", 0xFFFF6B35),
        RoguelikeRelic(RelicId.GLOBAL_SPD, "发条加速", "全体防御塔攻速 +14%", 0xFF1E847F),
        RoguelikeRelic(RelicId.CRIT_BLESSING, "爆裂火花", "暴击率 +9%，暴击伤害 +25%", 0xFFE63946),
        RoguelikeRelic(RelicId.ARMOR_CRACK, "破甲钻头", "全体防御塔额外破甲 +16%", 0xFF5B4B9E),
        RoguelikeRelic(RelicId.CHEAP_UPGRADE, "打折工坊", "防御塔升级费用 -12%(最高-48%)", 0xFFF5B727),
        RoguelikeRelic(RelicId.AURA_OVERDRIVE, "共鸣增幅", "所有光环塔叠加效果 +28%", 0xFFC58C00),
        RoguelikeRelic(RelicId.WAVE_INTEREST, "金猪利息", "每波结束额外获得 5% 金币利息", 0xFFE09F3E),
        RoguelikeRelic(RelicId.SLOW_BOOST, "极寒冰块", "减速/冰冻控制效果 +25%", 0xFF2C93D6),
        RoguelikeRelic(RelicId.BOSS_SLAYER, "巨兽克星", "对精英与巨型首领伤害 +32%", 0xFF9B2226),
        RoguelikeRelic(RelicId.RADISH_HEAL, "营养露水", "萝卜核心恢复 6 点生命且上限 +2", 0xFF26A65B),
        RoguelikeRelic(RelicId.EXTRA_BOUNTY, "双倍悬赏", "击杀怪物金币掉落 +18%", 0xFFFF8C24),
        RoguelikeRelic(RelicId.FREEZE_TOUCH, "冰霜微粒", "所有攻击有 6% 几率冰冻目标 0.7s", 0xFF4EA8DE),
        RoguelikeRelic(RelicId.SOUL_MAGNET, "符灵磁铁", "符灵掉落率 +25% 且立刻获得 35 星尘", 0xFF8A4DB8),
        RoguelikeRelic(RelicId.TRUE_SPARK, "穿透激光", "全体攻击附带 10% 护甲无视真伤", 0xFF2B2D42),
        RoguelikeRelic(RelicId.LONG_REACH, "超远雷达", "全体防御塔射程 +12%", 0xFF264653),
        RoguelikeRelic(RelicId.CHAIN_PLUS, "闪电链+", "链式闪电弹射次数 +1", 0xFF00B4D8),
        RoguelikeRelic(RelicId.SPLASH_AMP, "范围扩增", "范围溅射半径与伤害 +18%", 0xFFD9532F),
        RoguelikeRelic(RelicId.LUCKY_CHARM, "幸运宝箱", "立刻获得 110 金币与 25 星尘", 0xFFFFD84D)
    )

    fun pickThree(): List<RoguelikeRelic> = ALL.shuffled().take(3)

    fun totalStacks(relics: List<RoguelikeRelic>, id: RelicId): Int =
        relics.firstOrNull { it.id == id }?.stacks ?: 0
}
