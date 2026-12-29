package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

enum class TowerSkinRarity(
    val label: String,
    val color: Color,
    val salvageDust: Int,
    val salvageDiamonds: Int
) {
    FINE("优", Color(0xFF3D7EA6), 15, 20),
    RARE("珍", Color(0xFF8A4DB8), 30, 35),
    EPIC("绝", Color(0xFFD98218), 60, 60),
    MYTHIC("极", Color(0xFFC9352B), 120, 100)
}

enum class TowerSkinId(
    val displayName: String,
    val rarity: TowerSkinRarity,
    val baseHex: Long,
    val plateHex: Long,
    val accentHex: Long,
    val glowHex: Long,
    val desc: String,
    val hasOrbitSparks: Boolean = false,
    val hasCrownRim: Boolean = false
) {
    DEFAULT(
        "阳光原木", TowerSkinRarity.FINE, 0xFFFFF8E8, 0xFF000000, 0xFF000000, 0x00000000,
        "清新果园木石底座，保留各塔原本色彩"
    ),
    CRIMSON_LOTUS(
        "火焰甜橙", TowerSkinRarity.RARE, 0xFF5A2110, 0xFFFF6B35, 0xFFFFE066, 0xFFFF8C24,
        "活力甜橙底座搭配烈焰流光外环"
    ),
    JADE_BAMBOO(
        "翡翠青叶", TowerSkinRarity.RARE, 0xFF14382B, 0xFF26A65B, 0xFFA8E6CF, 0xFF52C77E,
        "温润翡翠玉石底座与嫩绿草韵"
    ),
    VIOLET_THUNDER(
        "紫晶雷星", TowerSkinRarity.RARE, 0xFF2B1942, 0xFF7B2CBF, 0xFFE0AAFF, 0xFF9D4EDD,
        "炫彩紫晶台座与星芒脉动光晕", hasOrbitSparks = true
    ),
    GLACIER_CRYSTAL(
        "冰魄琉璃", TowerSkinRarity.EPIC, 0xFF102C42, 0xFF2A6F97, 0xFFCAF0F8, 0xFF48CAE4,
        "晶莹冰晶棱台与霜雪环绕粒子", hasOrbitSparks = true
    ),
    SAKURA_STORM(
        "蜜桃糖霜", TowerSkinRarity.EPIC, 0xFF5A223A, 0xFFFF5C8A, 0xFFFFE5EE, 0xFFFF99BA,
        "甜美蜜桃粉金底座与飞舞糖粒", hasOrbitSparks = true
    ),
    INK_SHADOW(
        "星空玄铁", TowerSkinRarity.EPIC, 0xFF161A28, 0xFF2B3A55, 0xFFA8DADC, 0xFF64DFDF,
        "深邃星空合金台座搭配青光锋刃"
    ),
    IMPERIAL_GOLD(
        "皇家纯金", TowerSkinRarity.MYTHIC, 0xFF4A3206, 0xFFD99B26, 0xFFFFF3B0, 0xFFFFD84D,
        "纯金皇冠底座与闪耀金色辉光", hasOrbitSparks = true, hasCrownRim = true
    ),
    AZURE_DRAGON(
        "苍穹幻蓝", TowerSkinRarity.MYTHIC, 0xFF0A2438, 0xFF0077B6, 0xFF90E0EF, 0xFF00B4D8,
        "海洋波纹台座，盘旋青色星辉", hasOrbitSparks = true, hasCrownRim = true
    ),
    VERMILION_PHOENIX(
        "炽阳火羽", TowerSkinRarity.MYTHIC, 0xFF45100A, 0xFFE63946, 0xFFFFD166, 0xFFFF6B35,
        "火羽冠冕台座与炽热日轮光环", hasOrbitSparks = true, hasCrownRim = true
    ),
    FROST_TIGER(
        "银月白霜", TowerSkinRarity.EPIC, 0xFF1D2430, 0xFF4A5568, 0xFFE2E8F0, 0xFF90E0EF,
        "银白战甲台座与冷月微光", hasCrownRim = true
    ),
    CELESTIAL_AMATERASU(
        "星光圣殿", TowerSkinRarity.MYTHIC, 0xFF422804, 0xFFF5B727, 0xFFFFFFFF, 0xFFFFE066,
        "圣光彩虹日轮底座，至高辉耀", hasOrbitSparks = true, hasCrownRim = true
    )
}

