package com.mestrando.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.ColumnInfo
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "campaigns")
data class Campaign(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    @ColumnInfo(defaultValue = "'2024'") val ruleset: String = "2024",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "sessions",
    foreignKeys = [ForeignKey(
        entity = Campaign::class,
        parentColumns = ["id"],
        childColumns = ["campaignId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("campaignId")]
)
data class GameSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val campaignId: Long,
    val title: String,
    val summary: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "entries",
    foreignKeys = [
        ForeignKey(
            entity = GameSession::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Campaign::class,
            parentColumns = ["id"],
            childColumns = ["campaignId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("campaignId")]
)
data class SessionEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long?,
    val campaignId: Long?,
    val category: String,
    val title: String,
    val description: String = "",
    @ColumnInfo(defaultValue = "'{}'") val detailsJson: String = "{}",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "campaign_maps",
    foreignKeys = [ForeignKey(entity = Campaign::class, parentColumns = ["id"], childColumns = ["campaignId"], onDelete = ForeignKey.CASCADE)]
)
data class CampaignMap(
    @PrimaryKey val campaignId: Long,
    val imageUri: String? = null,
    @ColumnInfo(defaultValue = "'[]'") val markersJson: String = "[]"
)

@Dao
interface MestrandoDao {
    @Query("SELECT * FROM campaigns ORDER BY createdAt DESC")
    fun observeCampaigns(): Flow<List<Campaign>>

    @Insert suspend fun insertCampaign(campaign: Campaign)
    @androidx.room.Update suspend fun updateCampaign(campaign: Campaign)
    @Delete suspend fun deleteCampaign(campaign: Campaign)

    @Query("SELECT * FROM sessions WHERE campaignId = :campaignId ORDER BY createdAt DESC")
    fun observeSessions(campaignId: Long): Flow<List<GameSession>>

    @Insert suspend fun insertSession(session: GameSession)
    @androidx.room.Update suspend fun updateSession(session: GameSession)
    @Delete suspend fun deleteSession(session: GameSession)

    @Query("SELECT * FROM entries WHERE sessionId = :sessionId ORDER BY createdAt DESC")
    fun observeEntries(sessionId: Long): Flow<List<SessionEntry>>

    @Query("SELECT * FROM entries WHERE campaignId = :campaignId ORDER BY createdAt DESC")
    fun observeCampaignEntries(campaignId: Long): Flow<List<SessionEntry>>

    @Query("SELECT * FROM campaign_maps WHERE campaignId = :campaignId LIMIT 1")
    fun observeCampaignMap(campaignId: Long): Flow<CampaignMap?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCampaignMap(map: CampaignMap)

    @Query("SELECT campaigns.ruleset FROM campaigns INNER JOIN sessions ON campaigns.id = sessions.campaignId WHERE sessions.id = :sessionId LIMIT 1")
    fun observeRulesetForSession(sessionId: Long): Flow<String?>

    @Insert suspend fun insertEntry(entry: SessionEntry)
    @androidx.room.Update suspend fun updateEntry(entry: SessionEntry)
    @Delete suspend fun deleteEntry(entry: SessionEntry)
}

@Database(entities = [Campaign::class, GameSession::class, SessionEntry::class, CampaignMap::class], version = 5, exportSchema = false)
abstract class MestrandoDatabase : RoomDatabase() {
    abstract fun dao(): MestrandoDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE campaigns ADD COLUMN ruleset TEXT NOT NULL DEFAULT '2024'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE entries ADD COLUMN detailsJson TEXT NOT NULL DEFAULT '{}'")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE entries_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        sessionId INTEGER,
                        campaignId INTEGER,
                        category TEXT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        detailsJson TEXT NOT NULL DEFAULT '{}',
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(sessionId) REFERENCES sessions(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(campaignId) REFERENCES campaigns(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                database.execSQL("""
                    INSERT INTO entries_new (id, sessionId, campaignId, category, title, description, detailsJson, createdAt)
                    SELECT
                        id,
                        CASE WHEN category IN ('NPCs', 'Dungeons', 'Cidades') THEN NULL ELSE sessionId END,
                        CASE WHEN category IN ('NPCs', 'Dungeons', 'Cidades')
                            THEN (SELECT campaignId FROM sessions WHERE sessions.id = entries.sessionId)
                            ELSE NULL END,
                        category, title, description, detailsJson, createdAt
                    FROM entries
                """.trimIndent())
                database.execSQL("DROP TABLE entries")
                database.execSQL("ALTER TABLE entries_new RENAME TO entries")
                database.execSQL("CREATE INDEX index_entries_sessionId ON entries(sessionId)")
                database.execSQL("CREATE INDEX index_entries_campaignId ON entries(campaignId)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS campaign_maps (
                        campaignId INTEGER NOT NULL PRIMARY KEY,
                        imageUri TEXT,
                        markersJson TEXT NOT NULL DEFAULT '[]',
                        FOREIGN KEY(campaignId) REFERENCES campaigns(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
            }
        }

        @Volatile private var instance: MestrandoDatabase? = null
        fun get(context: Context): MestrandoDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, MestrandoDatabase::class.java, "mestrando.db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5).build().also { instance = it }
        }
    }
}