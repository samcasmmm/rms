package com.tionix.rms.core.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "scan_logs")
data class ScanLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workflowType: String,
    val stepName: String,
    val barcode: String,
    val timestamp: Long,
    val synced: Boolean = false
)

@Dao
interface ScanLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScanLog(log: ScanLogEntity)

    @Query("SELECT * FROM scan_logs ORDER BY timestamp DESC")
    fun getAllScanLogs(): Flow<List<ScanLogEntity>>

    @Query("SELECT * FROM scan_logs WHERE synced = 0")
    suspend fun getUnsyncedLogs(): List<ScanLogEntity>

    @Query("UPDATE scan_logs SET synced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Long>)
}

@Database(entities = [ScanLogEntity::class], version = 1, exportSchema = false)
abstract class RmsDatabase : RoomDatabase() {
    abstract fun scanLogDao(): ScanLogDao
}
