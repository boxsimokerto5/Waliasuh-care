package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ActivityAttendanceRecord
import com.example.data.model.ActivityCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityCategoryDao {
    @Query("SELECT * FROM activity_categories ORDER BY sortOrder ASC, name ASC")
    fun getAllCategories(): Flow<List<ActivityCategory>>

    @Query("SELECT * FROM activity_categories ORDER BY sortOrder ASC, name ASC")
    suspend fun getAllCategoriesList(): List<ActivityCategory>

    @Query("SELECT * FROM activity_categories WHERE schoolId = :schoolId ORDER BY sortOrder ASC, name ASC")
    suspend fun getCategoriesBySchoolList(schoolId: String): List<ActivityCategory>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: ActivityCategory): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<ActivityCategory>)

    @Update
    suspend fun update(category: ActivityCategory)

    @Query("DELETE FROM activity_categories WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM activity_categories WHERE schoolId = :schoolId")
    suspend fun deleteBySchool(schoolId: String)
}

@Dao
interface ActivityAttendanceDao {
    @Query("SELECT * FROM activity_attendance_records ORDER BY dateKey DESC, updatedAt DESC, id DESC")
    fun getAllRecords(): Flow<List<ActivityAttendanceRecord>>

    @Query("SELECT * FROM activity_attendance_records ORDER BY dateKey DESC, updatedAt DESC, id DESC")
    suspend fun getAllRecordsList(): List<ActivityAttendanceRecord>

    @Query("SELECT * FROM activity_attendance_records WHERE schoolId = :schoolId ORDER BY dateKey DESC, updatedAt DESC, id DESC")
    suspend fun getRecordsBySchoolList(schoolId: String): List<ActivityAttendanceRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ActivityAttendanceRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<ActivityAttendanceRecord>)

    @Update
    suspend fun update(record: ActivityAttendanceRecord)

    @Query("DELETE FROM activity_attendance_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM activity_attendance_records WHERE schoolId = :schoolId")
    suspend fun deleteBySchool(schoolId: String)
}