enum class PermBuffId(
    val displayName: String,
    val descPerLevel: String,
    val accentHex: Long,
    val maxLevel: Int = 10
) {
    PERM_ATK("力量徽章", "全体防御塔基础攻击 +5%/级", 0xFFFF6B35),
    PERM_SPD("疾速发条", "全体防御塔基础攻速 +4%/级", 0xFF1E847F),
    PERM_CRIT("幸运四叶", "全体防御塔暴击率 +2.5%/级", 0xFFE63946),
    PERM_CRIT_DMG("爆裂核心", "全体防御塔暴击伤害 +8%/级", 0xFFFF8C24),
    PERM_PIERCE("穿甲尖峰", "全体防御塔破甲 +2%/级", 0xFF5B4B9E),
    PERM_RANGE("望远镜片", "全体防御塔射程 +3%/级", 0xFF264653),
    PERM_AURA("共振水晶", "所有辅助光环效果 +6%/级", 0xFFF5B727),
    PERM_START_GOLD("开局存钱", "每局初始金币 +20/级", 0xFFE09F3E),
    PERM_CORE_HP("超级肥料", "萝卜核心初始生命 +2/级", 0xFF26A65B),
    PERM_GOLD_GAIN("金豆收益", "击杀怪物金币 +4%/级", 0xFFD99B26)
}

enum class AchievementId(
    val displayName: String,
    val desc: String,
    val target: Int,
    val rewardMagatama: Int,
    val rewardEssence: Int,
    val accentHex: Long
) {
    WAVE_5("初露锋芒", "最高波数达到第 5 波", 5, 80, 30, 0xFF4CA986),
    WAVE_20("无尽行者", "最高波数达到第 20 波", 20, 150, 60, 0xFF3A86FF),
    WAVE_40("破晓守卫", "最高波数达到第 40 波", 40, 260, 110, 0xFF8A4DB8),
    WAVE_60("果园传说", "最高波数达到第 60 波", 60, 420, 180, 0xFFFF3E6C),
    KILL_100("防线新星", "累计击败 100 只怪兽", 100, 90, 35, 0xFFFF6B35),
    KILL_1000("怪兽克星", "累计击败 1000 只怪兽", 1000, 240, 100, 0xFFE63946),
    BOSS_1("首战告捷", "累计击破 1 位巨型首领", 1, 100, 45, 0xFFFF8C24),
    BOSS_7("讨伐七王", "累计击破 7 位巨型首领", 7, 320, 140, 0xFF9B2226),
    TOWER_BUILD_10("筑城大师", "单局同时建造 10 座防御塔", 10, 80, 30, 0xFF26A65B),
    AURA_STACK_3("光环共鸣", "单座防御塔叠加 ≥3 层光环", 3, 120, 50, 0xFFF5B727),
    TOWER_LV_20("登峰造极", "单座防御塔升级至 Lv.20", 20, 160, 70, 0xFFFFD84D),
    SOUL_EPIC("芯片觉醒", "获得 1 件绝/极品质芯片", 1, 100, 40, 0xFFFF8C24),
    SOUL_PLUS_15("完美强化", "将任意芯片强化至 +15", 15, 220, 95, 0xFFFF3E6C),
    SOUL_COLLECT_20("芯片收藏家", "累计持有或曾获 20 件芯片", 20, 140, 60, 0xFF8A4DB8),
    GACHA_1("初次扭蛋", "在扭蛋机累计抽卡 1 次", 1, 60, 25, 0xFFD5A6FF),
    GACHA_20("欧皇驾到", "在扭蛋机累计抽卡 20 次", 20, 240, 100, 0xFFFFB703)
}

enum class GachaItemKind(val label: String, val colorHex: Long) {
    MITAMA("装备散件", 0xFF8A4DB8),
    PERM_BUFF("永久祝福", 0xFF26A65B),
    TOWER_SKIN("塔外观", 0xFFF5B727),
    CARROT_OUTFIT("萝卜装扮", 0xFFFF76AD),
    GOLDEN_RELIC("金色肉鸽天赋", 0xFFFFD700)
}

data class GachaPullResult(
    val kind: GachaItemKind,
    val title: String,
    val subtitle: String,
    val rarityColorHex: Long,
    val isDuplicateRefund: Boolean = false,
    val soul: MitamaSoul? = null,
    val buffId: PermBuffId? = null,
    val skinId: TowerSkinId? = null,
    val carrotOutfitId: String? = null,
    val relic: RoguelikeRelic? = null
)

object GachaPool {
    const val SINGLE_COST = 60
    const val TEN_COST = 540
    const val PITY_LIMIT = 40
    const val GOLDEN_RELIC_RATE = 0.10f // 概率精确调至 0.1 (10%)！

