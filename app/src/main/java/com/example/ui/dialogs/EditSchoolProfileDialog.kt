package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FaskesContactInfo
import com.example.data.model.SchoolProfile
import com.example.util.i18n.LocalAppStrings

private data class FaskesDraft(
    val name: String = "",
    val address: String = "",
    val phone: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSchoolProfileDialog(
    currentProfile: SchoolProfile,
    onDismiss: () -> Unit,
    onSave: (SchoolProfile) -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f

    var schoolName by remember { mutableStateOf(currentProfile.schoolName) }
    var shortName by remember { mutableStateOf(currentProfile.shortName) }
    var adminName by remember { mutableStateOf(currentProfile.adminName) }
    var address by remember { mutableStateOf(currentProfile.address) }
    var city by remember { mutableStateOf(currentProfile.city) }
    val tenantCode = remember(currentProfile.tenantCode) { currentProfile.tenantCode }

    val initialPrimary = remember(currentProfile) {
        currentProfile.getFaskesContact(currentProfile.primaryFaskesName.ifBlank { "UKS Sekolah" })
    }
    var primaryFaskesName by remember { mutableStateOf(currentProfile.primaryFaskesName) }
    var primaryFaskesAddress by remember {
        mutableStateOf(
            currentProfile.faskesContacts.entries
                .firstOrNull { it.key.equals(currentProfile.primaryFaskesName.trim(), ignoreCase = true) }
                ?.value?.address
                ?: ""
        )
    }
    var primaryFaskesPhone by remember { mutableStateOf(initialPrimary.phone) }

    val initialSecondary = remember(currentProfile) {
        if (currentProfile.secondaryFaskesName.isNotBlank()) {
            currentProfile.getFaskesContact(currentProfile.secondaryFaskesName)
        } else {
            FaskesContactInfo("")
        }
    }
    var secondaryFaskesName by remember { mutableStateOf(currentProfile.secondaryFaskesName) }
    var secondaryFaskesAddress by remember { mutableStateOf(initialSecondary.address) }
    var secondaryFaskesPhone by remember { mutableStateOf(initialSecondary.phone) }

    val additionalFaskes = remember {
        mutableStateListOf<FaskesDraft>().apply {
            currentProfile.additionalFaskesList.forEach { name ->
                val info = currentProfile.getFaskesContact(name)
                add(FaskesDraft(name = name, address = info.address, phone = info.phone))
            }
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val headerBrush = if (isLight) {
        Brush.horizontalGradient(listOf(Color(0xFF0F766E), Color(0xFF0284C7), Color(0xFF1D4ED8)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF115E59), Color(0xFF075985), Color(0xFF1E3A8A)))
    }
    val pageBg = if (isLight) Color(0xFFF4F9FC) else MaterialTheme.colorScheme.surface
    val identityCardBg = if (isLight) Color(0xFFF0F9FF) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    val identityCardBorder = if (isLight) Color(0xFFBAE6FD) else Color(0xFF0284C7).copy(alpha = 0.4f)
    val identityAccent = if (isLight) Color(0xFF0369A1) else Color(0xFF7DD3FC)

    val compactFieldTextStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
    val fieldShape = RoundedCornerShape(10.dp)
    val identityFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = if (isLight) Color.White else MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = if (isLight) Color.White else MaterialTheme.colorScheme.surface,
        focusedBorderColor = Color(0xFF0284C7),
        unfocusedBorderColor = if (isLight) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.outlineVariant,
        focusedLabelColor = identityAccent
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = pageBg,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.windowInsetsPadding(
            WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
        )
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 660.dp)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // Header Gradasi Teal -> Biru ala Klaim Anak Kristen
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBrush)
                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.45f))
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.5.dp, Color(0xFF99F6E4), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = null,
                                    tint = Color(0xFF0F766E),
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "School & Facility Profile" else "Profil Sekolah & Faskes",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        val code = tenantCode.trim()
                                        if (code.isNotBlank()) {
                                            append(code)
                                            append(" • ")
                                        }
                                        append(
                                            if (isEn) {
                                                "School identity, letterhead & referral facilities"
                                            } else {
                                                "Identitas sekolah, kop surat & faskes rujukan"
                                            }
                                        )
                                    },
                                    fontSize = 10.5.sp,
                                    color = Color(0xFFE0F2FE),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_close_school_profile_dialog")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isEn) "Close" else "Tutup",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Isi Form Rapat, Berwarna & Terkelompok Rapi
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Kartu 1: Identitas Sekolah & Kop Surat
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = identityCardBg,
                        border = BorderStroke(1.dp, identityCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = Color(0xFF0284C7).copy(alpha = 0.14f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.School,
                                            contentDescription = null,
                                            tint = Color(0xFF0284C7),
                                            modifier = Modifier
                                                .padding(4.dp)
                                                .size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isEn) "School Identity & Letterhead" else "Identitas Sekolah & Kop Surat",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = identityAccent
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isLight) Color(0xFFE0F2FE) else Color(0xFF075985),
                                    border = BorderStroke(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.7f))
                                ) {
                                    Text(
                                        text = if (isEn) "PDF Header" else "Kop PDF",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = identityAccent,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = schoolName,
                                onValueChange = { schoolName = it },
                                label = {
                                    Text(
                                        text = if (isEn) "Full School / Foundation Name" else "Nama Lengkap Sekolah / Yayasan",
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        tint = Color(0xFF0284C7),
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                textStyle = compactFieldTextStyle,
                                shape = fieldShape,
                                colors = identityFieldColors,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("school_name_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = shortName,
                                    onValueChange = { shortName = it },
                                    label = {
                                        Text(
                                            text = if (isEn) "Short Name" else "Nama Singkat",
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    textStyle = compactFieldTextStyle,
                                    shape = fieldShape,
                                    colors = identityFieldColors,
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .testTag("short_name_input")
                                )

                                OutlinedTextField(
                                    value = tenantCode,
                                    onValueChange = {},
                                    readOnly = true,
                                    enabled = false,
                                    label = {
                                        Text(
                                            text = if (isEn) "Tenant Code" else "Kode Tenant",
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = if (isEn) "Tenant Code Locked" else "Kode Tenant Terkunci",
                                            tint = if (isLight) Color(0xFF475569) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    textStyle = compactFieldTextStyle,
                                    shape = fieldShape,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                        disabledContainerColor = if (isLight) Color(0xFFE2E8F0).copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        disabledBorderColor = if (isLight) Color(0xFF94A3B8).copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                        disabledLabelColor = if (isLight) Color(0xFF475569) else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .testTag("tenant_code_input")
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isLight) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, identityCardBorder.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = identityAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (isEn) {
                                            "Tenant Code is locked by system to protect student & Wali Asuh links."
                                        } else {
                                            "Kode Tenant terkunci otomatis agar relasi database siswa & wali tetap aman."
                                        },
                                        fontSize = 10.5.sp,
                                        color = if (isLight) Color(0xFF334155) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 14.sp
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = city,
                                    onValueChange = { city = it },
                                    label = {
                                        Text(
                                            text = if (isEn) "City / Regency" else "Kota / Kab.",
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = Color(0xFF0284C7),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    textStyle = compactFieldTextStyle,
                                    shape = fieldShape,
                                    colors = identityFieldColors,
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("city_input")
                                )

                                OutlinedTextField(
                                    value = adminName,
                                    onValueChange = { adminName = it },
                                    label = {
                                        Text(
                                            text = if (isEn) "Primary Admin" else "Admin Utama",
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = Color(0xFF0F766E),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    textStyle = compactFieldTextStyle,
                                    shape = fieldShape,
                                    colors = identityFieldColors,
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_name_input")
                                )
                            }

                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = {
                                    Text(
                                        text = if (isEn) "Full School Address (PDF Letterhead)" else "Alamat Lengkap Sekolah (Kop Surat PDF)",
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                placeholder = {
                                    Text(
                                        text = if (isEn) "St. ..., District ..., City/Regency ..." else "Jl. ..., Kec. ..., Kab./Kota ...",
                                        fontSize = 12.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = Color(0xFF0284C7),
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                textStyle = compactFieldTextStyle,
                                shape = fieldShape,
                                colors = identityFieldColors,
                                minLines = 1,
                                maxLines = 2,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("school_address_input")
                            )
                        }
                    }

                    // Header Section Daftar Fasilitas Kesehatan (Faskes)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isLight) Color(0xFFF0FDFA) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(
                            1.dp,
                            if (isLight) Color(0xFF99F6E4) else Color(0xFF0F766E).copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF0F766E).copy(alpha = 0.14f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalHospital,
                                    contentDescription = null,
                                    tint = Color(0xFF0F766E),
                                    modifier = Modifier
                                        .padding(5.dp)
                                        .size(16.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "Health Facilities List (Faskes)" else "Daftar Fasilitas Kesehatan (Faskes)",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = if (isLight) Color(0xFF0F766E) else Color(0xFF5EEAD4)
                                )
                                Text(
                                    text = if (isEn) {
                                        "Auto-synced to Puskesmas & Facility Info for all Wali Asuh."
                                    } else {
                                        "Otomatis tampil di menu Puskesmas Saya & Info Faskes untuk semua Wali Asuh."
                                    },
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }

                    // Faskes 1: Utama (Emerald / Hijau Segar)
                    FaskesEditorCard(
                        title = if (isEn) "Faskes 1 • Primary (Internal)" else "Faskes 1 • Utama (Internal)",
                        badgeText = if (isEn) "PRIMARY" else "INTERNAL",
                        accentColor = Color(0xFF047857),
                        containerColor = if (isLight) Color(0xFFECFDF5) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        borderColor = if (isLight) Color(0xFF6EE7B7) else Color(0xFF10B981).copy(alpha = 0.45f),
                        nameLabel = if (isEn) "Primary Facility Name" else "Nama Faskes Utama",
                        namePlaceholder = "UKS Sekolah",
                        name = primaryFaskesName,
                        onNameChange = { primaryFaskesName = it },
                        address = primaryFaskesAddress,
                        onAddressChange = { primaryFaskesAddress = it },
                        phone = primaryFaskesPhone,
                        onPhoneChange = { primaryFaskesPhone = it },
                        nameTestTag = "primary_faskes_input",
                        addressTestTag = "primary_faskes_address_input",
                        phoneTestTag = "primary_faskes_phone_input",
                        isEn = isEn,
                        isLight = isLight
                    )

                    // Faskes 2: Rujukan Pertama (Biru Langit)
                    FaskesEditorCard(
                        title = if (isEn) "Faskes 2 • First Referral" else "Faskes 2 • Rujukan Pertama",
                        badgeText = if (isEn) "REFERRAL 1" else "RUJUKAN 1",
                        accentColor = Color(0xFF1D4ED8),
                        containerColor = if (isLight) Color(0xFFEFF6FF) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        borderColor = if (isLight) Color(0xFF93C5FD) else Color(0xFF3B82F6).copy(alpha = 0.45f),
                        nameLabel = if (isEn) "Referral Puskesmas / Clinic Name" else "Nama Puskesmas / Klinik Rujukan",
                        namePlaceholder = if (isEn) "e.g.: Puskesmas Kecamatan" else "misal: Puskesmas Kecamatan",
                        name = secondaryFaskesName,
                        onNameChange = { secondaryFaskesName = it },
                        address = secondaryFaskesAddress,
                        onAddressChange = { secondaryFaskesAddress = it },
                        phone = secondaryFaskesPhone,
                        onPhoneChange = { secondaryFaskesPhone = it },
                        nameTestTag = "secondary_faskes_input",
                        addressTestTag = "secondary_faskes_address_input",
                        phoneTestTag = "secondary_faskes_phone_input",
                        isEn = isEn,
                        isLight = isLight
                    )

                    // Faskes Tambahan (Faskes 3, Faskes 4, dst. — Indigo / Violet lembut)
                    additionalFaskes.forEachIndexed { index, draft ->
                        val isAmberAccent = index % 2 == 1
                        FaskesEditorCard(
                            title = if (isEn) "Faskes ${index + 3} • Additional Referral" else "Faskes ${index + 3} • Rujukan Tambahan",
                            badgeText = "#${index + 3}",
                            accentColor = if (isAmberAccent) Color(0xFFB45309) else Color(0xFF6D28D9),
                            containerColor = when {
                                !isLight -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                isAmberAccent -> Color(0xFFFFFBEB)
                                else -> Color(0xFFF5F3FF)
                            },
                            borderColor = when {
                                !isLight && isAmberAccent -> Color(0xFFF59E0B).copy(alpha = 0.45f)
                                !isLight -> Color(0xFF8B5CF6).copy(alpha = 0.45f)
                                isAmberAccent -> Color(0xFFFCD34D)
                                else -> Color(0xFFC4B5FD)
                            },
                            nameLabel = if (isEn) "Referral Facility Name" else "Nama Faskes Rujukan",
                            namePlaceholder = if (isEn) "e.g.: Hospital / Puskesmas 2 / Clinic" else "misal: RSUD / Puskesmas 2 / Klinik",
                            name = draft.name,
                            onNameChange = { additionalFaskes[index] = draft.copy(name = it) },
                            address = draft.address,
                            onAddressChange = { additionalFaskes[index] = draft.copy(address = it) },
                            phone = draft.phone,
                            onPhoneChange = { additionalFaskes[index] = draft.copy(phone = it) },
                            nameTestTag = "additional_faskes_input_$index",
                            addressTestTag = "additional_faskes_address_input_$index",
                            phoneTestTag = "additional_faskes_phone_input_$index",
                            isEn = isEn,
                            isLight = isLight,
                            onRemove = { additionalFaskes.removeAt(index) }
                        )
                    }

                    // Tombol Tambah Faskes Rujukan
                    Surface(
                        onClick = { additionalFaskes.add(FaskesDraft()) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isLight) Color(0xFFEEF2FF) else Color(0xFF312E81).copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, if (isLight) Color(0xFFA5B4FC) else Color(0xFF818CF8)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_add_faskes_field")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = if (isLight) Color(0xFF4338CA) else Color(0xFFC7D2FE),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEn) {
                                    "Add Referral Facility (${additionalFaskes.size + 3})"
                                } else {
                                    "Tambah Faskes Rujukan (${additionalFaskes.size + 3})"
                                },
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isLight) Color(0xFF4338CA) else Color(0xFFC7D2FE)
                            )
                        }
                    }
                }

                // Footer Aksi Tetap Terlihat di Bawah
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                Surface(
                    color = if (isLight) Color.White else MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = if (isEn) "Cancel" else "Batal",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = {
                                if (schoolName.isNotBlank() && shortName.isNotBlank()) {
                                    val resolvedPrimary = primaryFaskesName.trim().ifBlank { "UKS Sekolah" }
                                    val resolvedSecondary = secondaryFaskesName.trim()
                                    val cleanedAdditional = additionalFaskes
                                        .map { it.copy(name = it.name.trim(), address = it.address.trim(), phone = it.phone.trim()) }
                                        .filter { it.name.isNotBlank() }

                                    val contactMap = linkedMapOf<String, FaskesContactInfo>()
                                    if (primaryFaskesAddress.isNotBlank() || primaryFaskesPhone.isNotBlank()) {
                                        contactMap[resolvedPrimary] = FaskesContactInfo(
                                            name = resolvedPrimary,
                                            address = primaryFaskesAddress.trim(),
                                            phone = primaryFaskesPhone.trim()
                                        )
                                    }
                                    if (resolvedSecondary.isNotBlank() &&
                                        (secondaryFaskesAddress.isNotBlank() || secondaryFaskesPhone.isNotBlank())
                                    ) {
                                        contactMap[resolvedSecondary] = FaskesContactInfo(
                                            name = resolvedSecondary,
                                            address = secondaryFaskesAddress.trim(),
                                            phone = secondaryFaskesPhone.trim()
                                        )
                                    }
                                    cleanedAdditional.forEach { draft ->
                                        if (draft.address.isNotBlank() || draft.phone.isNotBlank()) {
                                            contactMap[draft.name] = FaskesContactInfo(
                                                name = draft.name,
                                                address = draft.address,
                                                phone = draft.phone
                                            )
                                        }
                                    }

                                    onSave(
                                        currentProfile.copy(
                                            schoolName = schoolName.trim(),
                                            shortName = shortName.trim(),
                                            adminName = adminName.trim().ifBlank { "Admin Utama" },
                                            address = address.trim(),
                                            city = city.trim().ifBlank { "Indonesia" },
                                            tenantCode = currentProfile.tenantCode.ifBlank { tenantCode.trim() },
                                            primaryFaskesName = resolvedPrimary,
                                            secondaryFaskesName = resolvedSecondary,
                                            additionalFaskesList = cleanedAdditional.map { it.name },
                                            faskesContacts = contactMap
                                        )
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0F766E),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                                .testTag("save_school_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEn) "Save Profile" else "Simpan Profil",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FaskesEditorCard(
    title: String,
    badgeText: String,
    accentColor: Color,
    containerColor: Color,
    borderColor: Color,
    nameLabel: String,
    namePlaceholder: String,
    name: String,
    onNameChange: (String) -> Unit,
    address: String,
    onAddressChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    nameTestTag: String,
    addressTestTag: String,
    phoneTestTag: String,
    isEn: Boolean,
    isLight: Boolean,
    onRemove: (() -> Unit)? = null
) {
    val compactTextStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
    val fieldShape = RoundedCornerShape(10.dp)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = if (isLight) Color.White else MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = if (isLight) Color.White else MaterialTheme.colorScheme.surface,
        focusedBorderColor = accentColor,
        unfocusedBorderColor = if (isLight) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.outlineVariant,
        focusedLabelColor = accentColor
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accentColor.copy(alpha = 0.14f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalHospital,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(14.dp)
                        )
                    }
                    Text(
                        text = title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isLight) accentColor else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accentColor
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (onRemove != null) {
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = if (isEn) "Delete $title" else "Hapus $title",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text(nameLabel, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                placeholder = { Text(namePlaceholder, fontSize = 12.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.LocalHospital,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                },
                textStyle = compactTextStyle,
                shape = fieldShape,
                colors = fieldColors,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(nameTestTag)
            )

            OutlinedTextField(
                value = address,
                onValueChange = onAddressChange,
                label = {
                    Text(
                        text = if (isEn) "Facility Address (optional)" else "Alamat Faskes (opsional)",
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                placeholder = {
                    Text(
                        if (isEn) "St. ..., District ..., City/Regency ..." else "Jl. ..., Kec. ..., Kab./Kota ...",
                        fontSize = 12.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                },
                textStyle = compactTextStyle,
                shape = fieldShape,
                colors = fieldColors,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(addressTestTag)
            )

            OutlinedTextField(
                value = phone,
                onValueChange = onPhoneChange,
                label = {
                    Text(
                        text = if (isEn) "Phone / ER Number (optional)" else "No. Telepon / IGD (opsional)",
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                placeholder = {
                    Text(
                        if (isEn) "e.g.: (0354) 441012 / 08..." else "misal: (0354) 441012 / 08...",
                        fontSize = 12.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                },
                textStyle = compactTextStyle,
                shape = fieldShape,
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(phoneTestTag)
            )
        }
    }
}
