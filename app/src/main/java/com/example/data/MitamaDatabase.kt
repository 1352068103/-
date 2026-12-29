package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.game.StoryCatalog
import com.example.game.AchievementId
import com.example.game.MitamaRarity
import com.example.game.MitamaSet
import com.example.game.MitamaSoul
import com.example.game.MitamaStatType
import com.example.game.MitamaSubStat
import com.example.game.PermBuffId
import com.example.game.RelicId
import com.example.game.TowerSkinId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "mitama_souls")
data class MitamaEntity(
    @PrimaryKey val id: String,
    val setId: String,
    val slot: Int,
    val rarityName: String,
    val level: Int,
    val mainTypeName: String,
    val mainBaseValue: Float,
    val substatsSerialized: String,
    val locked: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val soulEssence: Int = 150,
    val magatama: Int = 600,
    val bestWave: Int = 0,
    val totalKills: Int = 0,
    val bossesDefeated: Int = 0,
    val runsPlayed: Int = 0,
    val totalPulls: Int = 0,
    val pityCounter: Int = 0,
    val maxTowerLevelEver: Int = 1,
    val maxTowersBuiltRun: Int = 0,
    val maxAuraStacksEver: Int = 0,
    val maxSoulLevelEver: Int = 0,
    val hasEpicOrMythicSoul: Boolean = false,
    val totalSoulsObtained: Int = 6,
    val selectedMapId: String = "sakura_garden",
    val activeSkinName: String = TowerSkinId.DEFAULT.name,
    val unlockedSkinsSerialized: String = TowerSkinId.DEFAULT.name,
    val permBuffsSerialized: String = "",
    val claimedAchievementsSerialized: String = "",
    val mapBestWavesSerialized: String = "",
    val claimedStorySerialized: String = "",
    val runeDust: Int = 80,
    val skinDuplicatesSerialized: String = "",
    val activeCarrotOutfitId: String = "classic",
    val unlockedCarrotOutfitsSerialized: String = "classic",
    val carrotOutfitDuplicatesSerialized: String = "",
    val outfitPityCounter: Int = 0,
    val simulatedRechargeYuan: Int = 0,
    val rechargeVoucherBalance: Int = 0,
    val simulatedFirstPurchasedIdsSerialized: String = "",
    val unlockedGoldenRelicsSerialized: String = ""
) {
    fun unlockedGoldenRelicIds(): Set<RelicId> {
        if (unlockedGoldenRelicsSerialized.isBlank()) return emptySet()
        return unlockedGoldenRelicsSerialized.split(",")
            .mapNotNull { runCatching { RelicId.valueOf(it) }.getOrNull() }
            .toSet()
    }

    fun unlockedSkins(): Set<TowerSkinId> =
        unlockedSkinsSerialized.split(",")
            .mapNotNull { runCatching { TowerSkinId.valueOf(it) }.getOrNull() }
            .toSet() + TowerSkinId.DEFAULT

    fun activeSkin(): TowerSkinId =
        runCatching { TowerSkinId.valueOf(activeSkinName) }.getOrDefault(TowerSkinId.DEFAULT)

    fun permBuffLevels(): Map<PermBuffId, Int> {
        if (permBuffsSerialized.isBlank()) return emptyMap()
        return permBuffsSerialized.split(";").mapNotNull { entry ->
            val p = entry.split(":")
            if (p.size == 2) {
                val id = runCatching { PermBuffId.valueOf(p[0]) }.getOrNull()
                val lv = p[1].toIntOrNull()
                if (id != null && lv != null && lv > 0) id to lv else null
            } else null
        }.toMap()
    }

    fun claimedAchievements(): Set<AchievementId> {
        if (claimedAchievementsSerialized.isBlank()) return emptySet()
        return claimedAchievementsSerialized.split(",")
            .mapNotNull { runCatching { AchievementId.valueOf(it) }.getOrNull() }
            .toSet()
    }

    fun achievementProgress(id: AchievementId): Int = when (id) {
        AchievementId.WAVE_5, AchievementId.WAVE_20, AchievementId.WAVE_40, AchievementId.WAVE_60 -> bestWave
        AchievementId.KILL_100, AchievementId.KILL_1000 -> totalKills
        AchievementId.BOSS_1, AchievementId.BOSS_7 -> bossesDefeated
        AchievementId.TOWER_BUILD_10 -> maxTowersBuiltRun
        AchievementId.AURA_STACK_3 -> maxAuraStacksEver
        AchievementId.TOWER_LV_20 -> maxTowerLevelEver
        AchievementId.SOUL_EPIC -> if (hasEpicOrMythicSoul) 1 else 0
        AchievementId.SOUL_PLUS_15 -> maxSoulLevelEver
        AchievementId.SOUL_COLLECT_20 -> totalSoulsObtained
        AchievementId.GACHA_1, AchievementId.GACHA_20 -> totalPulls
    }

    fun unclaimedAchievementCount(): Int {
        val claimed = claimedAchievements()
        return AchievementId.entries.count { it !in claimed && achievementProgress(it) >= it.target }
    }

    fun mapBestWaves(): Map<String, Int> {
        if (mapBestWavesSerialized.isBlank()) return emptyMap()
        return mapBestWavesSerialized.split(";").mapNotNull { entry ->
            val p = entry.split(":")
            if (p.size == 2) {
                val w = p[1].toIntOrNull()
                if (w != null && w > 0) p[0] to w else null
            } else null
        }.toMap()
    }

    fun bestWaveForMap(mapId: String): Int = mapBestWaves()[mapId] ?: 0

    fun claimedStoryRewards(): Set<String> =
        if (claimedStorySerialized.isBlank()) emptySet()
        else claimedStorySerialized.split(",").filter { it.isNotBlank() }.toSet()

    fun unclaimedStoryRewardCount(): Int {
        val claimed = claimedStoryRewards()
        return StoryCatalog.allTiers().count { tier ->
            tier.id !in claimed && bestWaveForMap(tier.mapId) >= tier.targetWave
        }
    }

    fun skinDuplicates(): Map<TowerSkinId, Int> {
        if (skinDuplicatesSerialized.isBlank()) return emptyMap()
        return skinDuplicatesSerialized.split(";").mapNotNull { entry ->
            val p = entry.split(":")
            if (p.size == 2) {
                val id = runCatching { TowerSkinId.valueOf(p[0]) }.getOrNull()
                val cnt = p[1].toIntOrNull()
                if (id != null && cnt != null && cnt > 0) id to cnt else null
            } else null
        }.toMap()
    }

    fun totalDuplicateSkins(): Int = skinDuplicates().values.sum()

    fun unlockedCarrotOutfitIds(): Set<String> =
        unlockedCarrotOutfitsSerialized.split(",")
            .filter { it.isNotBlank() }
            .toSet() + "classic"

    fun activeCarrotOutfit(): com.example.game.CarrotOutfit =
        com.example.game.CarrotOutfitCatalog.findById(activeCarrotOutfitId)

    fun simulatedFirstPurchasedIds(): Set<String> =
        if (simulatedFirstPurchasedIdsSerialized.isBlank()) emptySet()
        else simulatedFirstPurchasedIdsSerialized.split(",").filter { it.isNotBlank() }.toSet()

    fun simulatedVipLevel(): com.example.game.SimulatedVipLevel =
        com.example.game.SimulatedRechargeCatalog.vipForYuan(simulatedRechargeYuan)

    fun carrotOutfitDuplicates(): Map<String, Int> {
        if (carrotOutfitDuplicatesSerialized.isBlank()) return emptyMap()
        return carrotOutfitDuplicatesSerialized.split(";").mapNotNull { entry ->
            val p = entry.split(":")
            if (p.size == 2) {
                val cnt = p[1].toIntOrNull()
                if (p[0].isNotBlank() && cnt != null && cnt > 0) p[0] to cnt else null
            } else null
        }.toMap()
    }

    fun totalDuplicateCarrotOutfits(): Int = carrotOutfitDuplicates().values.sum()
}

