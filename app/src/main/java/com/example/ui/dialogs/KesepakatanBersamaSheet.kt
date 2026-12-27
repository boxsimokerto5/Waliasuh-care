package com.example.ui.dialogs

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.KesepakatanBab
import com.example.data.model.KesepakatanBersamaHelper
import com.example.data.model.KesepakatanCategory
import com.example.data.model.KesepakatanClause
import com.example.data.model.KesepakatanClausePoint
import com.example.data.model.KesepakatanClauseRevision
import com.example.data.model.SchoolProfile
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.launch

private val LavenderDeep = Color(0xFF6D28D9)
private val LavenderMid = Color(0xFF7C3AED)
private val LavenderSoft = Color(0xFFA78BFA)
private val LavenderTintLight = Color(0xFFF6F2FF)
private val LavenderBorderLight = Color(0xFFE5DBFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KesepakatanBersamaSheet(
    categories: List<KesepakatanCategory>,
    canManage: Boolean,
    schoolName: String,
    onRefresh: () -> Unit,
    onSaveCategory: (existing: KesepakatanCategory?, name: String, description: String, onResult: (Boolean, String, Long?) -> Unit) -> Unit,
    onDeleteCategory: (category: KesepakatanCategory, onResult: (Boolean, String) -> Unit) -> Unit,
    onSaveClause: (category: KesepakatanCategory, existing: KesepakatanClause?, numberLabel: String, title: String, content: String, babId: String, points: List<KesepakatanClausePoint>, onResult: (Boolean, String) -> Unit) -> Unit,
    onDeleteClause: (category: KesepakatanCategory, clauseId: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    schoolProfile: SchoolProfile = SchoolProfile(),
    signerName: String = "",
    onSaveBab: (category: KesepakatanCategory, existing: KesepakatanBab?, numberLabel: String, title: String, onResult: (Boolean, String, String?) -> Unit) -> Unit = { _, _, _, _, _ -> },
    onDeleteBab: (category: KesepakatanCategory, babId: String, onResult: (Boolean, String) -> Unit) -> Unit = { _, _, _ -> }
) {
    val isEn = LocalAppStrings.current.isEnglish
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var categoryQuery by remember { mutableStateOf("") }
    var clauseQuery by remember { mutableStateOf("") }

    var showCategoryEditor by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<KesepakatanCategory?>(null) }
    var categoryToDelete by remember { mutableStateOf<KesepakatanCategory?>(null) }

    var showBabEditor by remember { mutableStateOf(false) }
    var babToEdit by remember { mutableStateOf<KesepakatanBab?>(null) }
    var babToDelete by remember { mutableStateOf<KesepakatanBab?>(null) }
    var selectedBabFilterId by remember { mutableStateOf<String?>(null) }
    var defaultBabIdForNewClause by remember { mutableStateOf("") }

    var showClauseEditor by remember { mutableStateOf(false) }
    var clauseToEdit by remember { mutableStateOf<KesepakatanClause?>(null) }
    var clauseToDelete by remember { mutableStateOf<KesepakatanClause?>(null) }
    var selectedClauseIdForHistory by remember { mutableStateOf<String?>(null) }
    var showPdfExportDialog by remember { mutableStateOf(false) }

    val effectiveSchoolProfile = remember(schoolProfile, schoolName) {
        if (schoolProfile.schoolName.isBlank() && schoolName.isNotBlank()) {
            schoolProfile.copy(schoolName = schoolName)
        } else {
            schoolProfile
        }
    }

    val selectedCategory = remember(categories, selectedCategoryId) {
        selectedCategoryId?.let { id -> categories.firstOrNull { it.id == id } }
    }

    fun showStatusMessage(msg: String) {
        val isWarning = msg.contains("gagal sinkron", ignoreCase = true) ||
            msg.contains("failed to sync", ignoreCase = true) ||
            msg.contains("batas teks", ignoreCase = true) ||
            msg.contains("text limit", ignoreCase = true) ||
            msg.contains("ditolak", ignoreCase = true) ||
            msg.contains("denied", ignoreCase = true)
        scope.launch {
            snackbarHostState.showSnackbar(
                message = msg,
                duration = if (isWarning) SnackbarDuration.Long else SnackbarDuration.Short
            )
        }
    }

    LaunchedEffect(Unit) {
        onRefresh()
    }

    LaunchedEffect(selectedCategoryId, categories) {
        if (selectedCategoryId != null && selectedCategory == null) {
            selectedCategoryId = null
        }
    }

    LaunchedEffect(selectedCategoryId, selectedCategory?.babs) {
        if (selectedBabFilterId != null && selectedBabFilterId != "__none__") {
            val stillExists = selectedCategory?.babs?.any { it.id == selectedBabFilterId } == true
            if (!stillExists) selectedBabFilterId = null
        }
    }

    val filteredCategories = remember(categories, categoryQuery) {
        val q = categoryQuery.trim().lowercase()
        if (q.isBlank()) {
            categories
        } else {
            categories.filter { cat ->
                cat.name.lowercase().contains(q) ||
                    cat.description.lowercase().contains(q) ||
                    cat.babs.any { b ->
                        b.numberLabel.lowercase().contains(q) ||
                            b.title.lowercase().contains(q)
                    } ||
                    cat.clauses.any { c ->
                        c.numberLabel.lowercase().contains(q) ||
                            c.title.lowercase().contains(q) ||
                            c.content.lowercase().contains(q) ||
                            c.points.any { pt -> pt.content.lowercase().contains(q) }
                    }
            }
        }
    }

    val filteredClauses = remember(selectedCategory, clauseQuery, selectedBabFilterId) {
        val list = selectedCategory?.clauses.orEmpty()
        val babFiltered = when (selectedBabFilterId) {
            null -> list
            "__none__" -> {
                val validBabIds = selectedCategory?.babs?.map { it.id }?.toSet().orEmpty()
                list.filter { it.babId.isBlank() || it.babId !in validBabIds }
            }
            else -> list.filter { it.babId == selectedBabFilterId }
        }
        val q = clauseQuery.trim().lowercase()
        if (q.isBlank()) {
            KesepakatanBersamaHelper.sortClauses(babFiltered)
        } else {
            val babById = selectedCategory?.babs?.associateBy { it.id }.orEmpty()
            KesepakatanBersamaHelper.sortClauses(
                babFiltered.filter { clause ->
                    val bab = babById[clause.babId]
                    clause.numberLabel.lowercase().contains(q) ||
                        clause.title.lowercase().contains(q) ||
                        clause.content.lowercase().contains(q) ||
                        clause.points.any { pt ->
                            pt.numberLabel.lowercase().contains(q) || pt.content.lowercase().contains(q)
                        } ||
                        (bab != null && (bab.numberLabel.lowercase().contains(q) || bab.title.lowercase().contains(q))) ||
                        clause.revisions.any { it.previousContent.lowercase().contains(q) }
                }
            )
        }
    }

    val activeClauseForHistory = remember(selectedCategory, selectedClauseIdForHistory) {
        val id = selectedClauseIdForHistory ?: return@remember null
        selectedCategory?.clauses?.firstOrNull { it.id == id }
    }

    Dialog(
        onDismissRequest = {
            if (selectedCategory != null) {
                selectedCategoryId = null
                clauseQuery = ""
            } else {
                onDismiss()
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        ConfigureEdgeToEdgeDialogWindow(
            lightStatusBars = false,
            lightNavigationBars = !isDark,
            adjustSoftInput = true
        )

        BackHandler {
            when {
                selectedClauseIdForHistory != null -> selectedClauseIdForHistory = null
                selectedCategory != null -> {
                    selectedCategoryId = null
                    clauseQuery = ""
                }
                else -> onDismiss()
            }
        }

        val safeInsets = rememberEdgeToEdgeDialogSafeInsets()
        val bgColor = if (isDark) MaterialTheme.colorScheme.background else Color(0xFFFAF8FF)

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("sheet_kesepakatan_bersama"),
            containerColor = bgColor,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding()
                )
            },
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                PopupHeaderPalettes.LavenderCare.gradientColors
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    val totalClauses = remember(categories) { categories.sumOf { it.clauses.size } }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (selectedCategory != null) {
                                    selectedCategoryId = null
                                    clauseQuery = ""
                                } else {
                                    onDismiss()
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_kesepakatan_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isEn) "Back" else "Kembali",
                                tint = Color.White
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedCategory != null) {
                                    selectedCategory.name
                                } else {
                                    if (isEn) "Joint Agreements" else "Kesepakatan Bersama"
                                },
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (selectedCategory != null) {
                                    buildString {
                                        if (selectedCategory.babsCount > 0) {
                                            append(if (isEn) "${selectedCategory.babsCount} Ch • " else "${selectedCategory.babsCount} BAB • ")
                                        }
                                        append(if (isEn) "${selectedCategory.clauses.size} Articles" else "${selectedCategory.clauses.size} Pasal")
                                        if (selectedCategory.totalPointsCount > 0) {
                                            append(if (isEn) " • ${selectedCategory.totalPointsCount} Pts" else " • ${selectedCategory.totalPointsCount} Poin")
                                        }
                                    }
                                } else {
                                    if (isEn) {
                                        "${categories.size} Categories • $totalClauses Articles"
                                    } else {
                                        "${categories.size} Kategori • $totalClauses Pasal"
                                    }
                                },
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (selectedCategory == null) {
                            IconButton(
                                onClick = {
                                    onRefresh()
                                    showStatusMessage(
                                        if (isEn) "Syncing agreements with server..."
                                        else "Menyinkronkan kesepakatan dengan server..."
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_kesepakatan_refresh")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = if (isEn) "Sync" else "Sinkronkan",
                                    tint = Color.White
                                )
                            }
                        }

                        if (categories.isNotEmpty()) {
                            IconButton(
                                onClick = { showPdfExportDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_kesepakatan_export_pdf")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = if (isEn) "Print PDF Recap" else "Cetak Rekap PDF",
                                    tint = Color.White
                                )
                            }
                        }

                        if (selectedCategory != null && selectedCategory.clauses.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    val shareText = KesepakatanBersamaHelper.buildShareText(
                                        category = selectedCategory,
                                        schoolName = schoolName,
                                        isEn = isEn
                                    )
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, selectedCategory.name)
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    runCatching {
                                        context.startActivity(
                                            Intent.createChooser(
                                                sendIntent,
                                                if (isEn) "Share Agreement" else "Bagikan Kesepakatan"
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_kesepakatan_share")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = if (isEn) "Share" else "Bagikan",
                                    tint = Color.White
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_kesepakatan_close")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isEn) "Close" else "Tutup",
                                tint = Color.White
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (canManage) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            if (selectedCategory == null) {
                                categoryToEdit = null
                                showCategoryEditor = true
                            } else {
                                clauseToEdit = null
                                defaultBabIdForNewClause = if (selectedBabFilterId != null && selectedBabFilterId != "__none__") {
                                    selectedBabFilterId.orEmpty()
                                } else {
                                    ""
                                }
                                showClauseEditor = true
                            }
                        },
                        containerColor = LavenderMid,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .navigationBarsPadding()
                            .testTag(
                                if (selectedCategory == null) {
                                    "fab_kesepakatan_add_category"
                                } else {
                                    "fab_kesepakatan_add_clause"
                                }
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedCategory == null) {
                                if (isEn) "Add Category" else "Tambah Kategori"
                            } else {
                                if (isEn) "Add Article" else "Tambah Pasal"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = selectedCategory,
                label = "kesepakatan_nav_transition",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) { currentCategory ->
                if (currentCategory == null) {
                    KesepakatanCategoryListView(
                        categories = filteredCategories,
                        totalCategoriesCount = categories.size,
                        query = categoryQuery,
                        onQueryChange = { categoryQuery = it },
                        canManage = canManage,
                        isDark = isDark,
                        isEn = isEn,
                        bottomPadding = safeInsets,
                        onOpenCategory = { cat ->
                            selectedCategoryId = cat.id
                            selectedBabFilterId = null
                            clauseQuery = ""
                        },
                        onEditCategory = { cat ->
                            categoryToEdit = cat
                            showCategoryEditor = true
                        },
                        onDeleteCategory = { cat ->
                            categoryToDelete = cat
                        },
                        onCreateFirstCategory = {
                            categoryToEdit = null
                            showCategoryEditor = true
                        },
                        onPrintRecapPdf = {
                            showPdfExportDialog = true
                        }
                    )
                } else {
                    KesepakatanClauseListView(
                        category = currentCategory,
                        clauses = filteredClauses,
                        query = clauseQuery,
                        onQueryChange = { clauseQuery = it },
                        selectedBabFilterId = selectedBabFilterId,
                        onSelectBabFilter = { selectedBabFilterId = it },
                        canManage = canManage,
                        isDark = isDark,
                        isEn = isEn,
                        onClickClause = { clause ->
                            selectedClauseIdForHistory = clause.id
                        },
                        onEditClause = { clause ->
                            clauseToEdit = clause
                            defaultBabIdForNewClause = clause.babId
                            showClauseEditor = true
                        },
                        onDeleteClause = { clause ->
                            clauseToDelete = clause
                        },
                        onEditCategory = {
                            categoryToEdit = currentCategory
                            showCategoryEditor = true
                        },
                        onAddBab = {
                            babToEdit = null
                            showBabEditor = true
                        },
                        onEditBab = { bab ->
                            babToEdit = bab
                            showBabEditor = true
                        },
                        onDeleteBab = { bab ->
                            babToDelete = bab
                        },
                        onAddClauseInBab = { babId ->
                            clauseToEdit = null
                            defaultBabIdForNewClause = babId
                            showClauseEditor = true
                        },
                        onCreateFirstClause = {
                            clauseToEdit = null
                            defaultBabIdForNewClause = ""
                            showClauseEditor = true
                        }
                    )
                }
            }
        }

        // Slide-up compact revision history popup (rapi & rapat menyesuaikan panjang teks)
        if (selectedCategory != null && activeClauseForHistory != null) {
            KesepakatanClauseHistoryBottomSheet(
                category = selectedCategory,
                clause = activeClauseForHistory,
                canManage = canManage,
                isEn = isEn,
                onEdit = {
                    selectedClauseIdForHistory = null
                    clauseToEdit = activeClauseForHistory
                    showClauseEditor = true
                },
                onDelete = {
                    selectedClauseIdForHistory = null
                    clauseToDelete = activeClauseForHistory
                },
                onDismiss = { selectedClauseIdForHistory = null }
            )
        }

        // Dialog Tambah / Edit Kategori
        if (showCategoryEditor && canManage) {
            KesepakatanCategoryEditorDialog(
                existing = categoryToEdit,
                isEn = isEn,
                onDismiss = {
                    showCategoryEditor = false
                    categoryToEdit = null
                },
                onConfirm = { name, description ->
                    val editing = categoryToEdit
                    onSaveCategory(editing, name, description) { ok, msg, savedId ->
                        showStatusMessage(msg)
                        if (ok) {
                            showCategoryEditor = false
                            categoryToEdit = null
                            if (editing == null && savedId != null) {
                                selectedCategoryId = savedId
                                clauseQuery = ""
                            }
                        }
                    }
                }
            )
        }

        // Dialog Tambah / Edit BAB
        if (showBabEditor && canManage && selectedCategory != null) {
            KesepakatanBabEditorDialog(
                category = selectedCategory,
                existing = babToEdit,
                isEn = isEn,
                onDismiss = {
                    showBabEditor = false
                    babToEdit = null
                },
                onConfirm = { numberLabel, title ->
                    val editing = babToEdit
                    onSaveBab(selectedCategory, editing, numberLabel, title) { ok, msg, savedBabId ->
                        showStatusMessage(msg)
                        if (ok) {
                            showBabEditor = false
                            babToEdit = null
                            if (editing == null && !savedBabId.isNullOrBlank()) {
                                selectedBabFilterId = null
                            }
                        }
                    }
                }
            )
        }

        // Konfirmasi Hapus BAB
        if (babToDelete != null && selectedCategory != null) {
            val targetBab = babToDelete!!
            val linkedCount = selectedCategory.clauses.count { it.babId == targetBab.id }
            AlertDialog(
                onDismissRequest = { babToDelete = null },
                title = {
                    Text(
                        text = if (isEn) "Delete Chapter?" else "Hapus BAB?",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = if (isEn) {
                            "Chapter \"${targetBab.displayHeader}\" will be deleted. Its $linkedCount article(s) will remain safe under General Provisions."
                        } else {
                            "\"${targetBab.displayHeader}\" akan dihapus. $linkedCount pasal di dalamnya tetap aman di bagian Ketentuan Umum."
                        }
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteBab(selectedCategory, targetBab.id) { ok, msg ->
                                showStatusMessage(msg)
                                if (ok && selectedBabFilterId == targetBab.id) {
                                    selectedBabFilterId = null
                                }
                            }
                            babToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                    ) {
                        Text(if (isEn) "Delete" else "Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { babToDelete = null }) {
                        Text(if (isEn) "Cancel" else "Batal")
                    }
                }
            )
        }

        // Dialog Tambah / Edit Pasal (dengan Pilihan BAB & Poin/Ayat 1, 2, 3...)
        if (showClauseEditor && canManage && selectedCategory != null) {
            KesepakatanClauseEditorWithPointsDialog(
                category = selectedCategory,
                existing = clauseToEdit,
                defaultBabId = defaultBabIdForNewClause,
                isEn = isEn,
                onDismiss = {
                    showClauseEditor = false
                    clauseToEdit = null
                },
                onConfirm = { babId, numberLabel, title, content, points ->
                    val editing = clauseToEdit
                    onSaveClause(
                        selectedCategory,
                        editing,
                        numberLabel,
                        title,
                        content,
                        babId,
                        points
                    ) { ok, msg ->
                        showStatusMessage(msg)
                        if (ok) {
                            showClauseEditor = false
                            clauseToEdit = null
                        }
                    }
                }
            )
        }

        // Konfirmasi Hapus Kategori
        categoryToDelete?.let { target ->
            AlertDialog(
                onDismissRequest = { categoryToDelete = null },
                title = {
                    Text(
                        text = if (isEn) "Delete Category?" else "Hapus Kategori?",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = if (isEn) {
                            "Category \"${target.name}\" along with its ${target.clauses.size} article(s) and revision history will be removed."
                        } else {
                            "Kategori \"${target.name}\" beserta ${target.clauses.size} pasal dan seluruh riwayat perubahannya akan dihapus."
                        }
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteCategory(target) { ok, msg ->
                                showStatusMessage(msg)
                                if (ok && selectedCategoryId == target.id) {
                                    selectedCategoryId = null
                                }
                            }
                            categoryToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                    ) {
                        Text(if (isEn) "Delete" else "Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { categoryToDelete = null }) {
                        Text(if (isEn) "Cancel" else "Batal")
                    }
                }
            )
        }

        // Konfirmasi Hapus Pasal
        if (clauseToDelete != null && selectedCategory != null) {
            val targetClause = clauseToDelete!!
            AlertDialog(
                onDismissRequest = { clauseToDelete = null },
                title = {
                    Text(
                        text = if (isEn) "Delete Article?" else "Hapus Pasal?",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = if (isEn) {
                            "${targetClause.numberLabel} and its revision history will be removed from \"${selectedCategory.name}\"."
                        } else {
                            "${targetClause.numberLabel} beserta riwayat perubahannya akan dihapus dari kategori \"${selectedCategory.name}\"."
                        }
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteClause(selectedCategory, targetClause.id) { _, msg ->
                                showStatusMessage(msg)
                            }
                            clauseToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                    ) {
                        Text(if (isEn) "Delete" else "Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { clauseToDelete = null }) {
                        Text(if (isEn) "Cancel" else "Batal")
                    }
                }
            )
        }

        if (showPdfExportDialog) {
            KesepakatanPdfExportDialog(
                categories = categories,
                selectedCategory = selectedCategory,
                schoolProfile = effectiveSchoolProfile,
                signerName = signerName,
                isEn = isEn,
                onShowMessage = { msg ->
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                },
                onDismiss = { showPdfExportDialog = false }
            )
        }
    }
}

@Composable
private fun KesepakatanCategoryListView(
    categories: List<KesepakatanCategory>,
    totalCategoriesCount: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    canManage: Boolean,
    isDark: Boolean,
    isEn: Boolean,
    bottomPadding: WindowInsets,
    onOpenCategory: (KesepakatanCategory) -> Unit,
    onEditCategory: (KesepakatanCategory) -> Unit,
    onDeleteCategory: (KesepakatanCategory) -> Unit,
    onCreateFirstCategory: () -> Unit,
    onPrintRecapPdf: () -> Unit
) {
    val _unused = bottomPadding
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "search_category") {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = if (isEn) "Search category or article..." else "Cari kategori atau isi pasal...",
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = LavenderMid,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isEn) "Clear" else "Hapus pencarian",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LavenderMid,
                    unfocusedBorderColor = if (isDark) Color(0xFF45366B) else LavenderBorderLight,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_kesepakatan_search_category")
            )
        }

        if (categories.isEmpty()) {
            item(key = "empty_categories") {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (isDark) Color(0xFF33265A) else LavenderTintLight)
                                .border(1.dp, if (isDark) Color(0xFF5B21B6) else LavenderBorderLight, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.kesepakatan_icon_1797329993473),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }
                        Text(
                            text = if (totalCategoriesCount == 0) {
                                if (isEn) "No Agreement Categories Yet" else "Belum Ada Kategori Kesepakatan"
                            } else {
                                if (isEn) "No Matching Results" else "Tidak Ada Hasil yang Cocok"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (totalCategoriesCount == 0) {
                                if (canManage) {
                                    if (isEn) {
                                        "Create a category first (e.g., Phone Borrowing, Curfew), then add Article 1, Article 2, etc. inside."
                                    } else {
                                        "Buat kategori terlebih dahulu (misal: Peminjaman HP, Jam Malam), lalu tambahkan Pasal 1, Pasal 2, dst. di dalamnya."
                                    }
                                } else {
                                    if (isEn) {
                                        "School Admin or Main Sub-Admin Wali has not published any joint agreement categories for this school yet."
                                    } else {
                                        "Admin Sekolah atau Wali Asuh Admin Utama belum menambahkan kesepakatan bersama untuk sekolah ini."
                                    }
                                }
                            } else {
                                if (isEn) "Try another keyword." else "Coba gunakan kata kunci lain."
                            },
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                        if (canManage && totalCategoriesCount == 0) {
                            Button(
                                onClick = onCreateFirstCategory,
                                colors = ButtonDefaults.buttonColors(containerColor = LavenderMid),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("btn_kesepakatan_create_first_category")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isEn) "Create First Category" else "Buat Kategori Pertama",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        } else {
            items(categories, key = { it.id }) { category ->
                KesepakatanCategoryCard(
                    category = category,
                    canManage = canManage,
                    isDark = isDark,
                    isEn = isEn,
                    onClick = { onOpenCategory(category) },
                    onEdit = { onEditCategory(category) },
                    onDelete = { onDeleteCategory(category) }
                )
            }
        }
    }
}

@Composable
private fun KesepakatanCategoryCard(
    category: KesepakatanCategory,
    canManage: Boolean,
    isDark: Boolean,
    isEn: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isDark) Color(0xFF3F3066) else LavenderBorderLight,
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("card_kesepakatan_category_${category.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (isDark) Color(0xFF33265A) else LavenderTintLight)
                        .border(1.dp, if (isDark) Color(0xFF5B21B6) else LavenderBorderLight, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Gavel,
                        contentDescription = null,
                        tint = if (isDark) Color(0xFFD8B4FE) else LavenderMid,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (category.description.isNotBlank()) {
                        Text(
                            text = category.description,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (canManage) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("btn_edit_category_${category.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = if (isEn) "Edit Category" else "Edit Kategori",
                            tint = LavenderMid,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("btn_delete_category_${category.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = if (isEn) "Delete Category" else "Hapus Kategori",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = LavenderMid,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (category.babsCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isDark) Color(0xFF281D46) else Color(0xFFF3E8FF)
                        ) {
                            Text(
                                text = if (isEn) "${category.babsCount} Ch" else "${category.babsCount} BAB",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFDDD6FE) else Color(0xFF5B21B6),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isDark) Color(0xFF33265A) else LavenderTintLight
                    ) {
                        Text(
                            text = if (isEn) "${category.clauses.size} Articles" else "${category.clauses.size} Pasal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFE9D5FF) else LavenderDeep,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    if (category.totalPointsCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isDark) Color(0xFF1F2B44) else Color(0xFFEEF2FF)
                        ) {
                            Text(
                                text = if (isEn) "${category.totalPointsCount} Pts" else "${category.totalPointsCount} Poin",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFC7D2FE) else Color(0xFF4338CA),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (category.totalRevisionsCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isDark) Color(0xFF3D2A14) else Color(0xFFFFF7ED)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isEn) {
                                        "${category.totalRevisionsCount} Edits"
                                    } else {
                                        "${category.totalRevisionsCount} Riwayat"
                                    },
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = KesepakatanBersamaHelper.formatShortDate(category.updatedAt, isEn),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun KesepakatanClauseListView(
    category: KesepakatanCategory,
    clauses: List<KesepakatanClause>,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedBabFilterId: String?,
    onSelectBabFilter: (String?) -> Unit,
    canManage: Boolean,
    isDark: Boolean,
    isEn: Boolean,
    onClickClause: (KesepakatanClause) -> Unit,
    onEditClause: (KesepakatanClause) -> Unit,
    onDeleteClause: (KesepakatanClause) -> Unit,
    onEditCategory: () -> Unit,
    onAddBab: () -> Unit,
    onEditBab: (KesepakatanBab) -> Unit,
    onDeleteBab: (KesepakatanBab) -> Unit,
    onAddClauseInBab: (String) -> Unit,
    onCreateFirstClause: () -> Unit
) {
    val orderedBabs = remember(category.babs) { KesepakatanBersamaHelper.sortBabs(category.babs) }
    val hasBabs = orderedBabs.isNotEmpty()
    val groupedSections = remember(orderedBabs, clauses, selectedBabFilterId, query) {
        if (!hasBabs) {
            listOf(com.example.data.model.KesepakatanBabGroup(bab = null, clauses = clauses))
        } else {
            val targetBabs = when (selectedBabFilterId) {
                null -> orderedBabs
                "__none__" -> emptyList()
                else -> orderedBabs.filter { it.id == selectedBabFilterId }
            }
            val groups = KesepakatanBersamaHelper.groupClausesByBab(targetBabs, clauses)
            if (query.isNotBlank()) groups.filter { it.clauses.isNotEmpty() } else groups
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        item(key = "category_summary_header") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (isDark) Color(0xFF2B2148) else LavenderTintLight,
                border = BorderStroke(1.dp, if (isDark) Color(0xFF4C3A7A) else LavenderBorderLight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (category.description.isNotBlank()) {
                                Text(
                                    text = category.description,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 17.sp
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                            }
                            Text(
                                text = if (isEn) {
                                    "Updated ${KesepakatanBersamaHelper.formatShortDate(category.updatedAt, true)} • ${category.updatedByName.ifBlank { "School Admin" }}"
                                } else {
                                    "Diperbarui ${KesepakatanBersamaHelper.formatShortDate(category.updatedAt, false)} • ${category.updatedByName.ifBlank { "Admin Sekolah" }}"
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (canManage) {
                            IconButton(
                                onClick = onEditCategory,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = if (isEn) "Edit Category" else "Edit Kategori",
                                    tint = LavenderMid,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (canManage) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onAddBab,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isDark) Color(0xFF7C3AED) else Color(0xFFC4B5FD)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_kesepakatan_add_bab")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FolderOpen,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFFDDD6FE) else LavenderDeep,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isEn) "+ Add Chapter (BAB)" else "+ Tambah BAB",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFFDDD6FE) else LavenderDeep
                                )
                            }
                        }
                    }
                }
            }
        }

        if (category.clauses.isNotEmpty() || hasBabs) {
            item(key = "search_clause") {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = if (isEn) "Search chapter, article, or point..." else "Cari BAB, pasal, atau poin ayat...",
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = LavenderMid,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isEn) "Clear" else "Hapus",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LavenderMid,
                        unfocusedBorderColor = if (isDark) Color(0xFF45366B) else LavenderBorderLight,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_kesepakatan_search_clause")
                )
            }
        }

        // Filter chip per BAB jika kategori memiliki BAB
        if (hasBabs) {
            item(key = "bab_filter_row") {
                val hasUngrouped = category.clauses.any { c -> c.babId.isBlank() || orderedBabs.none { it.id == c.babId } }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BabChoiceChip(
                        selected = selectedBabFilterId == null,
                        label = if (isEn) "All Chapters" else "Semua BAB",
                        onClick = { onSelectBabFilter(null) },
                        testTag = "chip_filter_bab_all"
                    )
                    if (hasUngrouped) {
                        BabChoiceChip(
                            selected = selectedBabFilterId == "__none__",
                            label = if (isEn) "General" else "Umum",
                            onClick = { onSelectBabFilter("__none__") },
                            testTag = "chip_filter_bab_general"
                        )
                    }
                    orderedBabs.forEach { bab ->
                        BabChoiceChip(
                            selected = selectedBabFilterId == bab.id,
                            label = bab.numberLabel.ifBlank { bab.title },
                            onClick = { onSelectBabFilter(bab.id) },
                            testTag = "chip_filter_bab_${bab.id}"
                        )
                    }
                }
            }
        }

        if (clauses.isEmpty() && !hasBabs) {
            item(key = "empty_clauses") {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = LavenderMid,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = if (category.clauses.isEmpty()) {
                                if (isEn) "No Articles Yet" else "Belum Ada Pasal"
                            } else {
                                if (isEn) "No Matching Article" else "Pasal Tidak Ditemukan"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = if (category.clauses.isEmpty()) {
                                if (canManage) {
                                    if (isEn) {
                                        "Create chapters (BAB) optionally, then add articles with paragraphs or numbered points (1), (2), (3)."
                                    } else {
                                        "Anda bisa membuat BAB (opsional), lalu menambahkan Pasal lengkap dengan paragraf atau poin ayat (1), (2), (3)."
                                    }
                                } else {
                                    if (isEn) "No articles have been added to this category yet." else "Belum ada pasal yang ditambahkan di kategori ini."
                                }
                            } else {
                                if (isEn) "Try another search keyword." else "Coba kata kunci pencarian lain."
                            },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (canManage && category.clauses.isEmpty()) {
                            Button(
                                onClick = onCreateFirstClause,
                                colors = ButtonDefaults.buttonColors(containerColor = LavenderMid),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("btn_kesepakatan_create_first_clause")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isEn) "Add Article 1" else "Tambah Pasal 1",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        } else if (hasBabs && groupedSections.isEmpty()) {
            item(key = "empty_search_in_babs") {
                Text(
                    text = if (isEn) "No matching chapter, article, or point found." else "BAB, pasal, atau poin ayat tidak ditemukan.",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp, horizontal = 8.dp)
                )
            }
        } else {
            groupedSections.forEach { group ->
                if (hasBabs) {
                    val babKey = group.bab?.id ?: "general"
                    item(key = "bab_banner_$babKey") {
                        KesepakatanBabBanner(
                            bab = group.bab,
                            clauseCount = group.clauses.size,
                            canManage = canManage,
                            isDark = isDark,
                            isEn = isEn,
                            onAddClauseInBab = { onAddClauseInBab(group.bab?.id.orEmpty()) },
                            onEditBab = { group.bab?.let(onEditBab) },
                            onDeleteBab = { group.bab?.let(onDeleteBab) }
                        )
                    }
                }

                if (group.clauses.isEmpty() && hasBabs) {
                    val babKey = group.bab?.id ?: "general"
                    item(key = "bab_empty_$babKey") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ) {
                            Text(
                                text = if (isEn) "No articles in this chapter yet. Tap \"+ Article\" above."
                                else "Belum ada pasal di dalam BAB ini. Ketuk \"+ Pasal\" di atas.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(group.clauses, key = { _, clause -> clause.id }) { idx, clause ->
                        KesepakatanClauseCard(
                            clause = clause,
                            fallbackIndex = idx + 1,
                            canManage = canManage,
                            isDark = isDark,
                            isEn = isEn,
                            onClick = { onClickClause(clause) },
                            onEdit = { onEditClause(clause) },
                            onDelete = { onDeleteClause(clause) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KesepakatanClauseCard(
    clause: KesepakatanClause,
    fallbackIndex: Int,
    canManage: Boolean,
    isDark: Boolean,
    isEn: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (clause.hasBeenEdited) {
                    if (isDark) Color(0xFF6D28D9) else Color(0xFFD8B4FE)
                } else {
                    if (isDark) Color(0xFF3D3160) else LavenderBorderLight
                },
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("card_kesepakatan_clause_${clause.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isDark) Color(0xFF4C1D95) else LavenderMid
                    ) {
                        Text(
                            text = clause.numberLabel.ifBlank { "Pasal $fallbackIndex" },
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    if (clause.title.isNotBlank()) {
                        Text(
                            text = clause.title,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (clause.hasBeenEdited) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isDark) Color(0xFF3E296B) else Color(0xFFEDE9FE),
                        border = BorderStroke(0.8.dp, if (isDark) Color(0xFF7C3AED) else Color(0xFFC4B5FD))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFFDDD6FE) else LavenderDeep,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (isEn) "Edited ${clause.editCount}x" else "Diubah ${clause.editCount}x",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFDDD6FE) else LavenderDeep
                            )
                        }
                    }
                }
            }

            if (clause.content.isNotBlank()) {
                Text(
                    text = clause.content,
                    fontSize = 13.sp,
                    lineHeight = 18.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (clause.points.isNotEmpty()) {
                KesepakatanPointsDisplay(
                    points = clause.points,
                    isDark = isDark,
                    fontSizeSp = 13f,
                    lineHeightSp = 18.5f
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = if (clause.hasBeenEdited) LavenderMid else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (clause.hasBeenEdited) {
                            if (isEn) {
                                "Last edited ${KesepakatanBersamaHelper.formatShortDate(clause.updatedAt, true)} • Tap for ${clause.editCount} previous"
                            } else {
                                "Terakhir diubah ${KesepakatanBersamaHelper.formatShortDate(clause.updatedAt, false)} • Ketuk lihat riwayat"
                            }
                        } else {
                            if (isEn) {
                                "Created ${KesepakatanBersamaHelper.formatShortDate(clause.createdAt, true)} • Tap for details"
                            } else {
                                "Dibuat ${KesepakatanBersamaHelper.formatShortDate(clause.createdAt, false)} • Ketuk detail"
                            }
                        },
                        fontSize = 10.5.sp,
                        fontWeight = if (clause.hasBeenEdited) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (clause.hasBeenEdited) {
                            if (isDark) Color(0xFFD8B4FE) else LavenderDeep
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (canManage) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("btn_edit_clause_${clause.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = if (isEn) "Edit Article" else "Edit Pasal",
                                tint = LavenderMid,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("btn_delete_clause_${clause.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = if (isEn) "Delete Article" else "Hapus Pasal",
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Pop-up slide dari bawah yang rapi & rapat menyesuaikan panjang isi teks.
 * Menampilkan pasal aktif saat ini + seluruh daftar riwayat perubahan sebelumnya secara kronologis
 * (tetap tampil lengkap meski sudah diubah 4x atau lebih).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KesepakatanClauseHistoryBottomSheet(
    category: KesepakatanCategory,
    clause: KesepakatanClause,
    canManage: Boolean,
    isEn: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("bottom_sheet_kesepakatan_history")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            PopupGradientHeader(
                title = buildString {
                    append(clause.numberLabel.ifBlank { "Pasal" })
                    if (clause.title.isNotBlank()) {
                        append(" — ").append(clause.title)
                    }
                },
                subtitle = buildString {
                    append(category.name)
                    category.babs.firstOrNull { it.id == clause.babId }?.let { bab ->
                        append(" • ").append(bab.numberLabel)
                    }
                    if (clause.hasBeenEdited) {
                        append(" • ")
                        append(
                            if (isEn) "Edited ${clause.editCount}x" else "Diubah ${clause.editCount}x"
                        )
                    }
                },
                icon = Icons.Default.History,
                palette = PopupHeaderPalettes.LavenderCare,
                onDismiss = onDismiss,
                closeContentDescription = if (isEn) "Close" else "Tutup",
                closeTestTag = "btn_close_clause_history_sheet",
                showDragHandle = true
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Versi aktif saat ini (rapat & jelas)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) Color(0xFF2E224F) else LavenderTintLight,
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF6D28D9) else Color(0xFFD8B4FE))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 11.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = LavenderMid
                            ) {
                                Text(
                                    text = if (isEn) "Active Version" else "Berlaku Saat Ini",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = KesepakatanBersamaHelper.formatDateTime(clause.updatedAt, isEn),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isDark) Color(0xFFD8B4FE) else LavenderDeep
                            )
                        }

                        if (clause.content.isNotBlank()) {
                            Text(
                                text = clause.content,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (clause.points.isNotEmpty()) {
                            KesepakatanPointsDisplay(
                                points = clause.points,
                                isDark = isDark,
                                fontSizeSp = 12.8f,
                                lineHeightSp = 17.5f
                            )
                        }

                        if (clause.updatedByName.isNotBlank()) {
                            Text(
                                text = if (isEn) {
                                    "By: ${clause.updatedByName}"
                                } else {
                                    "Oleh: ${clause.updatedByName}"
                                },
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Daftar seluruh riwayat perubahan sebelumnya (tetap melekat meski >4x diubah)
                if (clause.revisions.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = LavenderMid,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isEn) {
                                    "Original article — no revisions recorded since ${KesepakatanBersamaHelper.formatShortDate(clause.createdAt, true)}."
                                } else {
                                    "Pasal asli — belum pernah diubah sejak ${KesepakatanBersamaHelper.formatShortDate(clause.createdAt, false)}."
                                },
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = LavenderMid,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isEn) {
                                    "Previous Versions (${clause.revisions.size})"
                                } else {
                                    "Riwayat Sebelum Diubah (${clause.revisions.size}x)"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = if (isEn) "Permanent trail" else "Melekat permanen",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFFC4B5FD) else LavenderDeep
                        )
                    }

                    val orderedRevisions = remember(clause.revisions) {
                        clause.revisions.sortedByDescending { it.revisionNumber }
                    }

                    orderedRevisions.forEach { rev ->
                        CompactRevisionStrip(
                            revision = rev,
                            isDark = isDark,
                            isEn = isEn
                        )
                    }
                }
            }

            if (canManage) {
                HorizontalDivider(
                    color = if (isDark) Color(0xFF3A2E5C) else LavenderBorderLight
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDelete,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("btn_sheet_delete_clause")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isEn) "Delete" else "Hapus",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }

                    Button(
                        onClick = onEdit,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LavenderMid),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_sheet_edit_clause")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Edit Article" else "Ubah Pasal Ini",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactRevisionStrip(
    revision: KesepakatanClauseRevision,
    isDark: Boolean,
    isEn: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("item_clause_revision_${revision.revisionNumber}"),
        shape = RoundedCornerShape(10.dp),
        color = if (isDark) Color(0xFF231D35) else Color(0xFFFAF7FF),
        border = BorderStroke(0.8.dp, if (isDark) Color(0xFF3E3060) else Color(0xFFE9D5FF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .fillMaxHeight()
                    .background(if (revision.revisionNumber == 1) Color(0xFFA78BFA) else LavenderMid)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (revision.revisionNumber == 1) {
                            if (isEn) "Original (Before Edit #1)" else "Versi Awal (Sebelum Ubah #1)"
                        } else {
                            if (isEn) "Before Edit #${revision.revisionNumber}" else "Sebelum Perubahan #${revision.revisionNumber}"
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFFD8B4FE) else LavenderDeep
                    )
                    Text(
                        text = KesepakatanBersamaHelper.formatDateTime(revision.changedAt, isEn),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (revision.previousBabLabel.isNotBlank() || revision.previousTitle.isNotBlank()) {
                    Text(
                        text = buildString {
                            if (revision.previousBabLabel.isNotBlank()) {
                                append("[").append(revision.previousBabLabel).append("] ")
                            }
                            append(revision.previousNumberLabel)
                            if (revision.previousTitle.isNotBlank()) {
                                append(" — ").append(revision.previousTitle)
                            }
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                }

                Text(
                    text = revision.previousContent,
                    fontSize = 12.sp,
                    lineHeight = 16.5.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                )

                if (revision.changedByName.isNotBlank()) {
                    Text(
                        text = if (isEn) {
                            "Changed by ${revision.changedByName}"
                        } else {
                            "Diubah oleh ${revision.changedByName}"
                        },
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun KesepakatanCategoryEditorDialog(
    existing: KesepakatanCategory?,
    isEn: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (name: String, description: String) -> Unit
) {
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var description by remember(existing) { mutableStateOf(existing?.description.orEmpty()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                PopupGradientHeader(
                    title = if (existing == null) {
                        if (isEn) "New Agreement Category" else "Tambah Kategori Kesepakatan"
                    } else {
                        if (isEn) "Edit Category" else "Edit Kategori Kesepakatan"
                    },
                    subtitle = if (isEn) {
                        "Example: Phone Borrowing, Dormitory Curfew"
                    } else {
                        "Contoh: Peminjaman HP, Jam Malam Asrama"
                    },
                    icon = Icons.Default.Gavel,
                    palette = PopupHeaderPalettes.LavenderCare,
                    onDismiss = onDismiss,
                    showDragHandle = false
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(if (isEn) "Category Name *" else "Nama Kategori *") },
                        placeholder = { Text(if (isEn) "e.g., Phone Borrowing" else "Misal: Peminjaman HP") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_kesepakatan_category_name")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(if (isEn) "Short Description (Optional)" else "Keterangan Singkat (Opsional)") },
                        placeholder = {
                            Text(
                                if (isEn) "Brief scope of this agreement" else "Penjelasan singkat ruang lingkup kesepakatan"
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_kesepakatan_category_desc")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(if (isEn) "Cancel" else "Batal")
                        }
                        Button(
                            onClick = { onConfirm(name, description) },
                            enabled = name.trim().isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = LavenderMid),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("btn_save_kesepakatan_category")
                        ) {
                            Text(
                                text = if (existing == null) {
                                    if (isEn) "Save Category" else "Simpan Kategori"
                                } else {
                                    if (isEn) "Update" else "Perbarui"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KesepakatanClauseEditorDialog(
    category: KesepakatanCategory,
    existing: KesepakatanClause?,
    isEn: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (numberLabel: String, title: String, content: String) -> Unit
) {
    val suggestedNumber = remember(category, existing, isEn) {
        existing?.numberLabel ?: KesepakatanBersamaHelper.nextSuggestedClauseLabel(category.clauses, isEn)
    }
    var numberLabel by remember(existing, suggestedNumber) { mutableStateOf(suggestedNumber) }
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var content by remember(existing) { mutableStateOf(existing?.content.orEmpty()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                PopupGradientHeader(
                    title = if (existing == null) {
                        if (isEn) "Add Article" else "Tambah Pasal Baru"
                    } else {
                        if (isEn) "Edit ${existing.numberLabel}" else "Ubah ${existing.numberLabel}"
                    },
                    subtitle = category.name,
                    icon = Icons.Default.Description,
                    palette = PopupHeaderPalettes.LavenderCare,
                    onDismiss = onDismiss,
                    showDragHandle = false
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (existing != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = LavenderTintLight,
                            border = BorderStroke(0.8.dp, Color(0xFFD8B4FE))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = LavenderDeep,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isEn) {
                                        "The current wording will be permanently archived in revision history with today's date."
                                    } else {
                                        "Isi pasal sebelumnya otomatis tersimpan permanen di riwayat perubahan lengkap dengan tanggal ubah."
                                    },
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    color = LavenderDeep
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = numberLabel,
                            onValueChange = { numberLabel = it },
                            label = { Text(if (isEn) "Article *" else "Nomor Pasal *") },
                            placeholder = { Text(if (isEn) "Article 1" else "Pasal 1") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.95f)
                                .testTag("input_kesepakatan_clause_number")
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text(if (isEn) "Short Title" else "Judul (Opsional)") },
                            placeholder = { Text(if (isEn) "e.g., Borrowing Hours" else "Misal: Jam Pinjam") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.35f)
                                .testTag("input_kesepakatan_clause_title")
                        )
                    }

                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text(if (isEn) "Article Content *" else "Isi Pasal *") },
                        placeholder = {
                            Text(
                                if (isEn) {
                                    "Write the agreed rule clearly..."
                                } else {
                                    "Tuliskan isi kesepakatan pasal dengan jelas..."
                                }
                            )
                        },
                        minLines = 4,
                        maxLines = 8,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_kesepakatan_clause_content")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(if (isEn) "Cancel" else "Batal")
                        }
                        Button(
                            onClick = { onConfirm(numberLabel, title, content) },
                            enabled = content.trim().isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = LavenderMid),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(48.dp)
                                .testTag("btn_save_kesepakatan_clause")
                        ) {
                            Text(
                                text = if (existing == null) {
                                    if (isEn) "Save Article" else "Simpan Pasal"
                                } else {
                                    if (isEn) "Save Revision" else "Simpan Perubahan"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
