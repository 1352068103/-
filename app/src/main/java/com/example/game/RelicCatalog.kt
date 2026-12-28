package com.example.game

import kotlin.random.Random

object RelicCatalog {
    val ALL: List<RoguelikeRelic> = listOf(
        // ─── 普通 (核心节奏/功能增益) ───
        RoguelikeRelic(
            RelicId.EXECUTIONER, "斩杀印记",
            "对生命值低于 45% 的敌人额外造成 +35% 伤害（可叠加）",
            0xFFEF4444, RelicRarity.COMMON, "🗡️"
        ),
        RoguelikeRelic(
            RelicId.SHIELD_BREAKER, "破盾重锤",
            "所有攻击对护盾与次数盾造成额外 +100% 伤害",
            0xFF38BDF8, RelicRarity.COMMON, "🔨"
        ),
        RoguelikeRelic(
            RelicId.CHEAP_UPGRADE, "工匠折扣",
            "防御塔升级费用 -18%（最高叠加 3 层至 -54%）",
            0xFFF5B727, RelicRarity.COMMON, "🏷️"
        ),
        RoguelikeRelic(
            RelicId.WAVE_INTEREST, "复利金库",
            "每波结束获得当前金币 8% 的利息（单层上限 +120 金）",
            0xFFE09F3E, RelicRarity.COMMON, "🏦"
        ),
        RoguelikeRelic(
            RelicId.SPLASH_AMP, "爆破扩圈",
            "全体溅射范围 +24%，范围技能伤害 +22%",
            0xFFD9532F, RelicRarity.COMMON, "💣"
        ),
        RoguelikeRelic(
            RelicId.FAST_LEVELING, "战地历练",
            "每波结束随机为 1 座友塔免费升 +1 级（可叠加）",
            0xFF26A65B, RelicRarity.COMMON, "⬆️"
        ),
        RoguelikeRelic(
            RelicId.RADISH_AEGIS, "萝卜圣盾",
            "萝卜回血 +6 且上限 +3；雷电风暴充能速度 +45%",
            0xFF10B981, RelicRarity.COMMON, "🛡️"
        ),

        // ─── 稀有 (机制联动/元素连锁) ───
        RoguelikeRelic(
            RelicId.SHATTER_ICE_NOVA, "碎冰引爆",
            "物理或爆炸攻击击中【冰冻】敌人时触发 1.6 格 65% 碎冰爆发!",
            0xFF06B6D4, RelicRarity.RARE, "❄️"
        ),
        RoguelikeRelic(
            RelicId.CONDUCTIVE_CHAIN, "超导链暴",
            "所有链式闪电弹射 +2；【感电】敌人每次受击 45% 几率溅射电弧",
            0xFF00B4D8, RelicRarity.RARE, "⚡"
        ),
        RoguelikeRelic(
            RelicId.PLAGUE_SPREAD, "瘟疫传染",
            "带有中毒或灼烧的怪死亡时，将全部层数传染给 2 格内最多 4 名敌人",
            0xFF558B2F, RelicRarity.RARE, "☣️"
        ),
        RoguelikeRelic(
            RelicId.KNOCKBACK_GALE, "狂风击退",
            "全体塔暴击时 22% 几率将非首领怪往回击退 0.65 格",
            0xFF2EC4B6, RelicRarity.RARE, "🌪️"
        ),
        RoguelikeRelic(
            RelicId.BOSS_SLAYER, "弑神巨刃",
            "对精英与首领造成 +45% 伤害，全塔破甲额外 +12%",
            0xFF9B2226, RelicRarity.RARE, "👑"
        ),
        RoguelikeRelic(
            RelicId.AURA_OVERDRIVE, "交响共鸣",
            "光环太阳花与招财战鼓猫光环加成 +45%，光环覆盖范围 +20%",
            0xFFC58C00, RelicRarity.RARE, "🎶"
        ),

        // ─── 史诗 (构筑质变核心) ───
        RoguelikeRelic(
            RelicId.LONE_WOLF, "孤狼狙击",
            "周围 1.5 格内没有任何友塔的防御塔：攻击 +55%、射程 +22%",
            0xFF6366F1, RelicRarity.EPIC, "🐺"
        ),
        RoguelikeRelic(
            RelicId.ELITE_SQUAD, "密集矩阵",
            "九宫格内每紧邻 1 座友塔，自身攻速 +16%、暴伤 +22%",
            0xFFEC4899, RelicRarity.EPIC, "💠"
        ),
        RoguelikeRelic(
            RelicId.ECHO_CAST, "奥术回响",
            "全体攻击 22% 几率立刻追加 1 发 75% 伤害的追踪奥术回响弹",
            0xFF8B5CF6, RelicRarity.EPIC, "✨"
        ),
        RoguelikeRelic(
            RelicId.ARCANE_OVERLOAD, "超载狂热",
            "立刻获 +2 能量豆；能量豆持续延长 3 秒且额外附带 +50% 暴击率",
            0xFFFF9F1C, RelicRarity.EPIC, "🔋"
        ),
        RoguelikeRelic(
            RelicId.CHRONO_RIFT, "时停裂缝",
            "每 9 秒自动冻结全场怪物 1.2 秒，并造成 4% 已损生命的真实伤害",
            0xFF3B82F6, RelicRarity.EPIC, "⏳"
        ),

        // ─── 禁忌契约 (高风险高回报双刃剑) ───
        RoguelikeRelic(
            RelicId.CURSED_GLASS_CANNON, "血肉献祭契约",
            "【禁忌】全塔攻击 +55% 攻速 +20%｜代价：萝卜生命上限锁定减半",
            0xFFE63946, RelicRarity.CURSED, "🩸"
        ),
        RoguelikeRelic(
            RelicId.CURSED_BLOOD_BOUNTY, "贪婪血税契约",
            "【禁忌】击杀金币 +55% 暴伤 +40%｜代价：全体怪物移速 +16%",
            0xFFD90429, RelicRarity.CURSED, "💀"
        ),
        RoguelikeRelic(
            RelicId.CURSED_IRON_TRIAL, "钢铁试炼契约",
            "【禁忌】立刻获 260 金币 + 280 星尘｜代价：所有怪物护甲与法抗 +30%",
            0xFF9B2226, RelicRarity.CURSED, "⛓️"
        )
    )

