package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CamScanRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface CamScanDao {
    @Query("SELECT * FROM cam_scan_records ORDER BY updatedAt DESC")
    fun getAllRecords(): Flow<List<CamScanRecord>>

    @Query("SELECT * FROM cam_scan_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CamScanRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: CamScanRecord): Long

    @Update
    suspend fun update(record: CamScanRecord)

    @Query("DELETE FROM cam_scan_records WHERE id = :id")
    suspend fun deleteById(id: Long)
}
