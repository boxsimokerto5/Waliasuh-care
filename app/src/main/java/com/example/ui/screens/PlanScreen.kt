package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.util.TopOnAdManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChildStudent
import com.example.data.model.MedicalRecord
import com.example.ui.HealthViewModel
import com.example.ui.components.ControlBadge
import com.example.ui.components.FaskesBadge
import com.example.ui.components.StatusBadge
import com.example.ui.dialogs.CreatePlanDialog
import com.example.ui.dialogs.DepartReferralDialog
import com.example.ui.dialogs.InputTreatmentResultDialog
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.StatusDeparted
import com.example.ui.theme.StatusNeedControl
import com.example.util.DateUtils
import com.example.util.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanScreen(
    viewModel: HealthViewModel,
    plans: List<MedicalRecord>,
    pendingControls: List<MedicalRecord>,
    students: List<ChildStudent>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val schoolProfile by viewModel.schoolProfile.collectAsStateWithLifecycle()
    val currentUsername by viewModel.currentUsername.collectAsStateWithLifecycle()
    val waliName by viewModel.waliName.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedFaskesFilter by remember { mutableStateOf("Semua") }

    var showCreatePlanDialog by remember { mutableStateOf(false) }
    var recordToEdit by remember { mutableStateOf<MedicalRecord?>(null) }
    var recordToRefer by remember { mutableStateOf<MedicalRecord?>(null) }
    var recordToDiagnose by remember { mutableStateOf<MedicalRecord?>(null) }

    val filterFaskesPredicate: (MedicalRecord) -> Boolean = { record ->
        if (selectedFaskesFilter == "Semua") true
        else record.faskes.contains(selectedFaskesFilter, ignoreCase = true)
    }

    val todayPlans = plans.filter { DateUtils.isToday(it.planDate) && filterFaskesPredicate(it) }
    val todayControls = pendingControls.filter {
        it.controlDate != null && DateUtils.isToday(it.controlDate) && filterFaskesPredicate(it)
    }

    val allActivePlans = plans.filter(filterFaskesPredicate)
    val allPendingControls = pendingControls.filter(filterFaskesPredicate)

    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val softPageBrush = if (isLight) {
        Brush.verticalGradient(
            listOf(
                Color(0xFFF3F8FF),
                Color(0xFFF3FBF8),
                Color(0xFFFAF9FF)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surface
            )
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    TopOnAdManager.onUserActionClick(context)
                    showCreatePlanDialog = true
                },
                containerColor = if (isLight) Color(0xFF0284C7) else MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("fab_create_plan")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = if (isEn) "Create Plan" else "Buat Rencana",
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEn) "Treatment Plan" else "Rencana Berobat",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(softPageBrush)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                // Header Soft Pastel Tabs + Faskes Filter Bar
                Surface(
                    color = if (isLight) Color(0xFFFFFFFF).copy(alpha = 0.92f) else MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Segmented Pastel Pill Tabs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isLight) Color(0xFFEAF2FC) else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val todayCount = todayPlans.size + todayControls.size
                            val allCount = allActivePlans.size + allPendingControls.size

                            Surface(
                                onClick = {
                                    TopOnAdManager.onUserActionClick(context)
                                    selectedTab = 0
                                },
                                shape = RoundedCornerShape(11.dp),
                                color = if (selectedTab == 0) {
                                    if (isLight) Color.White else MaterialTheme.colorScheme.surface
                                } else {
                                    Color.Transparent
                                },
                                border = if (selectedTab == 0) {
                                    BorderStroke(1.dp, if (isLight) Color(0xFFBAE6FD) else MaterialTheme.colorScheme.primary)
                                } else null,
                                shadowElevation = if (selectedTab == 0) 1.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("tab_plan_today")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        tint = if (selectedTab == 0) Color(0xFF0369A1) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (isEn) "Today" else "Hari Ini",
                                        fontSize = 12.5.sp,
                                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selectedTab == 0) {
                                            if (isLight) Color(0xFF0369A1) else MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (selectedTab == 0) {
                                            if (isLight) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            if (isLight) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ) {
                                        Text(
                                            text = "$todayCount",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selectedTab == 0) Color(0xFF0369A1) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                onClick = {
                                    TopOnAdManager.onUserActionClick(context)
                                    selectedTab = 1
                                },
                                shape = RoundedCornerShape(11.dp),
                                color = if (selectedTab == 1) {
                                    if (isLight) Color.White else MaterialTheme.colorScheme.surface
                                } else {
                                    Color.Transparent
                                },
                                border = if (selectedTab == 1) {
                                    BorderStroke(1.dp, if (isLight) Color(0xFFA7F3D0) else MaterialTheme.colorScheme.primary)
                                } else null,
                                shadowElevation = if (selectedTab == 1) 1.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("tab_plan_all")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EventNote,
                                        contentDescription = null,
                                        tint = if (selectedTab == 1) Color(0xFF047857) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (isEn) "All Dates" else "Semua Tanggal",
                                        fontSize = 12.5.sp,
                                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selectedTab == 1) {
                                            if (isLight) Color(0xFF047857) else MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (selectedTab == 1) {
                                            if (isLight) Color(0xFFD1FAE5) else MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            if (isLight) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ) {
                                        Text(
                                            text = "$allCount",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selectedTab == 1) Color(0xFF047857) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Soft Pastel Faskes Filter Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Faskes:",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isLight) Color(0xFF475569) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FilterChip(
                                selected = selectedFaskesFilter == "Semua",
                                onClick = {
                                    TopOnAdManager.onUserActionClick(context)
                                    selectedFaskesFilter = "Semua"
                                },
                                label = {
                                    Text(
                                        if (isEn) "All" else "Semua",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selectedFaskesFilter == "Semua") FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isLight) Color(0xFFEEF2FF) else MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = if (isLight) Color(0xFF4338CA) else MaterialTheme.colorScheme.onPrimaryContainer,
                                    containerColor = if (isLight) Color(0xFFF8FAFC) else Color.Transparent
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedFaskesFilter == "Semua",
                                    borderColor = if (isLight) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = if (isLight) Color(0xFFC7D2FE) else MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.heightIn(min = 34.dp)
                            )
                            FilterChip(
                                selected = selectedFaskesFilter == "Wates",
                                onClick = {
                                    TopOnAdManager.onUserActionClick(context)
                                    selectedFaskesFilter = "Wates"
                                },
                                label = {
                                    Text(
                                        "Pusk. Wates",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selectedFaskesFilter == "Wates") FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isLight) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = if (isLight) Color(0xFF0369A1) else MaterialTheme.colorScheme.onPrimaryContainer,
                                    containerColor = if (isLight) Color(0xFFF8FAFC) else Color.Transparent
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedFaskesFilter == "Wates",
                                    borderColor = if (isLight) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = if (isLight) Color(0xFF93C5FD) else MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 34.dp)
                                    .testTag("filter_wates_chip")
                            )
                            FilterChip(
                                selected = selectedFaskesFilter == "Plosoklaten",
                                onClick = {
                                    TopOnAdManager.onUserActionClick(context)
                                    selectedFaskesFilter = "Plosoklaten"
                                },
                                label = {
                                    Text(
                                        "Pusk. Plosoklaten",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selectedFaskesFilter == "Plosoklaten") FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isLight) Color(0xFFECFDF5) else MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = if (isLight) Color(0xFF047857) else MaterialTheme.colorScheme.onPrimaryContainer,
                                    containerColor = if (isLight) Color(0xFFF8FAFC) else Color.Transparent
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedFaskesFilter == "Plosoklaten",
                                    borderColor = if (isLight) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = if (isLight) Color(0xFF86EFAC) else MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 34.dp)
                                    .testTag("filter_plosoklaten_chip")
                            )
                        }
                    }
                }
                HorizontalDivider(
                    color = if (isLight) Color(0xFFDBEAFE) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                )

                val displayPlans = if (selectedTab == 0) todayPlans else allActivePlans
                val displayControls = if (selectedTab == 0) todayControls else allPendingControls

                if (displayPlans.isEmpty() && displayControls.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 380.dp),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isLight) Color(0xFFFFFFFF).copy(alpha = 0.94f) else MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isLight) Color(0xFFD6E9FE) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isLight) {
                                            Brush.verticalGradient(
                                                listOf(Color(0xFFF5FAFF), Color(0xFFF3FBF8))
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.surfaceContainerLow,
                                                    MaterialTheme.colorScheme.surfaceContainerLow
                                                )
                                            )
                                        }
                                    )
                                    .padding(horizontal = 22.dp, vertical = 26.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(if (isLight) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(if (isLight) Color(0xFFCCFBF1) else MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocalHospital,
                                            contentDescription = null,
                                            tint = if (isLight) Color(0xFF0F766E) else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (isEn) {
                                        if (selectedTab == 0) "No treatment or follow-up schedule today." else "No active treatment plans yet."
                                    } else {
                                        if (selectedTab == 0) "Tidak ada jadwal berobat/kontrol hari ini." else "Belum ada rencana berobat aktif."
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isLight) Color(0xFF1E293B) else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isEn) {
                                        "Tap '+ Treatment Plan' to schedule a visit to Puskesmas Wates or Plosoklaten."
                                    } else {
                                        "Tekan '+ Rencana Berobat' untuk menjadwalkan ke Puskesmas Wates atau Plosoklaten."
                                    },
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = if (isLight) Color(0xFF64748B) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                if (selectedTab == 0 && (allActivePlans.isNotEmpty() || allPendingControls.isNotEmpty())) {
                                    val upcomingCount = allActivePlans.size + allPendingControls.size
                                    Surface(
                                        onClick = {
                                            TopOnAdManager.onUserActionClick(context)
                                            selectedTab = 1
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isLight) Color(0xFFECFDF5) else MaterialTheme.colorScheme.secondaryContainer,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isLight) Color(0xFFA7F3D0) else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.EventNote,
                                                contentDescription = null,
                                                tint = if (isLight) Color(0xFF047857) else MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (isEn) {
                                                    "View $upcomingCount in All Dates"
                                                } else {
                                                    "Lihat $upcomingCount Jadwal di Semua Tanggal"
                                                },
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isLight) Color(0xFF047857) else MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Section: Jadwal Kontrol Kembali
                        if (displayControls.isNotEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isLight) Color(0xFFFEF3C7) else StatusNeedControl.copy(alpha = 0.16f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isLight) Color(0xFFFDE68A) else StatusNeedControl.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EventRepeat,
                                            contentDescription = null,
                                            tint = if (isLight) Color(0xFFB45309) else StatusNeedControl,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isEn) "Follow-up Schedules (${displayControls.size})" else "Jadwal Kontrol Kembali (${displayControls.size})",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLight) Color(0xFFB45309) else StatusNeedControl
                                        )
                                    }
                                }
                            }

                            items(displayControls, key = { "ctrl_${it.id}" }) { record ->
                                CompactControlCardItem(
                                    record = record,
                                    onCompleteControl = {
                                        TopOnAdManager.onUserActionClick(context)
                                        viewModel.markControlCompleted(record.id)
                                    }
                                )
                            }
                        }

                        // Section: Rencana Berobat
                        if (displayPlans.isNotEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isLight) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isLight) Color(0xFFBAE6FD) else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                                            contentDescription = null,
                                            tint = if (isLight) Color(0xFF0369A1) else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isEn) "Student Treatment Plans (${displayPlans.size})" else "Rencana Berobat Siswa (${displayPlans.size})",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLight) Color(0xFF0369A1) else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            itemsIndexed(displayPlans, key = { _, it -> "plan_${it.id}" }) { index, record ->
                                CompactPlanCardItem(
                                    record = record,
                                    number = index + 1,
                                    onTreatHere = {
                                        TopOnAdManager.onUserActionClick(context)
                                        val uksFaskes = schoolProfile.primaryFaskesName.ifBlank { "UKS Sekolah" }
                                        recordToDiagnose = record.copy(
                                            faskes = if (record.faskes.contains("UKS", ignoreCase = true)) record.faskes else uksFaskes
                                        )
                                    },
                                    onDepart = {
                                        TopOnAdManager.onUserActionClick(context)
                                        recordToRefer = record
                                    },
                                    onDiagnose = {
                                        TopOnAdManager.onUserActionClick(context)
                                        recordToDiagnose = record
                                    },
                                    onEdit = {
                                        TopOnAdManager.onUserActionClick(context)
                                        recordToEdit = record
                                    },
                                    onDelete = {
                                        TopOnAdManager.onUserActionClick(context)
                                        viewModel.deleteRecord(record)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreatePlanDialog) {
        CreatePlanDialog(
            students = students,
            primaryFaskesName = schoolProfile.primaryFaskesName,
            secondaryFaskesName = schoolProfile.secondaryFaskesName,
            allFaskesList = schoolProfile.getAllFaskes(),
            currentUsername = currentUsername,
            currentWaliName = waliName,
            onDismiss = { showCreatePlanDialog = false },
            onConfirm = { student, faskes, complaint, planDate, time, escort, notes ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.createTreatmentPlan(student, faskes, complaint, planDate, time, escort, notes)
                showCreatePlanDialog = false
            }
        )
    }

    recordToEdit?.let { editingRecord ->
        CreatePlanDialog(
            students = students,
            primaryFaskesName = schoolProfile.primaryFaskesName,
            secondaryFaskesName = schoolProfile.secondaryFaskesName,
            allFaskesList = schoolProfile.getAllFaskes(),
            existingRecord = editingRecord,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            onDismiss = { recordToEdit = null },
            onConfirm = { student, faskes, complaint, planDate, time, escort, notes ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.editTreatmentPlan(
                    existingRecord = editingRecord,
                    student = student,
                    faskes = faskes,
                    complaint = complaint,
                    planDate = planDate,
                    departureTime = time,
                    escortName = escort,
                    notes = notes
                )
                recordToEdit = null
            }
        )
    }

    recordToRefer?.let { record ->
        DepartReferralDialog(
            record = record,
            allFaskesList = schoolProfile.getAllFaskes(),
            defaultEscortName = record.escortName.ifBlank { viewModel.waliName.value },
            onDismiss = { recordToRefer = null },
            onConfirmDeparture = { targetFaskes, escortName ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.markDepartedToFaskes(record.id, targetFaskes, escortName)
                recordToRefer = null
            },
            onDirectDiagnose = { targetFaskes, escortName ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.markDepartedToFaskes(record.id, targetFaskes, escortName)
                recordToDiagnose = record.copy(faskes = targetFaskes, escortName = escortName, status = "DEPARTED")
                recordToRefer = null
            }
        )
    }

    recordToDiagnose?.let { record ->
        InputTreatmentResultDialog(
            record = record,
            onDismiss = { recordToDiagnose = null },
            onConfirm = { diagnosis, actionsTaken, prescription, needsControl, controlDate, notes, isInpatient, inpatientRoom ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.submitTreatmentResult(
                    record = record,
                    diagnosis = diagnosis,
                    actionsTaken = actionsTaken,
                    prescription = prescription,
                    needsControl = needsControl,
                    controlDate = controlDate,
                    additionalNotes = notes,
                    isInpatient = isInpatient,
                    inpatientRoom = inpatientRoom
                )
                recordToDiagnose = null
            }
        )
    }
}

@Composable
fun CompactPlanCardItem(
    record: MedicalRecord,
    onTreatHere: () -> Unit,
    onDepart: () -> Unit,
    onDiagnose: () -> Unit,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit,
    number: Int? = null
) {
    val isEn = LocalAppStrings.current.isEnglish
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val isWates = record.faskes.contains("Wates", ignoreCase = true)
    val accentColor = if (isWates) Color(0xFF0D9488) else Color(0xFF0284C7)
    val cardBgColor = if (isLight) {
        if (isWates) Color(0xFFF3FBF9) else Color(0xFFF3F9FF)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val cardBorderColor = if (isLight) {
        if (isWates) Color(0xFFB8ECE1) else Color(0xFFCCE3FD)
    } else {
        accentColor.copy(alpha = 0.35f)
    }
    val isToday = DateUtils.isToday(record.planDate)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_plan_${record.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        border = BorderStroke(1.dp, cardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left Accent Color Stripe
            Box(
                modifier = Modifier
                    .width(4.5.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Baris 1: Nama + Asrama di kiri, Status + Edit/Hapus di kanan
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (number != null) "$number. ${record.studentName}" else record.studentName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = record.studentDormitory,
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        StatusBadge(status = record.status)
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier
                                .size(30.dp)
                                .testTag("btn_edit_plan_${record.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = if (isEn) "Edit Plan" else "Edit Rencana",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = if (isEn) "Delete" else "Hapus",
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Baris 2: Strip Jadwal & Tujuan Faskes sejajar (1 baris ringkas tanpa pengulangan tanggal)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.30f)
                            else accentColor.copy(alpha = 0.08f)
                        )
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = if (isEn) "Faskes Date" else "Tanggal ke Faskes",
                            tint = accentColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        val scheduleLabel = buildString {
                            append(DateUtils.getRelativeDateLabel(record.planDate))
                            if (record.departureTime.isNotBlank()) {
                                append(" • ${record.departureTime} WIB")
                            }
                        }
                        Text(
                            text = scheduleLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    FaskesBadge(faskes = record.faskes)
                }

                // Baris 3: Keluhan
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isLight) Color(0xFFFFFFFF).copy(alpha = 0.78f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        )
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                append(if (isEn) "Complaint: " else "Keluhan: ")
                            }
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                append(record.complaint.ifBlank { "-" })
                            }
                        },
                        fontSize = 11.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Baris 4: Info Pendamping & Penginput sejajar rapi (tidak terjepit tombol)
                val escortLabel = record.escortName.trim()
                val creatorLabel = record.createdBy.ifBlank { escortLabel.ifBlank { "-" } }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (escortLabel.isNotBlank()) "👤 $escortLabel" else "",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Input: $creatorLabel",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Baris 5: Tombol Aksi seimbang memanfaatkan ruang penuh
                if (record.status == "PLANNED" || record.status == "MENUNGGU" || record.status == "SIAP JALAN") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onTreatHere,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .testTag("btn_treat_here_${record.id}"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Healing,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isEn) "Treat Here" else "Dirawat di Sini",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = onDepart,
                            colors = ButtonDefaults.buttonColors(containerColor = StatusDeparted),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .testTag("btn_depart_${record.id}"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isEn) "Depart" else "Berangkatkan",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else if (record.status == "DEPARTED" || record.status == "DIANTER") {
                    Button(
                        onClick = onDiagnose,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .testTag("btn_input_result_${record.id}"),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isEn) "Log Diagnosis" else "Input Diagnosa", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CompactControlCardItem(
    record: MedicalRecord,
    onCompleteControl: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_control_${record.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isLight) Color(0xFFFFFBEB) else StatusNeedControl.copy(alpha = 0.12f)
        ),
        border = BorderStroke(
            1.dp,
            if (isLight) Color(0xFFFDE68A) else StatusNeedControl.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = record.studentName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = record.studentDormitory,
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FaskesBadge(faskes = record.faskes)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = StatusNeedControl,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                val dateLabel = record.controlDate?.let {
                    "${DateUtils.formatFullDate(it)} (${DateUtils.getRelativeDateLabel(it)})"
                } ?: if (isEn) "Follow-up schedule" else "Jadwal kontrol"
                Text(
                    text = if (isEn) "Follow-up: $dateLabel" else "Kontrol: $dateLabel",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = StatusNeedControl
                )
            }

            if (record.diagnosis.isNotBlank()) {
                Text(
                    text = if (isEn) "Diagnosis: ${record.diagnosis}" else "Diagnosa: ${record.diagnosis}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onCompleteControl,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isLight) Color.White.copy(alpha = 0.8f) else Color.Transparent,
                        contentColor = if (isLight) Color(0xFFB45309) else MaterialTheme.colorScheme.primary
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isLight) Color(0xFFFCD34D) else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("btn_complete_control_${record.id}"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isEn) "Complete Follow-up" else "Tuntas Kontrol", fontSize = 11.sp)
                }
            }
        }
    }
}
