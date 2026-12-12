package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.SchoolCalendarNote
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolCalendarNoteDao {
    @Query("SELECT * FROM school_calendar_notes WHERE isDeleted = 0 ORDER BY dateKey ASC, updatedAt DESC, createdAt DESC")
    fun getAllActiveNotes(): Flow<List<SchoolCalendarNote>>

    @Query("SELECT * FROM school_calendar_notes ORDER BY dateKey ASC, updatedAt DESC, createdAt DESC")
    suspend fun getAllNotesIncludingDeletedList(): List<SchoolCalendarNote>

    @Query("SELECT * FROM school_calendar_notes WHERE schoolId = :schoolId AND isDeleted = 0 ORDER BY dateKey ASC, updatedAt DESC, createdAt DESC")
    suspend fun getNotesBySchoolList(schoolId: String): List<SchoolCalendarNote>

    @Query("SELECT * FROM school_calendar_notes WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SchoolCalendarNote?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: SchoolCalendarNote): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<SchoolCalendarNote>)

    @Update
    suspend fun update(note: SchoolCalendarNote)

    @Query("DELETE FROM school_calendar_notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM school_calendar_notes WHERE schoolId = :schoolId")
    suspend fun deleteBySchool(schoolId: String)
}
