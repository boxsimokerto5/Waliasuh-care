package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChildStudent
import com.example.data.model.TabunganHelper
import com.example.data.model.TabunganTransaction
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTabunganGuestStudentSheet(
    allStudents: List<ChildStudent>,
    claimedStudents: List<ChildStudent>,
    guestStudents: List<ChildStudent>,
    onAddGuestStudent: (ChildStudent) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val isEn = s.isEnglish
    var searchQuery by remember { mutableStateOf("") }

    val availableStudents = remember(allStudents, claimedStudents, guestStudents) {
        allStudents
            .filter { st ->
                !TabunganHelper.isStudentInList(st, claimedStudents) &&
                    !TabunganHelper.isStudentInList(st, guestStudents)
            }
            .distinctBy { TabunganHelper.studentIdentityKey(it) }
            .sortedBy { it.name.lowercase() }
    }

    val filteredStudents = remember(availableStudents, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            availableStudents
        } else {
            availableStudents.filter { st ->
                st.name.lowercase().contains(q) ||
                    st.classGrade.lowercase().contains(q) ||
                    st.dormitory.lowercase().contains(q) ||
                    st.nis.lowercase().contains(q) ||
                    st.assignedWaliName.lowercase().contains(q)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PopupGradientHeader(
                title = if (isEn) "Add Cross-Caregiver Saver" else "Tambah Penabung Anak Asuh Lain",
                subtitle = if (isEn) {
                    "Allow students from other caregivers to save with you"
                } else {
                    "Tambah anak asuh dari Wali Asuh lain yang menabung ke Anda"
                },
                icon = Icons.Default.PersonAdd,
                palette = PopupHeaderPalettes.EmeraldGreen,
                onDismiss = onDismiss,
                closeContentDescription = s.nav.close,
                closeTestTag = "btn_close_add_guest_tabungan"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 14.dp)
                    .padding(top = 10.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE0F2FE),
                    border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFF0369A1),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isEn) {
                                "This does not transfer official foster assignment. You can remove them anytime using the trash icon once their savings balance is Rp 0."
                            } else {
                                "Status binaan asli anak tetap di Wali Asuhnya. Siswa titipan ini bisa langsung proses tabungan & dapat dihapus lewat ikon tempat sampah jika sudah tidak menabung."
                            },
                            fontSize = 11.5.sp,
                            lineHeight = 15.5.sp,
                            color = Color(0xFF0C4A6E)
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isEn) {
                                "Search name, class, dorm, or caregiver..."
                            } else {
                                "Cari nama anak, kelas, asrama, atau wali..."
                            },
                            fontSize = 12.5.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_search_guest_tabungan_student")
                )

                Text(
                    text = if (isEn) {
                        "${filteredStudents.size} school students available"
                    } else {
                        "${filteredStudents.size} siswa tersedia untuk ditambahkan"
                    },
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (filteredStudents.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("empty_add_guest_tabungan"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = null,
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = if (availableStudents.isEmpty()) {
                                    if (isEn) {
                                        "All students in this school are already in your savings list."
                                    } else {
                                        "Semua anak asuh di sekolah ini sudah masuk dalam daftar tabungan Anda."
                                    }
                                } else {
                                    if (isEn) "No matching student found." else "Nama siswa tidak ditemukan."
                                },
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 440.dp)
                            .testTag("list_add_guest_tabungan_students"),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredStudents, key = { "guest_pick_${it.id}_${it.nis}" }) { student ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onAddGuestStudent(student)
                                    }
                                    .testTag("card_add_guest_tabungan_student_${student.id}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = student.name,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${student.classGrade.ifBlank { "-" }} • ${student.dormitory.ifBlank { "-" }}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (student.assignedWaliName.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(0xFFEDE9FE)
                                            ) {
                                                Text(
                                                    text = if (isEn) {
                                                        "Wali: ${student.assignedWaliName}"
                                                    } else {
                                                        "Pembina: ${student.assignedWaliName}"
                                                    },
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF5B21B6),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF047857),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onAddGuestStudent(student) }
                                            .testTag("btn_add_guest_tabungan_student_${student.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (isEn) "Add" else "Tambah",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RemoveTabunganGuestStudentDialog(
    student: ChildStudent,
    transactions: List<TabunganTransaction>,
    onConfirmRemove: (ChildStudent) -> Unit,
    onOpenWithdrawToZero: (ChildStudent) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val isEn = s.isEnglish
    val summary = remember(student.id, student.nis, transactions) {
        TabunganHelper.computeSummaryForStudent(transactions, student)
    }
    val hasRemainingBalance = summary.balance > 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (hasRemainingBalance) Color(0xFFFEF3C7) else Color(0xFFFEE2E2)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (hasRemainingBalance) Icons.Default.WarningAmber else Icons.Outlined.Delete,
                    contentDescription = null,
                    tint = if (hasRemainingBalance) Color(0xFFB45309) else Color(0xFFDC2626),
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        title = {
            Text(
                text = if (hasRemainingBalance) {
                    if (isEn) "Balance Still Remains" else "Saldo Tabungan Masih Tersisa"
                } else {
                    if (isEn) "Remove Guest Saver?" else "Hapus Siswa dari Tabungan?"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = if (hasRemainingBalance) {
                    if (isEn) {
                        "${student.name} still has a balance of ${TabunganHelper.formatRupiah(summary.balance)}. Record an expense/withdrawal until Rp 0 first before removing this student."
                    } else {
                        "${student.name} masih memiliki saldo titipan sebesar ${TabunganHelper.formatRupiah(summary.balance)}. Catat pengeluaran atau serahkan sisa uangnya hingga Rp 0 terlebih dahulu sebelum menghapus siswa ini."
                    }
                } else {
                    if (isEn) {
                        "Remove ${student.name} from your savings participant list? Their official school profile and past records remain safe."
                    } else {
                        "Keluarkan ${student.name} dari daftar peserta tabungan titipan Anda karena sudah tidak menabung? Data anak asuh aslinya di sekolah dan riwayat lama tetap aman."
                    }
                },
                fontSize = 13.5.sp,
                lineHeight = 19.sp
            )
        },
        confirmButton = {
            if (hasRemainingBalance) {
                Button(
                    onClick = {
                        onDismiss()
                        onOpenWithdrawToZero(student)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB45309),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("btn_guest_withdraw_before_remove")
                ) {
                    Text(if (isEn) "Withdraw Balance (-)" else "Ambil / Nolkan Saldo (-)")
                }
            } else {
                Button(
                    onClick = { onConfirmRemove(student) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("btn_confirm_remove_guest_student")
                ) {
                    Text(if (isEn) "Remove" else "Hapus")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_guest_cancel_remove")
            ) {
                Text(if (hasRemainingBalance) (if (isEn) "Close" else "Tutup") else (if (isEn) "Cancel" else "Batal"))
            }
        }
    )
}