    fun pickThree(wave: Int = 1, existingRelics: List<RoguelikeRelic> = emptyList()): List<RoguelikeRelic> {
        val eligible = ALL.filter { candidate ->
            val currentStacks = totalStacks(existingRelics, candidate.id)
            when {
                candidate.id == RelicId.CHEAP_UPGRADE && currentStacks >= 3 -> false
                candidate.isCursed && currentStacks >= 1 -> false
                candidate.isCursed && wave < 3 -> false
                else -> true
            }
        }
        if (eligible.size <= 3) return eligible.shuffled()

        val chosen = mutableListOf<RoguelikeRelic>()
        var cursedPicked = false

        // On Wave 1 starter draft, guarantee at least 1 build-defining RARE/EPIC relic so the run starts exciting!
        if (wave <= 1) {
            val highTier = eligible.filter { it.rarity == RelicRarity.EPIC || it.rarity == RelicRarity.RARE }
            highTier.randomOrNull()?.let { chosen += it }
        }

        var safety = 0
        while (chosen.size < 3 && safety < 40) {
            safety++
            val roll = Random.nextFloat()
            val targetRarity = when {
                wave >= 4 && !cursedPicked && roll < 0.14f -> RelicRarity.CURSED
                roll < 0.34f -> RelicRarity.EPIC
                roll < 0.68f -> RelicRarity.RARE
                else -> RelicRarity.COMMON
            }
            val pool = eligible.filter { it !in chosen && it.rarity == targetRarity && (!it.isCursed || !cursedPicked) }
            val pick = pool.randomOrNull() ?: eligible.filter { it !in chosen && (!it.isCursed || !cursedPicked) }.randomOrNull()
            if (pick != null) {
                chosen += pick
                if (pick.isCursed) cursedPicked = true
            }
        }
        return chosen
    }

    fun totalStacks(relics: List<RoguelikeRelic>, id: RelicId): Int =
        relics.firstOrNull { it.id == id }?.stacks ?: 0
}