    fun rollOne(
        waveRef: Int,
        pityCount: Int,
        ownedSkins: Set<TowerSkinId>,
        permBuffLevels: Map<PermBuffId, Int>,
        unlockedGoldenRelics: Set<RelicId> = emptySet()
    ): GachaPullResult {
        val forceHigh = pityCount >= PITY_LIMIT - 1
        val r = Random.nextFloat()

        val pickKind = when {
            // 保底机制：必出金色品质！70%出金色肉鸽天赋，30%出金色/神话外观！绝不产出已移出卡池的金装备！
            forceHigh && r < 0.30f -> GachaItemKind.TOWER_SKIN
            forceHigh -> GachaItemKind.GOLDEN_RELIC
            // 基础概率：金色肉鸽天赋精确为 0.1 (10%)！
            r < GOLDEN_RELIC_RATE -> GachaItemKind.GOLDEN_RELIC
            r < 0.22f -> GachaItemKind.TOWER_SKIN // 12% 塔外观
            r < 0.52f -> GachaItemKind.PERM_BUFF // 30% 永久祝福
            else -> GachaItemKind.MITAMA // 48% 基础散件 (金装已移除，金装只能换！)
        }

        return when (pickKind) {
            GachaItemKind.GOLDEN_RELIC -> {
                val pool = RelicCatalog.ALL.filter { it.rarity == RelicRarity.EPIC || it.rarity == RelicRarity.CURSED }
                val chosen = (pool.ifEmpty { RelicCatalog.ALL }).random()
                val dup = chosen.id in unlockedGoldenRelics
                GachaPullResult(
                    kind = GachaItemKind.GOLDEN_RELIC,
                    title = "金色天赋 · ${chosen.name}",
                    subtitle = if (dup) "重复天赋×1 · 转化为 100钻石 + 40金晶" else "开局全局携带 · ${chosen.desc}",
                    rarityColorHex = 0xFFFFD700,
                    isDuplicateRefund = dup,
                    relic = chosen
                )
            }

            GachaItemKind.TOWER_SKIN -> {
                val pool = TowerSkinId.entries.filter { it != TowerSkinId.DEFAULT }
                val sr = Random.nextFloat()
                val targetRarity = when {
                    forceHigh && sr < 0.18f -> TowerSkinRarity.MYTHIC
                    forceHigh -> TowerSkinRarity.EPIC
                    sr < 0.008f -> TowerSkinRarity.MYTHIC
                    sr < 0.035f -> TowerSkinRarity.EPIC
                    else -> TowerSkinRarity.RARE
                }
                val byRarity = pool.filter { it.rarity == targetRarity }
                val chosen = (byRarity.ifEmpty { pool }).random()
                val dup = chosen in ownedSkins
                GachaPullResult(
                    kind = GachaItemKind.TOWER_SKIN,
                    title = chosen.displayName,
                    subtitle = if (dup) "重复外观×1 · 可去外观/商店分解得 ${chosen.rarity.salvageDust}金晶" else "${chosen.rarity.label} · ${chosen.desc}",
                    rarityColorHex = when (chosen.rarity) {
                        TowerSkinRarity.MYTHIC -> 0xFFFF3E6C
                        TowerSkinRarity.EPIC -> 0xFFFF8C24
                        TowerSkinRarity.RARE -> 0xFF8A4DB8
                        TowerSkinRarity.FINE -> 0xFF2C93D6
                    },
                    isDuplicateRefund = dup,
                    skinId = chosen
                )
            }

            GachaItemKind.PERM_BUFF -> {
                val buff = PermBuffId.entries.random()
                val curLv = permBuffLevels[buff] ?: 0
                val isMax = curLv >= buff.maxLevel
                GachaPullResult(
                    kind = GachaItemKind.PERM_BUFF,
                    title = buff.displayName,
                    subtitle = if (isMax) "已满级 · 转化为 65钻石 + 35星尘" else "Lv.$curLv → Lv.${curLv + 1} · ${buff.descPerLevel}",
                    rarityColorHex = buff.accentHex,
                    isDuplicateRefund = isMax,
                    buffId = buff
                )
            }

            GachaItemKind.MITAMA -> {
                // 📢 卡池已彻底移除金装备！金装备只能在商店兑换或工坊合成！
                // 卡池只掉落基础合成散件 (绝不产生 Epic / Mythic 金色成装)
                val soul = MitamaGenerator.generate(
                    wave = maxOf(waveRef, 12),
                    forceComponent = true
                )
                val colorHex = when (soul.rarity) {
                    MitamaRarity.MYTHIC -> 0xFFC9352B
                    MitamaRarity.EPIC -> 0xFFD98218
                    MitamaRarity.RARE -> 0xFF8A4DB8
                    MitamaRarity.FINE -> 0xFF3D7EA6
                    MitamaRarity.COMMON -> 0xFF7D8C75
                }
                GachaPullResult(
                    kind = GachaItemKind.MITAMA,
                    title = "基础散件 · ${soul.set.displayName}",
                    subtitle = "${soul.slotRoman()}号位散件 · 可在工坊二合一合成神装",
                    rarityColorHex = colorHex,
                    soul = soul
                )
            }

            GachaItemKind.CARROT_OUTFIT -> CarrotOutfitGachaPool.rollOne(pityCount, emptySet())
        }
    }
}
