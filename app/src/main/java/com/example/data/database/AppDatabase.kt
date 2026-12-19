package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.ChildStudentDao
import com.example.data.dao.MedicalRecordDao
import com.example.data.dao.SchoolRegistrationDao
import com.example.data.dao.ShiftMessageDao
import com.example.data.dao.WaliAccountDao
import com.example.data.model.ChildStudent
import com.example.data.model.MedicalRecord
import com.example.data.model.SchoolRegistration
import com.example.data.model.ShiftMessage
import com.example.data.model.WaliAccount
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray

import com.example.data.dao.DeletionLogDao
import com.example.data.dao.FastingRecordDao
import com.example.data.dao.FastingSessionDao
import com.example.data.dao.HaidRecordDao
import com.example.data.dao.MengajiRecordDao
import com.example.data.dao.VisitConfirmationDao
import com.example.data.dao.VisitRecordDao
import com.example.data.dao.VisitSessionDao
import com.example.data.dao.VisitSessionSwapDao
import com.example.data.dao.ParentAccessLinkDao
import com.example.data.dao.ParentExpectationDao
import com.example.data.dao.ParentMessageDao
import com.example.data.dao.KonselingLogDao
import com.example.data.dao.KonselingRecordDao
import com.example.data.dao.TabunganLogDao
import com.example.data.dao.TabunganTransactionDao
import com.example.data.dao.InfoPentingCommentDao
import com.example.data.dao.InfoPentingPostDao
import com.example.data.dao.InfoPentingReactionDao
import com.example.data.dao.SholatRecordDao
import com.example.data.dao.SharedJournalNoteDao
import com.example.data.dao.ShiftHandoverDao
import com.example.data.dao.PelanggaranLogDao
import com.example.data.dao.PelanggaranRecordDao
import com.example.data.dao.PelanggaranRuleDao
import com.example.data.dao.SchoolCalendarNoteDao
import com.example.data.dao.ChatMediaLocalSaveDao
import com.example.data.dao.BibleBookmarkDao
import com.example.data.dao.BibleNoteDao
import com.example.data.dao.ChristianWorshipDao
import com.example.data.dao.ChristianWorshipLocalSaveDao
import com.example.data.dao.HinduScriptureDao
import com.example.data.dao.HinduWorshipDao
import com.example.data.dao.HinduWorshipLocalSaveDao
import com.example.data.dao.WaliGalleryLocalSaveDao
import com.example.data.dao.WaliGalleryPostDao
import com.example.data.dao.WaliScheduleEntryDao
import com.example.data.dao.WaliShiftCodeDao
import com.example.data.dao.ActivityAttendanceDao
import com.example.data.dao.ActivityCategoryDao
import com.example.data.dao.CamScanDao
import com.example.data.dao.ChecklistRecordDao
import com.example.data.dao.ChecklistSessionDao
import com.example.data.model.ActivityAttendanceRecord
import com.example.data.model.ActivityCategory
import com.example.data.model.CamScanRecord
import com.example.data.model.ChecklistRecord
import com.example.data.model.ChecklistSession
import com.example.data.model.BibleBookmark
import com.example.data.model.BibleNote
import com.example.data.model.ChatMediaLocalSave
import com.example.data.model.ChristianWorshipLocalSave
import com.example.data.model.ChristianWorshipRecord
import com.example.data.model.DeletionLog
import com.example.data.model.FastingRecord
import com.example.data.model.FastingSession
import com.example.data.model.HaidRecord
import com.example.data.model.HinduScriptureBookmark
import com.example.data.model.HinduScriptureNote
import com.example.data.model.HinduWorshipLocalSave
import com.example.data.model.HinduWorshipRecord
import com.example.data.model.InfoPentingComment
import com.example.data.model.InfoPentingPost
import com.example.data.model.InfoPentingReaction
import com.example.data.model.KonselingLog
import com.example.data.model.KonselingRecord
import com.example.data.model.MengajiRecord
import com.example.data.model.ParentAccessLink
import com.example.data.model.ParentExpectation
import com.example.data.model.ParentMessage
import com.example.data.model.PelanggaranLog
import com.example.data.model.PelanggaranRecord
import com.example.data.model.PelanggaranRule
import com.example.data.model.SharedJournalNote
import com.example.data.model.ShiftHandoverReport
import com.example.data.model.SchoolCalendarNote
import com.example.data.model.SholatRecord
import com.example.data.model.TabunganLog
import com.example.data.model.TabunganTransaction
import com.example.data.model.VisitConfirmation
import com.example.data.model.VisitRecord
import com.example.data.model.VisitSession
import com.example.data.model.VisitSessionSwap
import com.example.data.model.WaliGalleryLocalSave
import com.example.data.model.WaliGalleryPost
import com.example.data.model.WaliScheduleEntry
import com.example.data.model.WaliShiftCode

