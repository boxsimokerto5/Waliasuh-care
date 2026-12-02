package com.example.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WaliAccount
import com.example.ui.theme.WaliPrimary
import com.example.util.PasswordGenerator
import com.example.util.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddWaliAccountDialog(
    schoolName: String = "",
    anakAdminCount: Int = 0,
    maxAnakAdmin: Int = WaliAccount.MAX_ANAK_ADMIN_PER_SCHOOL,
    anakAdminPinCount: Int = 0,
    maxAnakAdminPin: Int = WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL,
    initialRole: String = WaliAccount.ROLE_WALI,
    onDismiss: () -> Unit,
    onConfirm: (name: String, username: String, dormitory: String, phone: String, password: String, role: String) -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val resolvedSchoolName = schoolName.ifBlank { if (isEn) "Your School" else "Sekolah Anda" }
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var userEditedUsername by remember { mutableStateOf(false) }
    var selectedDormitory by remember(initialRole) {
        mutableStateOf(
            if (initialRole == WaliAccount.ROLE_GURU_NGAJI || initialRole == WaliAccount.ROLE_PETUGAS_KESEHATAN) {
                "Umum"
            } else {
                "Asrama Putra"
            }
        )
    }
    var selectedRole by remember(initialRole) { mutableStateOf(initialRole) }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf(PasswordGenerator.generateRandomPassword()) }
    var passwordVisible by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = null,
                        tint = WaliPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val dialogTitle = when (selectedRole) {
                        WaliAccount.ROLE_GURU_NGAJI -> if (isEn) "Add Mengaji Teacher Account" else "Tambah Akun Guru Ngaji"
                        WaliAccount.ROLE_PETUGAS_KESEHATAN -> if (isEn) "Add Health Officer Account" else "Tambah Akun Petugas Kesehatan"
                        else -> if (isEn) "Add Wali Asuh Account" else "Tambah Akun Wali Asuh"
                    }
                    Text(
                        text = dialogTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = if (isEn) {
                        "Register a login account for $resolvedSchoolName. The username & password will be shown on the Access Card for app login."
                    } else {
                        "Daftarkan akun login untuk $resolvedSchoolName. Username & password akan ditampilkan di Kartu Akses untuk login ke aplikasi."
                    },
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                // Nama Lengkap Wali Asuh
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (!userEditedUsername) {
                            username = it.lowercase().replace(" ", "").filter { ch -> ch.isLetterOrDigit() }
                        }
                        errorMessage = null
                    },
                    label = { Text(if (isEn) "Wali Asuh Full Name *" else "Nama Lengkap Wali Asuh *") },
                    placeholder = { Text(if (isEn) "Example: Sari Devi, M.Pd" else "Contoh: Sari Devi, M.Pd") },
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = null, tint = WaliPrimary)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_wali_name"),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                // Username Login
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        userEditedUsername = true
                        errorMessage = null
                    },
                    label = { Text(if (isEn) "App Login Username *" else "Username Login Aplikasi *") },
                    placeholder = { Text(if (isEn) "Example: saridevi" else "Contoh: saridevi") },
                    leadingIcon = {
                        Icon(Icons.Default.AccountCircle, contentDescription = null, tint = WaliPrimary)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_wali_username"),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                // Peran Akun (Wali Asuh vs Guru Ngaji)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isEn) "Account Role & Access:" else "Peran & Hak Akses Akun:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val quotaFull = anakAdminCount >= maxAnakAdmin
                    val quotaPinFull = anakAdminPinCount >= maxAnakAdminPin
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedRole == WaliAccount.ROLE_WALI,
                            onClick = { selectedRole = WaliAccount.ROLE_WALI },
                            label = {
                                Text(
                                    if (isEn) "Wali Asuh (Full)" else "Wali Asuh (Penuh)",
                                    fontSize = 11.sp
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .testTag("chip_add_role_wali")
                        )
                        FilterChip(
                            selected = selectedRole == WaliAccount.ROLE_WALI_ANAK_ADMIN,
                            enabled = !quotaFull || selectedRole == WaliAccount.ROLE_WALI_ANAK_ADMIN,
                            onClick = {
                                if (!quotaFull) {
                                    selectedRole = WaliAccount.ROLE_WALI_ANAK_ADMIN
                                }
                            },
                            label = {
                                Text(
                                    if (isEn) "Wali + Main Sub-Admin ($anakAdminCount/$maxAnakAdmin)"
                                    else "Wali + Anak Admin Utama ($anakAdminCount/$maxAnakAdmin)",
                                    fontSize = 11.sp
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .testTag("chip_add_role_anak_admin")
                        )
                        FilterChip(
                            selected = selectedRole == WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN,
                            enabled = !quotaPinFull || selectedRole == WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN,
                            onClick = {
                                if (!quotaPinFull) {
                                    selectedRole = WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN
                                }
                            },
                            label = {
                                Text(
                                    if (isEn) "Wali + Task Pin Admin ($anakAdminPinCount/$maxAnakAdminPin)"
                                    else "Wali + Admin Penyematan ($anakAdminPinCount/$maxAnakAdminPin)",
                                    fontSize = 11.sp
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .testTag("chip_add_role_anak_admin_pin")
                        )
                        FilterChip(
                            selected = selectedRole == WaliAccount.ROLE_GURU_NGAJI,
                            onClick = {
                                selectedRole = WaliAccount.ROLE_GURU_NGAJI
                                selectedDormitory = "Umum"
                            },
                            label = {
                                Text(
                                    if (isEn) "Mengaji Teacher (Mengaji Only)" else "Guru Ngaji (Hanya Mengaji)",
                                    fontSize = 11.sp
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .testTag("chip_add_role_guru_ngaji")
                        )
                        FilterChip(
                            selected = selectedRole == WaliAccount.ROLE_PETUGAS_KESEHATAN,
                            onClick = {
                                selectedRole = WaliAccount.ROLE_PETUGAS_KESEHATAN
                                selectedDormitory = "Umum"
                            },
                            label = {
                                Text(
                                    if (isEn) "Health Officer (UKS / Medical)" else "Petugas Kesehatan (UKS/Medis)",
                                    fontSize = 11.sp
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .testTag("chip_add_role_petugas_kesehatan")
                        )
                    }
                    if (selectedRole == WaliAccount.ROLE_WALI_ANAK_ADMIN) {
                        Text(
                            text = if (isEn) {
                                "Pinned with Main Schedule Sub-Admin access: can change shifts, pin extra tasks (hospital/dormitory), set leave, and upload/download schedule CSVs."
                            } else {
                                "Disematkan fitur Anak Admin Utama: bisa langsung klik di aplikasi untuk ubah shift, sematkan tugas tambahan (RS/Asrama), atur izin, serta upload & download CSV jadwal."
                            },
                            fontSize = 10.5.sp,
                            color = androidx.compose.ui.graphics.Color(0xFF4338CA),
                            lineHeight = 14.sp
                        )
                    } else if (selectedRole == WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN) {
                        Text(
                            text = if (isEn) {
                                "Pinned with Task Pin Sub-Admin access: can ONLY pin/unpin Extra Tasks & Hospital/Faskes duties. Shifts, leave, and CSV upload remain locked."
                            } else {
                                "Disematkan fitur Anak Admin Penyematan: HANYA dapat menyematkan/mencabut Tugas Tambahan & Jaga RS/Faskes. Shift, izin, dan upload CSV tetap terkunci."
                            },
                            fontSize = 10.5.sp,
                            color = androidx.compose.ui.graphics.Color(0xFF0F766E),
                            lineHeight = 14.sp
                        )
                    } else if (quotaFull && quotaPinFull && selectedRole == WaliAccount.ROLE_WALI) {
                        Text(
                            text = if (isEn) {
                                "Both Sub-Admin quotas are full ($anakAdminCount/$maxAnakAdmin Main, $anakAdminPinCount/$maxAnakAdminPin Pin). Unpin one first to assign another."
                            } else {
                                "Kuota Anak Admin Utama ($anakAdminCount/$maxAnakAdmin) & Penyematan ($anakAdminPinCount/$maxAnakAdminPin) penuh. Cabut salah satu dulu."
                            },
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.error,
                            lineHeight = 14.sp
                        )
                    }
                    if (selectedRole == WaliAccount.ROLE_GURU_NGAJI) {
                        Text(
                            text = if (isEn) {
                                "Opens the complete Mengaji portal (all students): input progress, scan student QR cards, view Jilid Recap, Digital Qur'an, and print Mengaji cards — without medical access or deletion rights."
                            } else {
                                "Membuka menu Mengaji lengkap (semua siswa): input setoran, scan QR kartu siswa, Rekap Jilid, Al-Qur'an Digital, dan cetak Kartu Mengaji — tanpa akses medis maupun tombol hapus."
                            },
                            fontSize = 10.5.sp,
                            color = androidx.compose.ui.graphics.Color(0xFF047857),
                            lineHeight = 14.sp
                        )
                    }
                    if (selectedRole == WaliAccount.ROLE_PETUGAS_KESEHATAN) {
                        Text(
                            text = if (isEn) {
                                "Opens the Health Officer portal: create & manage treatment plans, record medical actions, view Monthly Health Reports, and browse students' Profile & Medical History only."
                            } else {
                                "Membuka portal Petugas Kesehatan: buat rencana berobat & tindakan medis, lihat Laporan Bulanan Kesehatan, serta buka daftar anak asuh khusus Profil & Riwayat Kesehatannya saja."
                            },
                            fontSize = 10.5.sp,
                            color = androidx.compose.ui.graphics.Color(0xFF0E7490),
                            lineHeight = 14.sp
                        )
                    }
                }

                // Pilihan Asrama Binaan
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isEn) "Asrama Assignment:" else "Tugas Asrama:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Asrama Putra", "Asrama Putri", "Umum").forEach { dorm ->
                            val label = if (isEn && dorm == "Umum") "General" else dorm
                            FilterChip(
                                selected = selectedDormitory == dorm,
                                onClick = { selectedDormitory = dorm },
                                label = { Text(label, fontSize = 11.sp) },
                                modifier = Modifier.height(30.dp)
                            )
                        }
                    }
                }

                // Nomor WhatsApp (Opsional)
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(if (isEn) "WhatsApp Number (Optional)" else "Nomor WhatsApp (Opsional)") },
                    placeholder = { Text(if (isEn) "Example: 08123456789" else "Contoh: 08123456789") },
                    leadingIcon = {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = WaliPrimary)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_wali_phone"),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                // Password Acak Otomatis
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isEn) "App Login Password:" else "Password Login Aplikasi:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(
                            onClick = { password = PasswordGenerator.generateRandomPassword() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Casino,
                                contentDescription = if (isEn) "Regenerate Random Password" else "Acak Ulang Password",
                                tint = WaliPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (isEn) "Auto-Generated Password" else "Password Acak Otomatis") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = WaliPrimary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) {
                                        if (isEn) "Hide" else "Sembunyikan"
                                    } else {
                                        if (isEn) "Show" else "Lihat"
                                    },
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_wali_password"),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isEn) "Cancel" else "Batal")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                errorMessage = if (isEn) "Wali Asuh name cannot be empty." else "Nama wali asuh tidak boleh kosong."
                            } else if (username.isBlank()) {
                                errorMessage = if (isEn) "Username cannot be empty." else "Username tidak boleh kosong."
                            } else if (password.isBlank()) {
                                errorMessage = if (isEn) "Password cannot be empty." else "Password tidak boleh kosong."
                            } else {
                                onConfirm(
                                    name.trim(),
                                    username.trim().lowercase(),
                                    selectedDormitory,
                                    phone.trim(),
                                    password.trim(),
                                    selectedRole
                                )
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("btn_save_wali_account")
                    ) {
                        Text(if (isEn) "Save & Create Card" else "Simpan & Buat Kartu")
                    }
                }
            }
        }
    }
}
