package com.example.data.remote.pocketbase

import android.content.Context
import android.util.Log
import com.example.data.model.ChecklistRecord
import com.example.data.model.ChecklistSession
import com.example.data.model.SharedJournalHelper
import com.example.data.repository.HealthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Sinkronisasi lintas-HP modul Checklist menggunakan mirror tersembunyi di koleksi PocketBase
 * `shared_journal_notes` (sehingga langsung aktif tanpa perlu membuat koleksi baru di server).
 */
object ChecklistPocketBaseSync {
    private const val TAG = "ChecklistPocketBaseSync"
    private const val COLLECTION_JOURNAL = "shared_journal_notes"

    // Offset deterministik agar ID mirror Checklist tidak pernah bentrok dengan catatan jurnal atau modul lain
    private const val SESSION_ID_OFFSET = 7_100_000_000_000L
    private const val RECORD_ID_OFFSET = 7_200_000_000_000L

    private fun sessionMirrorLocalId(id: Long): Long =
        SESSION_ID_OFFSET + (if (id > 0L) id else PocketBaseIdCodec.stablePositiveHash("chk_sess_$id"))

    private fun recordMirrorLocalId(id: Long): Long =
        RECORD_ID_OFFSET + (if (id > 0L) id else PocketBaseIdCodec.stablePositiveHash("chk_rec_$id"))