fun serializePermBuffs(map: Map<PermBuffId, Int>): String =
    map.entries.filter { it.value > 0 }.joinToString(";") { "${it.key.name}:${it.value}" }

fun serializeMapBestWaves(map: Map<String, Int>): String =
    map.entries.filter { it.value > 0 }.joinToString(";") { "${it.key}:${it.value}" }

fun serializeSkinDuplicates(map: Map<TowerSkinId, Int>): String =
    map.entries.filter { it.value > 0 }.joinToString(";") { "${it.key.name}:${it.value}" }

fun serializeCarrotOutfitDuplicates(map: Map<String, Int>): String =
    map.entries.filter { it.value > 0 }.joinToString(";") { "${it.key}:${it.value}" }

@Dao
interface MitamaDao {
    @Query("SELECT * FROM mitama_souls ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<MitamaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MitamaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<MitamaEntity>)

    @Query("DELETE FROM mitama_souls WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM mitama_souls WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("SELECT COUNT(*) FROM mitama_souls")
    suspend fun count(): Int
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: PlayerProfileEntity)
}

@Database(
    entities = [MitamaEntity::class, PlayerProfileEntity::class],
    version = 8,
    exportSchema = false
)
abstract class MitamaDatabase : RoomDatabase() {
    abstract fun mitamaDao(): MitamaDao
    abstract fun profileDao(): ProfileDao

