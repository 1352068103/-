package com.example.game

enum class MonsterAffix(
    val id: Int,
    val label: String,
    val shortTag: String,
    val minWave: Int,
    val colorHex: Long,
    val desc: String
) {
    SWIFT(1, "疾风", "疾", 3, 0xFF2D936C, "移速 +24%"),
    IRON_SKIN(2, "铁壁", "铁", 4, 0xFF5C6B73, "护甲 +45%"),
    VIGOROUS(3, "巨躯", "巨", 5, 0xFF9D0208, "最大生命 +40%"),
    BOUNTY_MARK(4, "悬赏", "赏", 6, 0xFFD99B26, "生命 +25%，击杀金币 +60%"),
    REGEN(5, "自愈", "愈", 7, 0xFF4CA986, "每秒回复 1.8% 最大生命"),
    SHIELDED(6, "御灵盾", "盾", 11, 0xFF3A86FF, "出场附带物理/法术/真伤三系护盾"),
    HASTE_RESIST(7, "坚韧", "韧", 10, 0xFF6D4C41, "减速与冰冻时间 -45%"),
    CRIT_GUARD(8, "刚体", "刚", 12, 0xFF4A5759, "受到的暴击伤害 -30%"),
    FIREPROOF(9, "避火", "抗火", 14, 0xFFD9532F, "灼烧伤害 -60%"),
    ANTIDOTE(10, "百毒", "抗毒", 15, 0xFF558B2F, "中毒伤害 -60%"),
    SPLITTER(11, "裂变", "裂", 16, 0xFF9B4F96, "死亡分裂 2 只小纸妖"),
    SPRINT_BURST(12, "狂奔", "狂", 18, 0xFFE63946, "血量<40% 时移速 +45%"),
    GOLDEN_CARAPACE(13, "金甲", "金", 19, 0xFFC58C00, "前 2.2s 受到伤害 -40%"),
    ANTI_ARMOR_SHRED(14, "不屈", "屈", 20, 0xFF3D405B, "破甲削减效果 -50%"),
    UNSTOPPABLE(15, "霸体", "霸", 22, 0xFF7B2D26, "免疫眩晕与冰冻"),
    WARLORD_AURA(16, "统领", "领", 25, 0xFFB83227, "周围 2.5 格友军移速 +18%"),
    PHASE_DODGE(17, "残影", "闪", 28, 0xFF5B4B9E, "14% 几率闪避非追踪攻击"),
    REFLECT_CURSE(18, "咒缚", "咒", 30, 0xFF7F4F9E, "受击时使周围塔攻速 -10%"),
    SOUL_STEAL(19, "噬魂", "噬", 34, 0xFF3C096C, "漏入萝卜额外扣 1 点生命"),
    BLOOD_FRENZY(20, "狂血", "血", 38, 0xFFA4161A, "每损 20% 血，护甲+15% 速+8%"),
    POLE_VAULT(21, "撑杆", "杆", 4, 0xFFE76F51, "血量低于80%时撑杆跃前2.2格"),
    IMP_THROW(22, "掷鬼", "鬼", 8, 0xFF8338EC, "血量低于50%时往前抛2只小飞鼠");

    companion object {
        fun unlockedForWave(wave: Int): List<MonsterAffix> =
            entries.filter { wave >= it.minWave }

        fun maxCountForWave(
            wave: Int,
            isBoss: Boolean,
            isElite: Boolean,
            difficulty: DifficultyMode = DifficultyMode.STANDARD
        ): Int {
            val effWave = when (difficulty) {
                DifficultyMode.STANDARD -> wave
                DifficultyMode.CHALLENGE -> wave + 3
                DifficultyMode.INFERNO -> wave + 6
                DifficultyMode.SIEGE -> wave + 10
                DifficultyMode.ZOMBIE -> wave + 2
            }
            val base = when {
                effWave < 3 -> 0
                effWave < 15 -> 1
                effWave < 35 -> 2
                effWave < 60 -> 3
                else -> 4
            }
            return when {
                isBoss -> (base + 1).coerceIn(1, 4)
                isElite -> base.coerceAtLeast(if (effWave >= 3) 1 else 0)
                else -> base
            }
        }

        fun rollForMonster(
            wave: Int,
            kind: MonsterKind,
            difficulty: DifficultyMode = DifficultyMode.STANDARD
        ): List<MonsterAffix> {
            val effWave = when (difficulty) {
                DifficultyMode.STANDARD -> wave
                DifficultyMode.CHALLENGE -> wave + 3
                DifficultyMode.INFERNO -> wave + 6
                DifficultyMode.SIEGE -> wave + 10
                DifficultyMode.ZOMBIE -> wave + 2
            }
            val shieldedMinWave = when (difficulty) {
                DifficultyMode.STANDARD -> MonsterAffix.SHIELDED.minWave
                DifficultyMode.CHALLENGE -> 10
                DifficultyMode.INFERNO -> 13
                DifficultyMode.SIEGE -> 11
                DifficultyMode.ZOMBIE -> 9
            }
            val pool = unlockedForWave(effWave).filter {
                it != MonsterAffix.SHIELDED || wave >= shieldedMinWave
            }
            if (pool.isEmpty()) return emptyList()
            val isBoss = kind == MonsterKind.BOSS
            val isElite = kind == MonsterKind.ELITE
            val count = maxCountForWave(wave, isBoss, isElite, difficulty)
            if (count <= 0) return emptyList()
            val diffBonus = when (difficulty) {
                DifficultyMode.STANDARD -> 0f
                DifficultyMode.CHALLENGE -> 0.14f
                DifficultyMode.INFERNO -> 0.25f
                DifficultyMode.SIEGE -> 0.38f
                DifficultyMode.ZOMBIE -> 0.10f
            }
            val chance = when {
                isBoss || isElite -> 1f
                effWave < 10 -> 0.28f + diffBonus
                effWave < 25 -> 0.48f + diffBonus
                effWave < 45 -> 0.68f + diffBonus
                else -> 0.85f + diffBonus
            }
            if (kotlin.random.Random.nextFloat() > chance) return emptyList()
            return pool.shuffled().take(count)
        }
    }
}

