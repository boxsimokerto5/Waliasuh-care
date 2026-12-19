package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ChecklistRecord
import com.example.data.model.ChecklistSession
import kotlinx.coroutines.flow.Flow

@Dao
interface ChecklistSessionDao {
    @Query("SELECT * FROM checklist_sessions WHERE isDeleted = 0 ORDER BY isActive DESC, sessionDate DESC, updatedAt DESC")
    fun getAllSessions(): Flow<List<ChecklistSession>>

    @Query("SELECT * FROM checklist_sessions ORDER BY isActive DESC, sessionDate DESC, updatedAt DESC")
    suspend fun getAllSessionsIncludingDeletedList(): List<ChecklistSession>

    @Query("SELECT * FROM checklist_sessions WHERE schoolId = :schoolId ORDER BY isActive DESC, sessionDate DESC, updatedAt DESC")
    suspend fun getSessionsBySchoolList(schoolId: String): List<ChecklistSession>

    @Query("SELECT * FROM checklist_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionById(id: Long): ChecklistSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: ChecklistSession): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<ChecklistSession>)

    @Update
    suspend fun update(session: ChecklistSession)

    @Query("DELETE FROM checklist_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM checklist_sessions WHERE schoolId = :schoolId")
    suspend fun deleteBySchool(schoolId: String)
}

@Dao
interface ChecklistRecordDao {
    @Query("SELECT * FROM checklist_records WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    fun getAllRecords(): Flow<List<ChecklistRecord>>

    @Query("SELECT * FROM checklist_records ORDER BY updatedAt DESC")
    suspend fun getAllRecordsIncludingDeletedList(): List<ChecklistRecord>

    @Query("SELECT * FROM checklist_records WHERE schoolId = :schoolId ORDER BY updatedAt DESC")
    suspend fun getRecordsBySchoolList(schoolId: String): List<ChecklistRecord>

    @Query("SELECT * FROM checklist_records WHERE sessionId = :sessionId AND isDeleted = 0 ORDER BY studentName ASC")
    suspend fun getRecordsBySessionList(sessionId: Long): List<ChecklistRecord>

    @Query("SELECT * FROM checklist_records WHERE sessionId = :sessionId AND studentId = :studentId AND isDeleted = 0 LIMIT 1")
    suspend fun getRecordBySessionAndStudent(sessionId: Long, studentId: Long): ChecklistRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ChecklistRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<ChecklistRecord>)

    @Update
    suspend fun update(record: ChecklistRecord)

    @Query("DELETE FROM checklist_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM checklist_records WHERE sessionId = :sessionId")
    suspend fun deleteBySession(sessionId: Long)

    @Query("DELETE FROM checklist_records WHERE schoolId = :schoolId")
    suspend fun deleteBySchool(schoolId: String)
}
