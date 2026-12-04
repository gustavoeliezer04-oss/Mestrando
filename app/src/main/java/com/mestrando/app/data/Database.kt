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
    foreignKeys = [ForeignKey(
        entity = GameSession::class,
        parentColumns = ["id"],
        childColumns = ["sessionId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("sessionId")]
)
data class SessionEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val category: String,
    val title: String,
    val description: String = "",
    @ColumnInfo(defaultValue = "'{}'") val detailsJson: String = "{}",
    val createdAt: Long = System.currentTimeMillis()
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

    @Query("SELECT campaigns.ruleset FROM campaigns INNER JOIN sessions ON campaigns.id = sessions.campaignId WHERE sessions.id = :sessionId LIMIT 1")
    fun observeRulesetForSession(sessionId: Long): Flow<String?>

    @Insert suspend fun insertEntry(entry: SessionEntry)
    @androidx.room.Update suspend fun updateEntry(entry: SessionEntry)
    @Delete suspend fun deleteEntry(entry: SessionEntry)
}

@Database(entities = [Campaign::class, GameSession::class, SessionEntry::class], version = 3, exportSchema = false)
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

        @Volatile private var instance: MestrandoDatabase? = null
        fun get(context: Context): MestrandoDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, MestrandoDatabase::class.java, "mestrando.db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
        }
    }
}