package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.HinduScriptureBookmark
import com.example.data.model.HinduScriptureNote
import com.example.data.model.HinduWorshipLocalSave
import com.example.data.model.HinduWorshipRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface HinduWorshipDao {
    @Query("SELECT * FROM hindu_worship_records WHERE isDeleted = 0 ORDER BY activityDate DESC, createdAt DESC")
    fun getAllRecords(): Flow<List<HinduWorshipRecord>>

    @Query("SELECT * FROM hindu_worship_records ORDER BY activityDate DESC, createdAt DESC")
    suspend fun getAllRecordsIncludingDeletedList(): List<HinduWorshipRecord>

    @Query("SELECT * FROM hindu_worship_records WHERE schoolId = :schoolId AND isDeleted = 0 ORDER BY activityDate DESC, createdAt DESC")
    suspend fun getRecordsBySchoolList(schoolId: String): List<HinduWorshipRecord>

    @Query("SELECT * FROM hindu_worship_records WHERE id = :id LIMIT 1")
    suspend fun getRecordById(id: Long): HinduWorshipRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: HinduWorshipRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRecords(records: List<HinduWorshipRecord>)

    @Update
    suspend fun updateRecord(record: HinduWorshipRecord)

    @Delete
    suspend fun deleteRecord(record: HinduWorshipRecord)

    @Query("DELETE FROM hindu_worship_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM hindu_worship_records WHERE schoolId = :schoolId")
    suspend fun deleteBySchool(schoolId: String)
}

@Dao
interface HinduWorshipLocalSaveDao {
    @Query("SELECT * FROM hindu_worship_local_saves ORDER BY savedAt DESC")
    fun getAllLocalSaves(): Flow<List<HinduWorshipLocalSave>>

    @Query("SELECT * FROM hindu_worship_local_saves WHERE recordId = :recordId LIMIT 1")
    suspend fun getByRecordId(recordId: Long): HinduWorshipLocalSave?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocalSave(save: HinduWorshipLocalSave)

    @Query("DELETE FROM hindu_worship_local_saves WHERE recordId = :recordId")
    suspend fun deleteByRecordId(recordId: Long)
}

@Dao
interface HinduScriptureDao {
    @Query("SELECT * FROM hindu_scripture_bookmarks ORDER BY createdAt DESC")
    fun getAllBookmarks(): Flow<List<HinduScriptureBookmark>>

    @Query("SELECT * FROM hindu_scripture_notes ORDER BY updatedAt DESC")
    fun getAllNotes(): Flow<List<HinduScriptureNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: HinduScriptureBookmark): Long

    @Delete
    suspend fun deleteBookmark(bookmark: HinduScriptureBookmark)

    @Query("DELETE FROM hindu_scripture_bookmarks WHERE sectionKey = :sectionKey AND chapterNumber = :chapter AND slokaNumber = :sloka")
    suspend fun deleteBookmarkByKey(sectionKey: String, chapter: Int, sloka: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: HinduScriptureNote): Long

    @Delete
    suspend fun deleteNote(note: HinduScriptureNote)
}
