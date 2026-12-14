package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hindu_scripture_bookmarks")
data class HinduScriptureBookmark(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val ownerUsername: String = "",
    val schoolId: String = "SRT1-KDR",
    val sectionKey: String, // "GITA" | "SARASAMUCCAYA" | "PUJA"
    val chapterNumber: Int = 1,
    val slokaNumber: Int = 1,
    val title: String = "",
    val sanskritText: String = "",
    val translationId: String = "",
    val translationEn: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hindu_scripture_notes")
data class HinduScriptureNote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val ownerUsername: String = "",
    val schoolId: String = "SRT1-KDR",
    val referenceLabel: String,
    val title: String,
    val content: String,
    val categoryTag: String = "Dharma",
    val updatedAt: Long = System.currentTimeMillis()
)

data class BhagavadGitaChapterSpec(
    val chapter: Int,
    val sanskritTitle: String,
    val titleId: String,
    val titleEn: String,
    val totalVersesInCanon: Int,
    val summaryId: String,
    val summaryEn: String,
    val slokas: List<HinduSlokaItem>
)

data class HinduSlokaItem(
    val sourceKey: String, // "GITA" | "SARASAMUCCAYA"
    val chapter: Int,
    val slokaNumber: Int,
    val label: String,
    val sanskritTranslit: String,
    val pronunciationHint: String = "",
    val translationId: String,
    val translationEn: String,
    val studentReflectionId: String,
    val studentReflectionEn: String
)

data class HinduPujaPrayerSpec(
    val id: String,
    val category: String, // "TRI_SANDHYA" | "PANCA_SEMBAH" | "DOA_HARIAN"
    val titleId: String,
    val titleEn: String,
    val timeHintId: String,
    val timeHintEn: String,
    val mantras: List<HinduMantraVerse>
)

data class HinduMantraVerse(
    val stepNumber: Int,
    val subTitleId: String,
    val subTitleEn: String,
    val mantraText: String,
    val meaningId: String,
    val meaningEn: String
)

data class HinduSacredDaySpec(
    val id: String,
    val titleId: String,
    val titleEn: String,
    val cycleId: String,
    val cycleEn: String,
    val essenceId: String,
    val essenceEn: String
)