    private fun sessionToMirrorDto(model: ChecklistSession): PbSharedJournalNoteDto {
        val mirrorId = sessionMirrorLocalId(model.id)
        val payload = JSONObject()
            .put("localId", model.id)
            .put("title", model.title)
            .put("description", model.description)
            .put("targetJenjang", model.targetJenjang)
            .put("isActive", model.isActive)
            .put("createdBy", model.createdBy)
            .put("createdById", model.createdById)
            .put("schoolId", model.schoolId.ifBlank { "SRT1-KDR" })
            .put("sessionDate", model.sessionDate)
            .put("isDeleted", model.isDeleted)
            .put("createdAt", model.createdAt)
            .put("updatedAt", model.updatedAt)
            .toString()

        return PbSharedJournalNoteDto(
            id = PocketBaseIdCodec.toPbId(mirrorId),
            localId = mirrorId,
            schoolId = model.schoolId.ifBlank { "SRT1-KDR" },
            category = SharedJournalHelper.CATEGORY_CHECKLIST_SESSION_MIRROR,
            title = model.title.take(120),
            content = payload,
            checklistJson = "",
            imageUrlsJson = "",
            isPinned = false,
            authorUsername = model.createdById.ifBlank { "admin" },
            authorName = model.createdBy.ifBlank { "Admin Utama" },
            isDeleted = model.isDeleted,
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    private fun recordToMirrorDto(model: ChecklistRecord): PbSharedJournalNoteDto {
        val mirrorId = recordMirrorLocalId(model.id)
        val payload = JSONObject()
            .put("localId", model.id)
            .put("sessionId", model.sessionId)
            .put("studentId", model.studentId)
            .put("studentName", model.studentName)
            .put("studentNis", model.studentNis)
            .put("studentClass", model.studentClass)
            .put("studentDorm", model.studentDorm)
            .put("studentJenjang", model.studentJenjang)
            .put("isChecked", model.isChecked)
            .put("checkedAt", model.checkedAt ?: 0L)
            .put("checkedById", model.checkedById)
            .put("checkedByName", model.checkedByName)
            .put("notes", model.notes)
            .put("schoolId", model.schoolId.ifBlank { "SRT1-KDR" })
            .put("isDeleted", model.isDeleted)
            .put("createdAt", model.createdAt)
            .put("updatedAt", model.updatedAt)
            .toString()

        return PbSharedJournalNoteDto(
            id = PocketBaseIdCodec.toPbId(mirrorId),
            localId = mirrorId,
            schoolId = model.schoolId.ifBlank { "SRT1-KDR" },
            category = SharedJournalHelper.CATEGORY_CHECKLIST_RECORD_MIRROR,
            title = "${model.sessionId}:${model.studentName}".take(120),
            content = payload,
            checklistJson = "",
            imageUrlsJson = "",
            isPinned = false,
            authorUsername = model.checkedById.ifBlank { "wali" },
            authorName = model.checkedByName.ifBlank { "Wali Asuh" },
            isDeleted = model.isDeleted,
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    private fun mirrorDtoToSession(
        note: PbSharedJournalNoteDto,
        fallbackSchoolId: String
    ): ChecklistSession? {
        if (!note.category.equals(SharedJournalHelper.CATEGORY_CHECKLIST_SESSION_MIRROR, ignoreCase = true)) {
            return null
        }
        val raw = note.content.orEmpty()
        if (raw.isBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
            val now = System.currentTimeMillis()
            val localId = obj.optLong("localId", 0L)
            if (localId <= 0L) return@runCatching null
            ChecklistSession(
                id = localId,
                title = obj.optString("title", "Sesi Checklist"),
                description = obj.optString("description", ""),
                targetJenjang = obj.optString("targetJenjang", "SEMUA").ifBlank { "SEMUA" },
                isActive = obj.optBoolean("isActive", true),
                createdBy = obj.optString("createdBy", note.authorName.orEmpty()).ifBlank { "Admin Utama" },
                createdById = obj.optString("createdById", note.authorUsername.orEmpty()),
                schoolId = obj.optString("schoolId", note.schoolId.orEmpty()).ifBlank { fallbackSchoolId },
                sessionDate = obj.optLong("sessionDate", now),
                isDeleted = note.isDeleted ?: obj.optBoolean("isDeleted", false),
                createdAt = note.createdAt?.takeIf { it > 0L } ?: obj.optLong("createdAt", now),
                updatedAt = note.updatedAt?.takeIf { it > 0L } ?: obj.optLong("updatedAt", now)
            )
        }.getOrNull()
    }

    private fun mirrorDtoToRecord(
        note: PbSharedJournalNoteDto,
        fallbackSchoolId: String
    ): ChecklistRecord? {
        if (!note.category.equals(SharedJournalHelper.CATEGORY_CHECKLIST_RECORD_MIRROR, ignoreCase = true)) {
            return null
        }
        val raw = note.content.orEmpty()
        if (raw.isBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
            val now = System.currentTimeMillis()
            val localId = obj.optLong("localId", 0L)
            val sessionId = obj.optLong("sessionId", 0L)
            if (localId <= 0L || sessionId <= 0L) return@runCatching null
            val checkedAtRaw = obj.optLong("checkedAt", 0L)
            ChecklistRecord(
                id = localId,
                sessionId = sessionId,
                studentId = obj.optLong("studentId", 0L),
                studentName = obj.optString("studentName", ""),
                studentNis = obj.optString("studentNis", ""),
                studentClass = obj.optString("studentClass", ""),
                studentDorm = obj.optString("studentDorm", ""),
                studentJenjang = obj.optString("studentJenjang", ""),
                isChecked = obj.optBoolean("isChecked", false),
                checkedAt = checkedAtRaw.takeIf { it > 0L },
                checkedById = obj.optString("checkedById", note.authorUsername.orEmpty()),
                checkedByName = obj.optString("checkedByName", note.authorName.orEmpty()),
                notes = obj.optString("notes", ""),
                schoolId = obj.optString("schoolId", note.schoolId.orEmpty()).ifBlank { fallbackSchoolId },
                isDeleted = note.isDeleted ?: obj.optBoolean("isDeleted", false),
                createdAt = note.createdAt?.takeIf { it > 0L } ?: obj.optLong("createdAt", now),
                updatedAt = note.updatedAt?.takeIf { it > 0L } ?: obj.optLong("updatedAt", now)
            )
        }.getOrNull()
    }

    private suspend fun upsertMirrorDto(
        service: PocketBaseService,
        dto: PbSharedJournalNoteDto
    ): Boolean {
        val pbId = dto.id ?: return false
        return try {
            val patch = service.updateRecord(
                COLLECTION_JOURNAL,
                pbId,
                PocketBaseClient.toJsonRequestBody(dto)
            )
            if (patch.isSuccessful) return true
            if (patch.code() == 404) {
                val create = service.createRecord(
                    COLLECTION_JOURNAL,
                    PocketBaseClient.toJsonRequestBody(dto)
                )
                return create.isSuccessful
            }
            false
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "upsertMirrorDto error: ${e.message}")
            false
        }
    }

    suspend fun uploadSingleSession(context: Context, session: ChecklistSession): Boolean =
        withContext(Dispatchers.IO) {
            if (!PocketBaseConfig.isConfigured(context)) return@withContext false
            val service = PocketBaseClient.getService(context) ?: return@withContext false
            upsertMirrorDto(service, sessionToMirrorDto(session))
        }

    suspend fun uploadSingleRecord(context: Context, record: ChecklistRecord): Boolean =
        withContext(Dispatchers.IO) {
            if (!PocketBaseConfig.isConfigured(context)) return@withContext false
            val service = PocketBaseClient.getService(context) ?: return@withContext false
            upsertMirrorDto(service, recordToMirrorDto(record))
        }

    private suspend fun fetchMirrorCategory(
        service: PocketBaseService,
        schoolId: String,
        category: String
    ): List<PbSharedJournalNoteDto>? {
        return try {
            val allItems = mutableListOf<PbSharedJournalNoteDto>()
            val escapedSchool = schoolId.replace("'", "\\'")
            val filter = "(school_id='$escapedSchool' && category='$category')"
            var page = 1
            while (true) {
                val resp = service.listSharedJournalNotes(
                    page = page,
                    perPage = 500,
                    filter = filter
                )
                if (!resp.isSuccessful) return null
                val body = resp.body() ?: break
                allItems.addAll(body.items)
                if (page >= body.totalPages || body.items.isEmpty()) break
                page++
            }
            allItems
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "fetchMirrorCategory($category) error: ${e.message}")
            null
        }
    }

    suspend fun syncChecklistOnlineQuietly(
        context: Context,
        schoolId: String,
        repository: HealthRepository
    ) = withContext(Dispatchers.IO) {
        if (!PocketBaseConfig.isConfigured(context)) return@withContext
        val service = PocketBaseClient.getService(context) ?: return@withContext
        val cleanSchoolId = schoolId.trim().ifBlank { "SRT1-KDR" }

        try {
            // 1. Sync Sessions
            val remoteSessionDtos = fetchMirrorCategory(
                service,
                cleanSchoolId,
                SharedJournalHelper.CATEGORY_CHECKLIST_SESSION_MIRROR
            )
            if (remoteSessionDtos != null) {
                val remoteSessions = remoteSessionDtos.mapNotNull { mirrorDtoToSession(it, cleanSchoolId) }
                val localSessions = repository.getChecklistSessionsBySchoolList(cleanSchoolId)
                val localById = localSessions.associateBy { it.id }
                val remoteById = remoteSessions.associateBy { it.id }

                val toSaveLocal = remoteSessions.filter { rem ->
                    val loc = localById[rem.id]
                    loc == null || rem.updatedAt > loc.updatedAt
                }
                if (toSaveLocal.isNotEmpty()) {
                    repository.insertAllChecklistSessions(toSaveLocal)
                }

                val toPushRemote = localSessions.filter { loc ->
                    val rem = remoteById[loc.id]
                    rem == null || loc.updatedAt > rem.updatedAt
                }
                for (session in toPushRemote) {
                    upsertMirrorDto(service, sessionToMirrorDto(session))
                }
            }

            // 2. Sync Records
            val remoteRecordDtos = fetchMirrorCategory(
                service,
                cleanSchoolId,
                SharedJournalHelper.CATEGORY_CHECKLIST_RECORD_MIRROR
            )
            if (remoteRecordDtos != null) {
                val remoteRecords = remoteRecordDtos.mapNotNull { mirrorDtoToRecord(it, cleanSchoolId) }
                val localRecords = repository.getChecklistRecordsBySchoolList(cleanSchoolId)
                val localById = localRecords.associateBy { it.id }
                val remoteById = remoteRecords.associateBy { it.id }

                val toSaveLocal = remoteRecords.filter { rem ->
                    val loc = localById[rem.id]
                    loc == null || rem.updatedAt > loc.updatedAt
                }
                if (toSaveLocal.isNotEmpty()) {
                    repository.insertAllChecklistRecords(toSaveLocal)
                }

                val toPushRemote = localRecords.filter { loc ->
                    val rem = remoteById[loc.id]
                    rem == null || loc.updatedAt > rem.updatedAt
                }
                for (record in toPushRemote) {
                    upsertMirrorDto(service, recordToMirrorDto(record))
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "syncChecklistOnlineQuietly error: ${e.message}")
        }
    }
}
