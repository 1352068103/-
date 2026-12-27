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

        fun maxCountForWave(wave: Int, isBoss: Boolean, isElite: Boolean): Int {
            val base = when {
                wave < 3 -> 0
                wave < 15 -> 1
                wave < 35 -> 2
                wave < 60 -> 3
                else -> 4
            }
            return when {
                isBoss -> (base + 1).coerceIn(1, 4)
                isElite -> base.coerceAtLeast(if (wave >= 3) 1 else 0)
                else -> base
            }
        }

        fun rollForMonster(wave: Int, kind: MonsterKind): List<MonsterAffix> {
            val pool = unlockedForWave(wave)
            if (pool.isEmpty()) return emptyList()
            val isBoss = kind == MonsterKind.BOSS
            val isElite = kind == MonsterKind.ELITE
            val count = maxCountForWave(wave, isBoss, isElite)
            if (count <= 0) return emptyList()
            // Regular creeps have progressive chance; elites & bosses always carry affixes
            val chance = when {
                isBoss || isElite -> 1f
                wave < 10 -> 0.28f
                wave < 25 -> 0.48f
                wave < 45 -> 0.68f
                else -> 0.85f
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
        "毒雾降4.2格内塔45%攻速4秒并回血10%",
        4.5f, 32.0, 3.8, 0.66f,
        0xFF5B3B8C, 0xFFC77DFF, 0xFF9D4EDD, 5, 2.5
    ),
    TENGU(
        2, "飓风鹰王", "苍穹飞皇", "羽刃旋风",
        "净化疾冲+110%移速并召唤4只闪电兔",
        4.2f, 30.0, 3.5, 0.76f,
        0xFF216869, 0xFFFFD166, 0xFF2EC4B6, 5, 2.2
    ),
    IBARAKI(
        3, "巨岩魔像", "山岳铁卫", "震地重拳",
        "封印3座防御塔3.2秒并获18%物理护盾",
        4.8f, 36.5, 4.4, 0.64f,
        0xFF5C4D42, 0xFFFF8C24, 0xFFFF6B35, 6, 1.9
    ),
    YUKI_ONNA(
        4, "冰霜女王", "极寒主宰", "暴风雪域",
        "获法术+真伤护盾、冰封3座塔2.8秒并缓速周围",
        4.5f, 33.5, 4.0, 0.67f,
        0xFF1D4E89, 0xFF90E0EF, 0xFFEAF6FF, 5, 3.2
    ),
    SHUTEN(
        5, "烈焰犀王", "火山暴君", "怒火冲锋",
        "回血12%、护甲+18%、狂暴+60%并封锁1座塔",
        4.6f, 39.0, 4.6, 0.63f,
        0xFFD62828, 0xFFFFD166, 0xFFFF7F2A, 6, 2.3
    ),
    TAMAMO(
        6, "幻影狐王", "千面灵怪", "闪现分身",
        "净化突进2.5格并召唤3只泡泡盾怪",
        4.5f, 34.5, 3.8, 0.70f,
        0xFFC9184A, 0xFFFFE066, 0xFFFF758F, 6, 3.0
    ),
    ARAKAWA(
        7, "深海巨鲸", "怒涛领主", "惊涛骇浪",
        "全场友军加速并加三系护盾，自身减伤45%",
        4.4f, 38.0, 4.8, 0.65f,
        0xFF0077B6, 0xFF90E0EF, 0xFF00B4D8, 6, 2.8
    );

    companion object {
        fun forBossWave(wave: Int): BossType {
            val idx = ((wave / 10) - 1).coerceAtLeast(0) % entries.size
            return entries[idx]
        }
    }
}