@Database(
    entities = [
        ChildStudent::class,
        MedicalRecord::class,
        WaliAccount::class,
        SchoolRegistration::class,
        ShiftMessage::class,
        HaidRecord::class,
        FastingSession::class,
        FastingRecord::class,
        MengajiRecord::class,
        VisitSession::class,
        VisitRecord::class,
        VisitConfirmation::class,
        VisitSessionSwap::class,
        ParentAccessLink::class,
        ParentMessage::class,
        ParentExpectation::class,
        DeletionLog::class,
        TabunganTransaction::class,
        TabunganLog::class,
        KonselingRecord::class,
        KonselingLog::class,
        WaliShiftCode::class,
        WaliScheduleEntry::class,
        InfoPentingPost::class,
        InfoPentingReaction::class,
        InfoPentingComment::class,
        SholatRecord::class,
        WaliGalleryPost::class,
        WaliGalleryLocalSave::class,
        ChatMediaLocalSave::class,
        ChristianWorshipRecord::class,
        ChristianWorshipLocalSave::class,
        BibleBookmark::class,
        BibleNote::class,
        SharedJournalNote::class,
        ShiftHandoverReport::class,
        SchoolCalendarNote::class,
        PelanggaranRecord::class,
        PelanggaranLog::class,
        PelanggaranRule::class,
        HinduWorshipRecord::class,
        HinduWorshipLocalSave::class,
        HinduScriptureBookmark::class,
        HinduScriptureNote::class,
        ActivityCategory::class,
        ActivityAttendanceRecord::class,
        CamScanRecord::class,
        ChecklistSession::class,
        ChecklistRecord::class
    ],
    version = 54,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun childStudentDao(): ChildStudentDao
    abstract fun medicalRecordDao(): MedicalRecordDao
    abstract fun waliAccountDao(): WaliAccountDao
    abstract fun schoolRegistrationDao(): SchoolRegistrationDao
    abstract fun shiftMessageDao(): ShiftMessageDao
    abstract fun haidRecordDao(): HaidRecordDao
    abstract fun fastingSessionDao(): FastingSessionDao
    abstract fun fastingRecordDao(): FastingRecordDao
    abstract fun mengajiRecordDao(): MengajiRecordDao
    abstract fun visitSessionDao(): VisitSessionDao
    abstract fun visitRecordDao(): VisitRecordDao
    abstract fun visitConfirmationDao(): VisitConfirmationDao
    abstract fun visitSessionSwapDao(): VisitSessionSwapDao
    abstract fun parentAccessLinkDao(): ParentAccessLinkDao
    abstract fun parentMessageDao(): ParentMessageDao
    abstract fun parentExpectationDao(): ParentExpectationDao
    abstract fun deletionLogDao(): DeletionLogDao
    abstract fun tabunganTransactionDao(): TabunganTransactionDao
    abstract fun tabunganLogDao(): TabunganLogDao
    abstract fun konselingRecordDao(): KonselingRecordDao
    abstract fun konselingLogDao(): KonselingLogDao
    abstract fun waliShiftCodeDao(): WaliShiftCodeDao
    abstract fun waliScheduleEntryDao(): WaliScheduleEntryDao
    abstract fun infoPentingPostDao(): InfoPentingPostDao
    abstract fun infoPentingReactionDao(): InfoPentingReactionDao
    abstract fun infoPentingCommentDao(): InfoPentingCommentDao
    abstract fun sholatRecordDao(): SholatRecordDao
    abstract fun waliGalleryPostDao(): WaliGalleryPostDao
    abstract fun waliGalleryLocalSaveDao(): WaliGalleryLocalSaveDao
    abstract fun chatMediaLocalSaveDao(): ChatMediaLocalSaveDao
    abstract fun christianWorshipDao(): ChristianWorshipDao
    abstract fun christianWorshipLocalSaveDao(): ChristianWorshipLocalSaveDao
    abstract fun bibleBookmarkDao(): BibleBookmarkDao
    abstract fun bibleNoteDao(): BibleNoteDao
    abstract fun sharedJournalNoteDao(): SharedJournalNoteDao
    abstract fun shiftHandoverDao(): ShiftHandoverDao
    abstract fun schoolCalendarNoteDao(): SchoolCalendarNoteDao
    abstract fun pelanggaranRecordDao(): PelanggaranRecordDao
    abstract fun pelanggaranLogDao(): PelanggaranLogDao
    abstract fun pelanggaranRuleDao(): PelanggaranRuleDao
    abstract fun hinduWorshipDao(): HinduWorshipDao
    abstract fun hinduWorshipLocalSaveDao(): HinduWorshipLocalSaveDao
    abstract fun hinduScriptureDao(): HinduScriptureDao
    abstract fun activityCategoryDao(): ActivityCategoryDao
    abstract fun activityAttendanceDao(): ActivityAttendanceDao
    abstract fun camScanDao(): CamScanDao
    abstract fun checklistSessionDao(): ChecklistSessionDao
    abstract fun checklistRecordDao(): ChecklistRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_6_7 = object : androidx.room.migration.Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE child_students ADD COLUMN schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR'")
                } catch (e: Exception) {
                    // Column may already exist
                }
                try {
                    db.execSQL("ALTER TABLE wali_accounts ADD COLUMN schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR'")
                } catch (e: Exception) {
                    // Column may already exist
                }
            }
        }

        val MIGRATION_7_8 = object : androidx.room.migration.Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("DELETE FROM school_registrations WHERE schoolName LIKE '%Al-Hikmah%' OR schoolName LIKE '%Kasih Mandiri%'")
                } catch (e: Exception) {
                    // Table or data may vary
                }
                try {
                    db.execSQL("DELETE FROM wali_accounts WHERE username IN ('saridevi', 'budisantoso', 'ahmadfauzi', 'dewilestari')")
                } catch (e: Exception) {
                    // Table or data may vary
                }
            }
        }

        val MIGRATION_8_9 = object : androidx.room.migration.Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("DELETE FROM child_students")
                    db.execSQL("DELETE FROM wali_accounts")
                    db.execSQL("DELETE FROM medical_records")
                } catch (e: Exception) {
                    // Table or data may vary
                }
            }
        }

        val MIGRATION_11_12 = object : androidx.room.migration.Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE medical_records ADD COLUMN isInpatient INTEGER NOT NULL DEFAULT 0")
                } catch (e: Exception) {
                    // Column may already exist
                }
                try {
                    db.execSQL("ALTER TABLE medical_records ADD COLUMN inpatientRoom TEXT NOT NULL DEFAULT ''")
                } catch (e: Exception) {
                    // Column may already exist
                }
                try {
                    db.execSQL("ALTER TABLE medical_records ADD COLUMN dischargeDate INTEGER")
                } catch (e: Exception) {
                    // Column may already exist
                }
            }
        }

        val MIGRATION_12_13 = object : androidx.room.migration.Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE medical_records ADD COLUMN createdBy TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE medical_records ADD COLUMN editedBy TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE medical_records ADD COLUMN editedAt INTEGER")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_13_14 = object : androidx.room.migration.Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS fasting_sessions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        sessionDate INTEGER NOT NULL,
                        description TEXT NOT NULL DEFAULT '',
                        isActive INTEGER NOT NULL DEFAULT 1,
                        createdBy TEXT NOT NULL DEFAULT 'Admin Sekolah',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS fasting_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        sessionId INTEGER NOT NULL,
                        sessionTitle TEXT NOT NULL DEFAULT '',
                        sessionDate INTEGER NOT NULL DEFAULT 0,
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentNik TEXT NOT NULL DEFAULT '',
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        studentJenjang TEXT NOT NULL DEFAULT '',
                        isSahurChecked INTEGER NOT NULL DEFAULT 0,
                        sahurCheckedAt INTEGER,
                        sahurCheckedBy TEXT NOT NULL DEFAULT '',
                        isBukaChecked INTEGER NOT NULL DEFAULT 0,
                        bukaCheckedAt INTEGER,
                        bukaCheckedBy TEXT NOT NULL DEFAULT '',
                        waliName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        notes TEXT NOT NULL DEFAULT '',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_14_15 = object : androidx.room.migration.Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS mengaji_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentNik TEXT NOT NULL DEFAULT '',
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        studentJenjang TEXT NOT NULL DEFAULT '',
                        sessionDate INTEGER NOT NULL DEFAULT 0,
                        bookType TEXT NOT NULL DEFAULT 'Iqro''',
                        jilidOrJuz TEXT NOT NULL DEFAULT 'Jilid 1',
                        pageOrVerse TEXT NOT NULL DEFAULT 'Hal. 1',
                        startPage INTEGER,
                        endPage INTEGER,
                        fluencyStatus TEXT NOT NULL DEFAULT 'LANCAR',
                        notes TEXT NOT NULL DEFAULT '',
                        waliName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_15_16 = object : androidx.room.migration.Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE child_students ADD COLUMN district TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_16_17 = object : androidx.room.migration.Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS visit_sessions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        monthYear TEXT NOT NULL DEFAULT '',
                        sessionDatesCsv TEXT NOT NULL DEFAULT '',
                        selectedDistrictsCsv TEXT NOT NULL DEFAULT '',
                        description TEXT NOT NULL DEFAULT '',
                        isActive INTEGER NOT NULL DEFAULT 1,
                        createdBy TEXT NOT NULL DEFAULT 'Admin Sekolah',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS visit_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        sessionId INTEGER NOT NULL,
                        sessionTitle TEXT NOT NULL DEFAULT '',
                        visitDate INTEGER NOT NULL DEFAULT 0,
                        checkedInAt INTEGER NOT NULL DEFAULT 0,
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentNik TEXT NOT NULL DEFAULT '',
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        studentDistrict TEXT NOT NULL DEFAULT '',
                        visitorName TEXT NOT NULL DEFAULT '',
                        visitorRelation TEXT NOT NULL DEFAULT 'Orang Tua / Wali',
                        checkInMethod TEXT NOT NULL DEFAULT 'BARCODE',
                        isOutOfScheduleDistrict INTEGER NOT NULL DEFAULT 0,
                        waliName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        notes TEXT NOT NULL DEFAULT '',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_17_18 = object : androidx.room.migration.Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE child_students ADD COLUMN parentPhone TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE child_students ADD COLUMN assignedWaliUsername TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE child_students ADD COLUMN assignedWaliName TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS parent_access_links (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        studentId INTEGER NOT NULL,
                        studentName TEXT NOT NULL,
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        parentName TEXT NOT NULL DEFAULT '',
                        parentPhone TEXT NOT NULL DEFAULT '',
                        username TEXT NOT NULL,
                        password TEXT NOT NULL,
                        assignedWaliUsername TEXT NOT NULL DEFAULT '',
                        assignedWaliName TEXT NOT NULL DEFAULT '',
                        canViewMengaji INTEGER NOT NULL DEFAULT 1,
                        canViewMedical INTEGER NOT NULL DEFAULT 1,
                        canViewFasting INTEGER NOT NULL DEFAULT 1,
                        canViewHaid INTEGER NOT NULL DEFAULT 1,
                        canViewProfile INTEGER NOT NULL DEFAULT 1,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS parent_messages (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        studentId INTEGER NOT NULL,
                        studentName TEXT NOT NULL DEFAULT '',
                        parentName TEXT NOT NULL DEFAULT '',
                        waliUsername TEXT NOT NULL DEFAULT '',
                        waliName TEXT NOT NULL DEFAULT '',
                        senderRole TEXT NOT NULL DEFAULT 'WALI',
                        senderName TEXT NOT NULL DEFAULT '',
                        messageContent TEXT NOT NULL,
                        isReadByWali INTEGER NOT NULL DEFAULT 0,
                        isReadByParent INTEGER NOT NULL DEFAULT 0,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_18_19 = object : androidx.room.migration.Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE parent_access_links ADD COLUMN canViewHaid INTEGER NOT NULL DEFAULT 1")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE parent_access_links ADD COLUMN canViewProfile INTEGER NOT NULL DEFAULT 1")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_19_20 = object : androidx.room.migration.Migration(19, 20) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS deletion_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        category TEXT NOT NULL,
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentClass TEXT NOT NULL DEFAULT '',
                        recordId INTEGER NOT NULL DEFAULT 0,
                        deletedSummary TEXT NOT NULL DEFAULT '',
                        deletedBy TEXT NOT NULL DEFAULT 'Wali Asuh',
                        deletedByUsername TEXT NOT NULL DEFAULT '',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_20_21 = object : androidx.room.migration.Migration(20, 21) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE wali_accounts ADD COLUMN role TEXT NOT NULL DEFAULT 'WALI'")
                } catch (_: Exception) {
                    // Column may already exist
                }
            }
        }

        val MIGRATION_21_22 = object : androidx.room.migration.Migration(21, 22) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE parent_access_links ADD COLUMN canViewTabungan INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {
                    // Column may already exist
                }
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS tabungan_transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        ownerWaliUsername TEXT NOT NULL DEFAULT '',
                        ownerWaliName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        isPrivate INTEGER NOT NULL DEFAULT 1,
                        transactionType TEXT NOT NULL DEFAULT 'IN',
                        amount INTEGER NOT NULL DEFAULT 0,
                        title TEXT NOT NULL DEFAULT '',
                        notes TEXT NOT NULL DEFAULT '',
                        transactionDate INTEGER NOT NULL DEFAULT 0,
                        status TEXT NOT NULL DEFAULT 'ACTIVE',
                        cancelledBy TEXT NOT NULL DEFAULT '',
                        cancelledReason TEXT NOT NULL DEFAULT '',
                        cancelledAt INTEGER,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS tabungan_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        transactionId INTEGER NOT NULL DEFAULT 0,
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentClass TEXT NOT NULL DEFAULT '',
                        ownerWaliUsername TEXT NOT NULL DEFAULT '',
                        ownerWaliName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        isPrivate INTEGER NOT NULL DEFAULT 1,
                        actionType TEXT NOT NULL DEFAULT 'INPUT_IN',
                        amount INTEGER NOT NULL DEFAULT 0,
                        balanceBefore INTEGER NOT NULL DEFAULT 0,
                        balanceAfter INTEGER NOT NULL DEFAULT 0,
                        summary TEXT NOT NULL DEFAULT '',
                        actorName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        actorUsername TEXT NOT NULL DEFAULT '',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_22_23 = object : androidx.room.migration.Migration(22, 23) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS konseling_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        ownerWaliUsername TEXT NOT NULL DEFAULT '',
                        ownerWaliName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        isConfidential INTEGER NOT NULL DEFAULT 1,
                        entryType TEXT NOT NULL DEFAULT 'SESI',
                        topic TEXT NOT NULL DEFAULT 'ADAPTASI',
                        urgencyLevel TEXT NOT NULL DEFAULT 'RINGAN',
                        moodLevel TEXT NOT NULL DEFAULT 'NETRAL',
                        title TEXT NOT NULL DEFAULT '',
                        summary TEXT NOT NULL DEFAULT '',
                        intervention TEXT NOT NULL DEFAULT '',
                        followUpPlan TEXT NOT NULL DEFAULT '',
                        followUpDate INTEGER,
                        status TEXT NOT NULL DEFAULT 'DIPANTAU',
                        sessionDate INTEGER NOT NULL DEFAULT 0,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS konseling_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        recordId INTEGER NOT NULL DEFAULT 0,
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentClass TEXT NOT NULL DEFAULT '',
                        ownerWaliUsername TEXT NOT NULL DEFAULT '',
                        ownerWaliName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        isConfidential INTEGER NOT NULL DEFAULT 1,
                        actionType TEXT NOT NULL DEFAULT 'INPUT_SESI',
                        summary TEXT NOT NULL DEFAULT '',
                        actorName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        actorUsername TEXT NOT NULL DEFAULT '',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_23_24 = object : androidx.room.migration.Migration(23, 24) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE haid_records ADD COLUMN lastCheckedInAt INTEGER")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE haid_records ADD COLUMN lastCheckInBy TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_24_25 = object : androidx.room.migration.Migration(24, 25) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS wali_shift_codes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        code TEXT NOT NULL,
                        name TEXT NOT NULL,
                        shiftGroup TEXT NOT NULL DEFAULT 'PAGI',
                        zoneLabel TEXT NOT NULL DEFAULT '',
                        timeRange TEXT NOT NULL DEFAULT '',
                        startHour INTEGER NOT NULL DEFAULT 7,
                        endHour INTEGER NOT NULL DEFAULT 15,
                        workHours INTEGER NOT NULL DEFAULT 8,
                        colorHex TEXT NOT NULL DEFAULT '#0284C7',
                        sopNotes TEXT NOT NULL DEFAULT '',
                        sortOrder INTEGER NOT NULL DEFAULT 0,
                        isActive INTEGER NOT NULL DEFAULT 1,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS wali_schedule_entries (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        monthKey TEXT NOT NULL,
                        waliAccountId INTEGER NOT NULL DEFAULT 0,
                        waliUsername TEXT NOT NULL DEFAULT '',
                        waliName TEXT NOT NULL,
                        waliCode TEXT NOT NULL DEFAULT '',
                        sortOrder INTEGER NOT NULL DEFAULT 0,
                        dayCodesJson TEXT NOT NULL DEFAULT '{}',
                        dayPinsJson TEXT NOT NULL DEFAULT '{}',
                        dayLeaveJson TEXT NOT NULL DEFAULT '{}',
                        updatedBy TEXT NOT NULL DEFAULT 'Admin Sekolah',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_25_26 = object : androidx.room.migration.Migration(25, 26) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS info_penting_posts (
                        id INTEGER NOT NULL PRIMARY KEY,
                        schoolId TEXT NOT NULL DEFAULT '__GLOBAL__',
                        title TEXT NOT NULL DEFAULT '',
                        content TEXT NOT NULL DEFAULT '',
                        category TEXT NOT NULL DEFAULT 'PENGUMUMAN',
                        mediaType TEXT NOT NULL DEFAULT 'NONE',
                        mediaUrl TEXT NOT NULL DEFAULT '',
                        fallbackMediaUrl TEXT NOT NULL DEFAULT '',
                        pbRecordId TEXT NOT NULL DEFAULT '',
                        pbCollectionId TEXT NOT NULL DEFAULT '',
                        pbFilename TEXT NOT NULL DEFAULT '',
                        mediaName TEXT NOT NULL DEFAULT '',
                        mediaSizeBytes INTEGER NOT NULL DEFAULT 0,
                        externalLink TEXT NOT NULL DEFAULT '',
                        authorDisplayName TEXT NOT NULL DEFAULT 'Superadmin',
                        authorSchoolName TEXT NOT NULL DEFAULT '',
                        isPinned INTEGER NOT NULL DEFAULT 0,
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS info_penting_reactions (
                        id INTEGER NOT NULL PRIMARY KEY,
                        schoolId TEXT NOT NULL DEFAULT '__GLOBAL__',
                        postId INTEGER NOT NULL DEFAULT 0,
                        userKey TEXT NOT NULL DEFAULT '',
                        userName TEXT NOT NULL DEFAULT '',
                        userSchoolId TEXT NOT NULL DEFAULT '',
                        reactionType TEXT NOT NULL DEFAULT 'NONE',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS info_penting_comments (
                        id INTEGER NOT NULL PRIMARY KEY,
                        schoolId TEXT NOT NULL DEFAULT '__GLOBAL__',
                        postId INTEGER NOT NULL DEFAULT 0,
                        parentCommentId INTEGER NOT NULL DEFAULT 0,
                        replyToAuthorName TEXT NOT NULL DEFAULT '',
                        authorKey TEXT NOT NULL DEFAULT '',
                        authorName TEXT NOT NULL DEFAULT '',
                        authorSchoolId TEXT NOT NULL DEFAULT '',
                        authorSchoolName TEXT NOT NULL DEFAULT '',
                        content TEXT NOT NULL DEFAULT '',
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_26_27 = object : androidx.room.migration.Migration(26, 27) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS parent_expectations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        studentId INTEGER NOT NULL,
                        studentName TEXT NOT NULL DEFAULT '',
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        parentName TEXT NOT NULL DEFAULT '',
                        waliUsername TEXT NOT NULL DEFAULT '',
                        waliName TEXT NOT NULL DEFAULT '',
                        characterFocusCsv TEXT NOT NULL DEFAULT '',
                        characterExpectation TEXT NOT NULL DEFAULT '',
                        adviceFocusNotes TEXT NOT NULL DEFAULT '',
                        parentPrayerMessage TEXT NOT NULL DEFAULT '',
                        isReadByWali INTEGER NOT NULL DEFAULT 0,
                        waliFollowUpNote TEXT NOT NULL DEFAULT '',
                        waliRespondedAt INTEGER NOT NULL DEFAULT 0,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_27_28 = object : androidx.room.migration.Migration(27, 28) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE parent_access_links ADD COLUMN deletionRequested INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE parent_access_links ADD COLUMN deletionReason TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE parent_access_links ADD COLUMN deletionRequestedAt INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_28_29 = object : androidx.room.migration.Migration(28, 29) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE child_students ADD COLUMN photoUrl TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE child_students ADD COLUMN photoFallbackUrl TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE parent_access_links ADD COLUMN studentPhotoUrl TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE parent_access_links ADD COLUMN studentPhotoFallbackUrl TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_29_30 = object : androidx.room.migration.Migration(29, 30) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE wali_accounts ADD COLUMN photoUrl TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE wali_accounts ADD COLUMN photoFallbackUrl TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE wali_accounts ADD COLUMN titlePosition TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE wali_accounts ADD COLUMN employeeCode TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE wali_accounts ADD COLUMN bio TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE wali_accounts ADD COLUMN profileUpdatedAt INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_30_31 = object : androidx.room.migration.Migration(30, 31) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sholat_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        dateKey TEXT NOT NULL,
                        dateMillis INTEGER NOT NULL,
                        waktu TEXT NOT NULL,
                        status TEXT NOT NULL,
                        disciplineTag TEXT NOT NULL DEFAULT '',
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentNik TEXT NOT NULL DEFAULT '',
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        studentJenjang TEXT NOT NULL DEFAULT '',
                        notes TEXT NOT NULL DEFAULT '',
                        inputMethod TEXT NOT NULL DEFAULT 'MANUAL',
                        recordedBy TEXT NOT NULL DEFAULT 'Wali Asuh',
                        recordedByUsername TEXT NOT NULL DEFAULT '',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                try {
                    db.execSQL("ALTER TABLE parent_access_links ADD COLUMN canViewSholat INTEGER NOT NULL DEFAULT 1")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_31_32 = object : androidx.room.migration.Migration(31, 32) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS wali_gallery_posts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        waliUsername TEXT NOT NULL DEFAULT '',
                        waliName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        caption TEXT NOT NULL DEFAULT '',
                        activityTag TEXT NOT NULL DEFAULT 'KEGIATAN',
                        targetScope TEXT NOT NULL DEFAULT 'ALL_MY_STUDENTS',
                        targetStudentIdsCsv TEXT NOT NULL DEFAULT '',
                        photoUrl TEXT NOT NULL DEFAULT '',
                        photoFallbackUrl TEXT NOT NULL DEFAULT '',
                        pbRecordId TEXT NOT NULL DEFAULT '',
                        pbCollectionId TEXT NOT NULL DEFAULT '',
                        pbFilename TEXT NOT NULL DEFAULT '',
                        retentionDays INTEGER NOT NULL DEFAULT 14,
                        expiresAt INTEGER NOT NULL DEFAULT 0,
                        expectedRecipientCount INTEGER NOT NULL DEFAULT 0,
                        downloadedByCsv TEXT NOT NULL DEFAULT '',
                        isMediaPurgedFromServer INTEGER NOT NULL DEFAULT 0,
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS wali_gallery_local_saves (
                        postId INTEGER PRIMARY KEY NOT NULL,
                        localGalleryUri TEXT NOT NULL DEFAULT '',
                        displayFileName TEXT NOT NULL DEFAULT '',
                        savedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_32_33 = object : androidx.room.migration.Migration(32, 33) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val alters = listOf(
                    "ALTER TABLE parent_messages ADD COLUMN photoUrl TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE parent_messages ADD COLUMN photoFallbackUrl TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE parent_messages ADD COLUMN pbRecordId TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE parent_messages ADD COLUMN pbCollectionId TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE parent_messages ADD COLUMN pbFilename TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE parent_messages ADD COLUMN isDownloadedByRecipient INTEGER NOT NULL DEFAULT 0",
                    "ALTER TABLE parent_messages ADD COLUMN isMediaPurgedFromServer INTEGER NOT NULL DEFAULT 0",
                    "ALTER TABLE parent_messages ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0"
                )
                alters.forEach { sql ->
                    try {
                        db.execSQL(sql)
                    } catch (_: Exception) {
                        // Column may already exist
                    }
                }
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chat_media_local_saves (
                        messageId INTEGER PRIMARY KEY NOT NULL,
                        localGalleryUri TEXT NOT NULL DEFAULT '',
                        displayFileName TEXT NOT NULL DEFAULT '',
                        savedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_33_34 = object : androidx.room.migration.Migration(33, 34) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE child_students ADD COLUMN religion TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE parent_access_links ADD COLUMN studentReligion TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS christian_worship_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentNik TEXT NOT NULL DEFAULT '',
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        activityType TEXT NOT NULL DEFAULT 'DOA_PAGI',
                        activityDate INTEGER NOT NULL DEFAULT 0,
                        dateKey TEXT NOT NULL DEFAULT '',
                        title TEXT NOT NULL DEFAULT '',
                        notes TEXT NOT NULL DEFAULT '',
                        waliUsername TEXT NOT NULL DEFAULT '',
                        waliName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        photoUrl TEXT NOT NULL DEFAULT '',
                        photoFallbackUrl TEXT NOT NULL DEFAULT '',
                        localPhotoPath TEXT NOT NULL DEFAULT '',
                        pbRecordId TEXT NOT NULL DEFAULT '',
                        pbCollectionId TEXT NOT NULL DEFAULT '',
                        pbFilename TEXT NOT NULL DEFAULT '',
                        proofUploadedAt INTEGER,
                        proofExpiresAt INTEGER,
                        proofStatus TEXT NOT NULL DEFAULT 'NONE',
                        isMediaPurgedFromServer INTEGER NOT NULL DEFAULT 0,
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS christian_worship_local_saves (
                        recordId INTEGER PRIMARY KEY NOT NULL,
                        localGalleryUri TEXT NOT NULL DEFAULT '',
                        displayFileName TEXT NOT NULL DEFAULT '',
                        savedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_34_35 = object : androidx.room.migration.Migration(34, 35) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE konseling_records ADD COLUMN photoPaths TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE konseling_records ADD COLUMN photoUrls TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_35_36 = object : androidx.room.migration.Migration(35, 36) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS bible_bookmarks (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        ownerWaliUsername TEXT NOT NULL DEFAULT '',
                        ownerWaliName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        bookId TEXT NOT NULL DEFAULT 'JHN',
                        bookNameId TEXT NOT NULL DEFAULT 'Yohanes',
                        bookNameEn TEXT NOT NULL DEFAULT 'John',
                        chapter INTEGER NOT NULL DEFAULT 3,
                        verse INTEGER NOT NULL DEFAULT 16,
                        verseTextId TEXT NOT NULL DEFAULT '',
                        verseTextEn TEXT NOT NULL DEFAULT '',
                        highlightColor TEXT NOT NULL DEFAULT 'GOLD',
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS bible_notes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        ownerWaliUsername TEXT NOT NULL DEFAULT '',
                        ownerWaliName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        bookId TEXT NOT NULL DEFAULT '2TI',
                        bookNameId TEXT NOT NULL DEFAULT '2 Timotius',
                        bookNameEn TEXT NOT NULL DEFAULT '2 Timothy',
                        chapter INTEGER NOT NULL DEFAULT 4,
                        verse INTEGER NOT NULL DEFAULT 1,
                        title TEXT NOT NULL DEFAULT '',
                        content TEXT NOT NULL DEFAULT '',
                        categoryTag TEXT NOT NULL DEFAULT 'RENUNGAN',
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_36_37 = object : androidx.room.migration.Migration(36, 37) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE child_students ADD COLUMN tandemWalisJson TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE child_students ADD COLUMN tandemRequestsJson TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE parent_access_links ADD COLUMN tandemWalisJson TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE konseling_records ADD COLUMN shareWithTandem INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_37_38 = object : androidx.room.migration.Migration(37, 38) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS visit_confirmations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        sessionId INTEGER NOT NULL,
                        sessionTitle TEXT NOT NULL DEFAULT '',
                        visitDate INTEGER NOT NULL DEFAULT 0,
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentNik TEXT NOT NULL DEFAULT '',
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        studentDistrict TEXT NOT NULL DEFAULT '',
                        parentUsername TEXT NOT NULL DEFAULT '',
                        visitorName TEXT NOT NULL DEFAULT '',
                        visitorRelation TEXT NOT NULL DEFAULT 'Orang Tua / Wali',
                        attendanceStatus TEXT NOT NULL DEFAULT 'HADIR',
                        estimatedArrivalTime TEXT NOT NULL DEFAULT '',
                        notes TEXT NOT NULL DEFAULT '',
                        barcodeToken TEXT NOT NULL DEFAULT '',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        confirmedAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                try {
                    db.execSQL("ALTER TABLE parent_access_links ADD COLUMN studentDistrict TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_38_39 = object : androidx.room.migration.Migration(38, 39) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE visit_sessions ADD COLUMN visitTimeRange TEXT NOT NULL DEFAULT '08.00 - 11.00 WIB'")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_39_40 = object : androidx.room.migration.Migration(39, 40) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val alters = listOf(
                    "ALTER TABLE visit_sessions ADD COLUMN publishedToWali INTEGER NOT NULL DEFAULT 1",
                    "ALTER TABLE visit_sessions ADD COLUMN publishedToParent INTEGER NOT NULL DEFAULT 1",
                    "ALTER TABLE visit_sessions ADD COLUMN waliLaunchedAt INTEGER NOT NULL DEFAULT 0",
                    "ALTER TABLE visit_sessions ADD COLUMN parentLaunchedAt INTEGER NOT NULL DEFAULT 0",
                    "ALTER TABLE visit_sessions ADD COLUMN updatedNoticeAfterParentLaunch INTEGER NOT NULL DEFAULT 0"
                )
                alters.forEach { sql ->
                    try {
                        db.execSQL(sql)
                    } catch (_: Exception) {
                        // Column may already exist
                    }
                }
            }
        }

        val MIGRATION_40_41 = object : androidx.room.migration.Migration(40, 41) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS visit_session_swaps (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        monthYear TEXT NOT NULL DEFAULT '',
                        fromSessionId INTEGER NOT NULL,
                        fromSessionTitle TEXT NOT NULL DEFAULT '',
                        toSessionId INTEGER NOT NULL,
                        toSessionTitle TEXT NOT NULL DEFAULT '',
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL DEFAULT '',
                        studentNik TEXT NOT NULL DEFAULT '',
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        studentDistrict TEXT NOT NULL DEFAULT '',
                        reason TEXT NOT NULL DEFAULT '',
                        hadPriorCheckIn INTEGER NOT NULL DEFAULT 0,
                        priorCheckInAt INTEGER NOT NULL DEFAULT 0,
                        swappedByUsername TEXT NOT NULL DEFAULT '',
                        swappedByName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_41_42 = object : androidx.room.migration.Migration(41, 42) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS shared_journal_notes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        category TEXT NOT NULL DEFAULT 'JURNAL',
                        title TEXT NOT NULL DEFAULT '',
                        content TEXT NOT NULL DEFAULT '',
                        checklistJson TEXT NOT NULL DEFAULT '',
                        imageUrlsJson TEXT NOT NULL DEFAULT '',
                        isPinned INTEGER NOT NULL DEFAULT 0,
                        authorUsername TEXT NOT NULL DEFAULT '',
                        authorName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_42_43 = object : androidx.room.migration.Migration(42, 43) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE shared_journal_notes ADD COLUMN checklistJson TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE shared_journal_notes ADD COLUMN imageUrlsJson TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_43_44 = object : androidx.room.migration.Migration(43, 44) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS shift_handovers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        monthKey TEXT NOT NULL DEFAULT '',
                        day INTEGER NOT NULL DEFAULT 1,
                        reportDateMillis INTEGER NOT NULL DEFAULT 0,
                        handoverType TEXT NOT NULL DEFAULT 'PAGI_KE_SORE',
                        status TEXT NOT NULL DEFAULT 'DRAFT',
                        title TEXT NOT NULL DEFAULT '',
                        schoolName TEXT NOT NULL DEFAULT '',
                        serviceUnit TEXT NOT NULL DEFAULT 'Pelayanan Wali Asuh',
                        dateLabel TEXT NOT NULL DEFAULT '',
                        handoverTime TEXT NOT NULL DEFAULT '15:00 WIB',
                        fromShiftLabel TEXT NOT NULL DEFAULT '',
                        toShiftLabel TEXT NOT NULL DEFAULT '',
                        totalStudents INTEGER NOT NULL DEFAULT 0,
                        presentStudents INTEGER NOT NULL DEFAULT 0,
                        sickStudentsCount INTEGER NOT NULL DEFAULT 0,
                        fastingStudentsCount INTEGER NOT NULL DEFAULT 0,
                        payloadJson TEXT NOT NULL DEFAULT '{}',
                        authorUsername TEXT NOT NULL DEFAULT '',
                        authorName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        lastEditedBy TEXT NOT NULL DEFAULT 'Wali Asuh',
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_44_45 = object : androidx.room.migration.Migration(44, 45) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS school_calendar_notes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        dateKey TEXT NOT NULL DEFAULT '',
                        dateMillis INTEGER NOT NULL DEFAULT 0,
                        category TEXT NOT NULL DEFAULT 'AGENDA_SEKOLAH',
                        title TEXT NOT NULL DEFAULT '',
                        description TEXT NOT NULL DEFAULT '',
                        authorUsername TEXT NOT NULL DEFAULT '',
                        authorName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_45_46 = object : androidx.room.migration.Migration(45, 46) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS pelanggaran_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL DEFAULT '',
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentNik TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        studentJenjang TEXT NOT NULL DEFAULT '',
                        ruleCode TEXT NOT NULL DEFAULT 'R-01',
                        riskCategory TEXT NOT NULL DEFAULT 'RINGAN',
                        points INTEGER NOT NULL DEFAULT 5,
                        title TEXT NOT NULL DEFAULT '',
                        chronology TEXT NOT NULL DEFAULT '',
                        location TEXT NOT NULL DEFAULT 'Kelas',
                        witnesses TEXT NOT NULL DEFAULT '',
                        evidenceLocalUri TEXT NOT NULL DEFAULT '',
                        evidenceUrl TEXT NOT NULL DEFAULT '',
                        incidentDate INTEGER NOT NULL DEFAULT 0,
                        slaDeadlineAt INTEGER NOT NULL DEFAULT 0,
                        initialHandlingNote TEXT NOT NULL DEFAULT '',
                        followUpActions TEXT NOT NULL DEFAULT '',
                        followUpStatus TEXT NOT NULL DEFAULT 'BARU',
                        verbalWarningOrder INTEGER NOT NULL DEFAULT 0,
                        parentNotified INTEGER NOT NULL DEFAULT 0,
                        parentNotifiedAt INTEGER NOT NULL DEFAULT 0,
                        linkedKonselingId INTEGER NOT NULL DEFAULT 0,
                        isConfidential INTEGER NOT NULL DEFAULT 0,
                        escalatedToSatgasPusat INTEGER NOT NULL DEFAULT 0,
                        escalatedAt INTEGER NOT NULL DEFAULT 0,
                        resolvedAt INTEGER NOT NULL DEFAULT 0,
                        resolvedBy TEXT NOT NULL DEFAULT '',
                        reportedByName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        reportedByUsername TEXT NOT NULL DEFAULT '',
                        assignedWaliUsername TEXT NOT NULL DEFAULT '',
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS pelanggaran_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        recordId INTEGER NOT NULL DEFAULT 0,
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        actionType TEXT NOT NULL DEFAULT 'INPUT_KASUS',
                        ruleCode TEXT NOT NULL DEFAULT '',
                        pointsDelta INTEGER NOT NULL DEFAULT 0,
                        summary TEXT NOT NULL DEFAULT '',
                        actorName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        actorUsername TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_46_47 = object : androidx.room.migration.Migration(46, 47) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val alters = listOf(
                    "ALTER TABLE tabungan_transactions ADD COLUMN proofPhotoLocalPath TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE tabungan_transactions ADD COLUMN proofPhotoUrl TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE tabungan_transactions ADD COLUMN proofPhotoFallbackUrl TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE tabungan_transactions ADD COLUMN pbCollectionId TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE tabungan_transactions ADD COLUMN pbFilename TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE tabungan_transactions ADD COLUMN proofUploadedAt INTEGER",
                    "ALTER TABLE tabungan_transactions ADD COLUMN proofExpiresAt INTEGER",
                    "ALTER TABLE tabungan_transactions ADD COLUMN proofStatus TEXT NOT NULL DEFAULT 'NONE'",
                    "ALTER TABLE tabungan_transactions ADD COLUMN isMediaPurgedFromServer INTEGER NOT NULL DEFAULT 0"
                )
                alters.forEach { sql ->
                    try {
                        db.execSQL(sql)
                    } catch (_: Exception) {
                        // Column may already exist
                    }
                }
            }
        }

        val MIGRATION_47_48 = object : androidx.room.migration.Migration(47, 48) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS hindu_worship_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentNik TEXT NOT NULL DEFAULT '',
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        activityType TEXT NOT NULL DEFAULT 'TRI_SANDHYA_PAGI',
                        activityDate INTEGER NOT NULL DEFAULT 0,
                        dateKey TEXT NOT NULL DEFAULT '',
                        title TEXT NOT NULL DEFAULT '',
                        notes TEXT NOT NULL DEFAULT '',
                        waliUsername TEXT NOT NULL DEFAULT '',
                        waliName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        photoUrl TEXT NOT NULL DEFAULT '',
                        photoFallbackUrl TEXT NOT NULL DEFAULT '',
                        localPhotoPath TEXT NOT NULL DEFAULT '',
                        pbRecordId TEXT NOT NULL DEFAULT '',
                        pbCollectionId TEXT NOT NULL DEFAULT '',
                        pbFilename TEXT NOT NULL DEFAULT '',
                        proofUploadedAt INTEGER,
                        proofExpiresAt INTEGER,
                        proofStatus TEXT NOT NULL DEFAULT 'NONE',
                        isMediaPurgedFromServer INTEGER NOT NULL DEFAULT 0,
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS hindu_worship_local_saves (
                        recordId INTEGER PRIMARY KEY NOT NULL,
                        localGalleryUri TEXT NOT NULL DEFAULT '',
                        displayFileName TEXT NOT NULL DEFAULT '',
                        savedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS hindu_scripture_bookmarks (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        ownerUsername TEXT NOT NULL DEFAULT '',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        sectionKey TEXT NOT NULL,
                        chapterNumber INTEGER NOT NULL DEFAULT 1,
                        slokaNumber INTEGER NOT NULL DEFAULT 1,
                        title TEXT NOT NULL DEFAULT '',
                        sanskritText TEXT NOT NULL DEFAULT '',
                        translationId TEXT NOT NULL DEFAULT '',
                        translationEn TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS hindu_scripture_notes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        ownerUsername TEXT NOT NULL DEFAULT '',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        referenceLabel TEXT NOT NULL,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        categoryTag TEXT NOT NULL DEFAULT 'Dharma',
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_48_49 = object : androidx.room.migration.Migration(48, 49) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val alters = listOf(
                    "ALTER TABLE shift_messages ADD COLUMN photoUrl TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE shift_messages ADD COLUMN photoFallbackUrl TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE shift_messages ADD COLUMN localPhotoPath TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE shift_messages ADD COLUMN pbRecordId TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE shift_messages ADD COLUMN pbCollectionId TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE shift_messages ADD COLUMN pbFilename TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE shift_messages ADD COLUMN photoUploadedAt INTEGER",
                    "ALTER TABLE shift_messages ADD COLUMN photoExpiresAt INTEGER",
                    "ALTER TABLE shift_messages ADD COLUMN isMediaPurgedFromServer INTEGER NOT NULL DEFAULT 0"
                )
                alters.forEach { sql ->
                    try {
                        db.execSQL(sql)
                    } catch (_: Exception) {
                        // Column may already exist
                    }
                }
            }
        }

        val MIGRATION_49_50 = object : androidx.room.migration.Migration(49, 50) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS pelanggaran_rules (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        sortOrder INTEGER NOT NULL DEFAULT 1,
                        code TEXT NOT NULL DEFAULT 'R-01',
                        riskCategory TEXT NOT NULL DEFAULT 'RINGAN',
                        description TEXT NOT NULL DEFAULT '',
                        defaultPoints INTEGER NOT NULL DEFAULT 5,
                        initialHandling TEXT NOT NULL DEFAULT '',
                        isMandatorySensitive INTEGER NOT NULL DEFAULT 0,
                        isActive INTEGER NOT NULL DEFAULT 1,
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        updatedBy TEXT NOT NULL DEFAULT 'Admin Sekolah',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_50_51 = object : androidx.room.migration.Migration(50, 51) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS activity_categories (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        name TEXT NOT NULL DEFAULT '',
                        description TEXT NOT NULL DEFAULT '',
                        targetScope TEXT NOT NULL DEFAULT 'ALL',
                        accentHex TEXT NOT NULL DEFAULT '#0F766E',
                        sortOrder INTEGER NOT NULL DEFAULT 1,
                        isActive INTEGER NOT NULL DEFAULT 1,
                        isDefault INTEGER NOT NULL DEFAULT 0,
                        createdBy TEXT NOT NULL DEFAULT 'Admin Sekolah',
                        updatedBy TEXT NOT NULL DEFAULT 'Admin Sekolah',
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS activity_attendance_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        categoryId INTEGER NOT NULL DEFAULT 0,
                        categoryName TEXT NOT NULL DEFAULT '',
                        dateKey TEXT NOT NULL DEFAULT '',
                        activityDate INTEGER NOT NULL DEFAULT 0,
                        sessionTitle TEXT NOT NULL DEFAULT '',
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL DEFAULT '',
                        studentNik TEXT NOT NULL DEFAULT '',
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        studentJenjang TEXT NOT NULL DEFAULT '',
                        studentGender TEXT NOT NULL DEFAULT 'L',
                        status TEXT NOT NULL DEFAULT 'HADIR',
                        notes TEXT NOT NULL DEFAULT '',
                        inputMethod TEXT NOT NULL DEFAULT 'MANUAL',
                        recordedByUsername TEXT NOT NULL DEFAULT '',
                        recordedByName TEXT NOT NULL DEFAULT 'Wali Asuh',
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_51_52 = object : androidx.room.migration.Migration(51, 52) {
            override fun migrate(db: SupportSQLiteDatabase) {
                listOf(
                    "ALTER TABLE medical_records ADD COLUMN controlDocLocalPaths TEXT NOT NULL DEFAULT ''",
                    "ALTER TABLE medical_records ADD COLUMN controlDocUrls TEXT NOT NULL DEFAULT ''"
                ).forEach { sql ->
                    try {
                        db.execSQL(sql)
                    } catch (_: Exception) {
                        // Column may already exist
                    }
                }
            }
        }

        val MIGRATION_52_53 = object : androidx.room.migration.Migration(52, 53) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cam_scan_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        ownerRole TEXT NOT NULL DEFAULT 'WALI',
                        ownerLabel TEXT NOT NULL DEFAULT '',
                        pagePathsJson TEXT NOT NULL DEFAULT '[]',
                        pdfPath TEXT NOT NULL DEFAULT '',
                        pageCount INTEGER NOT NULL DEFAULT 0,
                        totalSizeBytes INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_53_54 = object : androidx.room.migration.Migration(53, 54) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS checklist_sessions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL DEFAULT '',
                        targetJenjang TEXT NOT NULL DEFAULT 'SEMUA',
                        isActive INTEGER NOT NULL DEFAULT 1,
                        createdBy TEXT NOT NULL DEFAULT 'Admin Utama',
                        createdById TEXT NOT NULL DEFAULT '',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        sessionDate INTEGER NOT NULL DEFAULT 0,
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS checklist_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        sessionId INTEGER NOT NULL,
                        studentId INTEGER NOT NULL DEFAULT 0,
                        studentName TEXT NOT NULL,
                        studentNis TEXT NOT NULL DEFAULT '',
                        studentClass TEXT NOT NULL DEFAULT '',
                        studentDorm TEXT NOT NULL DEFAULT '',
                        studentJenjang TEXT NOT NULL DEFAULT '',
                        isChecked INTEGER NOT NULL DEFAULT 0,
                        checkedAt INTEGER,
                        checkedById TEXT NOT NULL DEFAULT '',
                        checkedByName TEXT NOT NULL DEFAULT '',
                        notes TEXT NOT NULL DEFAULT '',
                        schoolId TEXT NOT NULL DEFAULT 'SRT1-KDR',
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val appContext = context.applicationContext
                val instance = Room.databaseBuilder(
                    appContext,
                    AppDatabase::class.java,
                    "waliasuh_care.db"
                )
                    .addMigrations(
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_11_12,
                        MIGRATION_12_13,
                        MIGRATION_13_14,
                        MIGRATION_14_15,
                        MIGRATION_15_16,
                        MIGRATION_16_17,
                        MIGRATION_17_18,
                        MIGRATION_18_19,
                        MIGRATION_19_20,
                        MIGRATION_20_21,
                        MIGRATION_21_22,
                        MIGRATION_22_23,
                        MIGRATION_23_24,
                        MIGRATION_24_25,
                        MIGRATION_25_26,
                        MIGRATION_26_27,
                        MIGRATION_27_28,
                        MIGRATION_28_29,
                        MIGRATION_29_30,
                        MIGRATION_30_31,
                        MIGRATION_31_32,
                        MIGRATION_32_33,
                        MIGRATION_33_34,
                        MIGRATION_34_35,
                        MIGRATION_35_36,
                        MIGRATION_36_37,
                        MIGRATION_37_38,
                        MIGRATION_38_39,
                        MIGRATION_39_40,
                        MIGRATION_40_41,
                        MIGRATION_41_42,
                        MIGRATION_42_43,
                        MIGRATION_43_44,
                        MIGRATION_44_45,
                        MIGRATION_45_46,
                        MIGRATION_46_47,
                        MIGRATION_47_48,
                        MIGRATION_48_49,
                        MIGRATION_49_50,
                        MIGRATION_50_51,
                        MIGRATION_51_52,
                        MIGRATION_52_53,
                        MIGRATION_53_54
                    )
                    .addCallback(DatabaseCallback(appContext))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun loadStudentsFromAssets(context: Context): List<ChildStudent> {
            return try {
                val jsonString = context.assets.open("students_data.json").bufferedReader().use { it.readText() }
                val jsonArray = JSONArray(jsonString)
                val list = ArrayList<ChildStudent>(jsonArray.length())
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    list.add(
                        ChildStudent(
                            id = obj.optLong("id", (i + 1).toLong()),
                            name = obj.optString("name", ""),
                            nis = obj.optString("nis", ""),
                            gender = obj.optString("gender", "L"),
                            age = obj.optInt("age", 12),
                            dormitory = obj.optString("dormitory", "Asrama"),
                            classGrade = obj.optString("classGrade", "-"),
                            allergies = obj.optString("allergies", "Tidak ada"),
                            bloodType = obj.optString("bloodType", "-"),
                            emergencyContact = obj.optString("emergencyContact", "Pengasuh Asrama"),
                            specialNotes = obj.optString("specialNotes", ""),
                            nik = com.example.util.StudentCsvParser.cleanDigitsOnly(obj.optString("nik", "")),
                            noKk = com.example.util.StudentCsvParser.cleanDigitsOnly(obj.optString("noKk", "")),
                            birthPlace = obj.optString("birthPlace", ""),
                            birthDate = obj.optString("birthDate", ""),
                            motherName = obj.optString("motherName", ""),
                            address = obj.optString("address", ""),
                            district = obj.optString("district", obj.optString("kecamatan", "")),
                            roomNumber = obj.optString("roomNumber", ""),
                            jenjang = obj.optString("jenjang", ""),
                            schoolId = "SRT1-KDR",
                            parentPhone = obj.optString("parentPhone", obj.optString("noHpOrangTua", "")),
                            religion = com.example.data.model.StudentReligionHelper.normalize(
                                obj.optString("religion", obj.optString("agama", ""))
                            )
                        )
                    )
                }
                list
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }
    }

    private class DatabaseCallback(private val context: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Database dimulai bersih (0 siswa & 0 wali) untuk menjamin multi-tenant isolasi mutlak
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            // Data persisten terjaga aman dan tidak dihapus otomatis
        }
    }
}