    companion object {
        @Volatile
        private var INSTANCE: MitamaDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_profile ADD COLUMN mapBestWavesSerialized TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN claimedStorySerialized TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_profile ADD COLUMN runeDust INTEGER NOT NULL DEFAULT 80")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN skinDuplicatesSerialized TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_profile ADD COLUMN activeCarrotOutfitId TEXT NOT NULL DEFAULT 'classic'")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN unlockedCarrotOutfitsSerialized TEXT NOT NULL DEFAULT 'classic'")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN carrotOutfitDuplicatesSerialized TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN outfitPityCounter INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_profile ADD COLUMN simulatedRechargeYuan INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN simulatedFirstPurchasedIdsSerialized TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_profile ADD COLUMN unlockedGoldenRelicsSerialized TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_profile ADD COLUMN rechargeVoucherBalance INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): MitamaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MitamaDatabase::class.java,
                    "mitama_td.db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { INSTANCE = it }
            }
        }
    }
}

fun MitamaSoul.toEntity(): MitamaEntity {
    val serialized = substats.joinToString(";") { "${it.type.name}:${it.value}" }
    return MitamaEntity(
        id = id,
        setId = set.id,
        slot = slot,
        rarityName = rarity.name,
        level = level,
        mainTypeName = mainType.name,
        mainBaseValue = mainBaseValue,
        substatsSerialized = serialized,
        locked = locked
    )
}

fun MitamaEntity.toDomain(): MitamaSoul {
    val legacyMapped = when (setId) {
        "seductress" -> MitamaSet.INFINITY_EDGE
        "shadow" -> MitamaSet.GIANT_SLAYER
        "watcher" -> MitamaSet.SHOJIN // overpowered execute removed!
        "fortune" -> MitamaSet.BLOOD_GOLD
        "claws" -> MitamaSet.LAST_WHISPER
        "kyoukotsu" -> MitamaSet.RABADON
        "snow" -> MitamaSet.FROZEN_HEART
        "scarlet" -> MitamaSet.HURRICANE
        "nuri" -> MitamaSet.SUNFIRE_AURA
        "tomb" -> MitamaSet.JEWELED_GAUNTLET
        else -> MitamaSet.entries.firstOrNull { it.id == setId } ?: MitamaSet.COMP_SWORD
    }
    val rarity = runCatching { MitamaRarity.valueOf(rarityName) }.getOrDefault(
        if (legacyMapped.isComponent) MitamaRarity.COMMON else MitamaRarity.EPIC
    )
    val mainType = runCatching { MitamaStatType.valueOf(mainTypeName) }.getOrDefault(MitamaStatType.ATK_PCT)
    val subs = substatsSerialized
        .split(";")
        .mapNotNull { part ->
            val pieces = part.split(":")
            if (pieces.size == 2) {
                val t = runCatching { MitamaStatType.valueOf(pieces[0]) }.getOrNull()
                val v = pieces[1].toFloatOrNull()
                if (t != null && v != null) MitamaSubStat(t, v) else null
            } else null
        }
    return MitamaSoul(
        id = id,
        set = legacyMapped,
        slot = slot.coerceIn(1, 3),
        rarity = rarity,
        level = level,
        mainType = mainType,
        mainBaseValue = mainBaseValue,
        substats = subs,
        equippedTowerId = null,
        locked = locked
    )
}

class MitamaRepository(private val db: MitamaDatabase) {
    private val mitamaDao = db.mitamaDao()
    private val profileDao = db.profileDao()

    val soulsFlow: Flow<List<MitamaSoul>> = mitamaDao.observeAll()
        .map { list -> list.map { it.toDomain() } }

    val profileFlow: Flow<PlayerProfileEntity> = profileDao.observeProfile()
        .map { it ?: PlayerProfileEntity() }

    suspend fun ensureInitialized(starterSouls: List<MitamaSoul>) {
        if (profileDao.getProfileOnce() == null) {
            profileDao.upsert(PlayerProfileEntity())
        }
        if (mitamaDao.count() == 0) {
            mitamaDao.upsertAll(starterSouls.map { it.toEntity() })
        }
    }

    suspend fun saveSoul(soul: MitamaSoul) = mitamaDao.upsert(soul.toEntity())

    suspend fun saveSouls(souls: List<MitamaSoul>) {
        if (souls.isNotEmpty()) mitamaDao.upsertAll(souls.map { it.toEntity() })
    }

    suspend fun deleteSouls(ids: List<String>) {
        if (ids.isNotEmpty()) mitamaDao.deleteByIds(ids)
    }

    suspend fun updateProfile(transform: (PlayerProfileEntity) -> PlayerProfileEntity) {
        val current = profileDao.getProfileOnce() ?: PlayerProfileEntity()
        profileDao.upsert(transform(current))
    }
}