enum class BossType(
    val order: Int,
    val displayName: String,
    val title: String,
    val skillName: String,
    val skillDesc: String,
    val skillCooldown: Float,
    val hpMult: Double,
    val armorMult: Double,
    val speedMult: Float,
    val bodyHex: Long,
    val accentHex: Long,
    val ringHex: Long,
    val coreDamage: Int,
    val magicResistMult: Double = 2.4
) {
    OROCHI(
        1, "剧毒蟒王", "森林毒霸", "毒雾喷吐",
        "毒雾降4.2格内塔35%攻速3秒并回血4%",
        7.8f, 18.0, 2.3, 0.66f,
        0xFF5B3B8C, 0xFFC77DFF, 0xFF9D4EDD, 5, 1.8
    ),
    TENGU(
        2, "飓风鹰王", "苍穹飞皇", "羽刃旋风",
        "净化疾冲+110%移速并召唤4只闪电兔",
        7.5f, 16.5, 2.1, 0.76f,
        0xFF216869, 0xFFFFD166, 0xFF2EC4B6, 5, 1.6
    ),
    IBARAKI(
        3, "巨岩魔像", "山岳铁卫", "震地重拳",
        "封印2座防御塔2.2秒并获10%物理护盾",
        8.2f, 20.0, 2.6, 0.64f,
        0xFF5C4D42, 0xFFFF8C24, 0xFFFF6B35, 6, 1.5
    ),
    YUKI_ONNA(
        4, "冰霜女王", "极寒主宰", "暴风雪域",
        "获法术+真伤护盾、冰封2座塔2秒并缓速周围",
        8.0f, 18.5, 2.4, 0.67f,
        0xFF1D4E89, 0xFF90E0EF, 0xFFEAF6FF, 5, 2.2
    ),
    SHUTEN(
        5, "烈焰犀王", "火山暴君", "怒火冲锋",
        "回血5%、护甲+6%、狂暴+60%并封锁1座塔",
        8.0f, 21.5, 2.7, 0.63f,
        0xFFD62828, 0xFFFFD166, 0xFFFF7F2A, 6, 1.7
    ),
    TAMAMO(
        6, "幻影狐王", "千面灵怪", "闪现分身",
        "净化突进2.5格并召唤3只泡泡盾怪",
        7.8f, 19.0, 2.3, 0.70f,
        0xFFC9184A, 0xFFFFE066, 0xFFFF758F, 6, 2.1
    ),
    ARAKAWA(
        7, "深海巨鲸", "怒涛领主", "惊涛骇浪",
        "全场友军加速并加护盾，自身减伤35%",
        8.2f, 21.0, 2.8, 0.65f,
        0xFF0077B6, 0xFF90E0EF, 0xFF00B4D8, 6, 2.0
    );

    companion object {
        fun forBossWave(wave: Int): BossType {
            val idx = ((wave / 10) - 1).coerceAtLeast(0) % entries.size
            return entries[idx]
        }
    }
}
