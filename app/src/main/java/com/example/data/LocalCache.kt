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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_tickets")
data class CachedTicketEntity(
    @PrimaryKey val bookingCode: String,
    val userId: String,
    val courtName: String,
    val dateLabel: String,
    val timeSlotsCsv: String,
    val totalPrice: Long,
    val status: String,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cached_training_logs")
data class CachedTrainingLogEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val skillCategory: String,
    val score: Int,
    val durationMinutes: Int,
    val notes: String,
    val dateLabel: String,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Dao
interface CachedTicketDao {
    @Query("SELECT * FROM cached_tickets WHERE userId = :userId ORDER BY updatedAtMillis DESC")
    fun observeTicketsForUser(userId: String): Flow<List<CachedTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTickets(tickets: List<CachedTicketEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTicket(ticket: CachedTicketEntity)

    @Query("DELETE FROM cached_tickets WHERE userId = :userId")
    suspend fun clearForUser(userId: String)
}

@Dao
interface CachedTrainingLogDao {
    @Query("SELECT * FROM cached_training_logs WHERE userId = :userId ORDER BY updatedAtMillis DESC")
    fun observeLogsForUser(userId: String): Flow<List<CachedTrainingLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLogs(logs: List<CachedTrainingLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: CachedTrainingLogEntity)
}

@Database(
    entities = [CachedTicketEntity::class, CachedTrainingLogEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class FutsalGoDatabase : RoomDatabase() {
    abstract fun ticketDao(): CachedTicketDao
    abstract fun trainingLogDao(): CachedTrainingLogDao

    companion object {
        @Volatile
        private var instance: FutsalGoDatabase? = null

        fun getInstance(context: Context): FutsalGoDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FutsalGoDatabase::class.java,
                    "futsalgo_offline.db",
                ).build().also { instance = it }
            }
        }
    }
}
