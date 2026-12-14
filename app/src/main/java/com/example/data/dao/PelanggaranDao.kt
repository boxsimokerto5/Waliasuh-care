package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.PelanggaranLog
import com.example.data.model.PelanggaranRecord
import com.example.data.model.PelanggaranRule
import kotlinx.coroutines.flow.Flow

@Dao
interface PelanggaranRuleDao {
    @Query("SELECT * FROM pelanggaran_rules WHERE isDeleted = 0 ORDER BY sortOrder ASC, code ASC")
    fun getAllRules(): Flow<List<PelanggaranRule>>

    @Query("SELECT * FROM pelanggaran_rules ORDER BY sortOrder ASC, code ASC")
    suspend fun getAllRulesIncludingDeletedList(): List<PelanggaranRule>

    @Query("SELECT * FROM pelanggaran_rules WHERE schoolId = :schoolId ORDER BY sortOrder ASC, code ASC")
    suspend fun getRulesBySchoolList(schoolId: String): List<PelanggaranRule>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: PelanggaranRule): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<PelanggaranRule>)

    @Update
    suspend fun update(rule: PelanggaranRule)

    @Query("DELETE FROM pelanggaran_rules WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM pelanggaran_rules WHERE schoolId = :schoolId")
    suspend fun deleteBySchool(schoolId: String)
}

@Dao
interface PelanggaranRecordDao {
    @Query("SELECT * FROM pelanggaran_records WHERE isDeleted = 0 ORDER BY incidentDate DESC, updatedAt DESC")
    fun getAllRecords(): Flow<List<PelanggaranRecord>>

    @Query("SELECT * FROM pelanggaran_records ORDER BY incidentDate DESC, updatedAt DESC")
    suspend fun getAllRecordsIncludingDeletedList(): List<PelanggaranRecord>

    @Query("SELECT * FROM pelanggaran_records WHERE schoolId = :schoolId ORDER BY incidentDate DESC, updatedAt DESC")
    suspend fun getRecordsBySchoolList(schoolId: String): List<PelanggaranRecord>

    @Query("SELECT * FROM pelanggaran_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PelanggaranRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: PelanggaranRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<PelanggaranRecord>)

    @Update
    suspend fun update(record: PelanggaranRecord)

    @Query("DELETE FROM pelanggaran_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM pelanggaran_records WHERE schoolId = :schoolId")
    suspend fun deleteBySchool(schoolId: String)
}

@Dao
interface PelanggaranLogDao {
    @Query("SELECT * FROM pelanggaran_logs ORDER BY createdAt DESC")
    fun getAllLogs(): Flow<List<PelanggaranLog>>

    @Query("SELECT * FROM pelanggaran_logs WHERE schoolId = :schoolId ORDER BY createdAt DESC")
    suspend fun getLogsBySchoolList(schoolId: String): List<PelanggaranLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: PelanggaranLog): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<PelanggaranLog>)

    @Query("DELETE FROM pelanggaran_logs WHERE schoolId = :schoolId")
    suspend fun deleteBySchool(schoolId: String)
}
