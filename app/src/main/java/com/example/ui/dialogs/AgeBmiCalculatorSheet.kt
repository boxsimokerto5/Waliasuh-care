package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.AgeCalculationResult
import com.example.util.BmiCalculationResult
import com.example.util.BmiCategory
import com.example.util.LocalFieldUtilitiesHelper
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgeBmiCalculatorSheet(
    isEn: Boolean = false,
    initialTab: Int = 0,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val accent = Color(0xFF047857)
    var activeTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    // Age tab state
    var dayText by remember { mutableStateOf("") }
    var monthText by remember { mutableStateOf("") }
    var yearText by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var ageResult by remember { mutableStateOf<AgeCalculationResult?>(null) }
    var ageError by remember { mutableStateOf<String?>(null) }

    // BMI tab state
    var weightText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var bmiResult by remember { mutableStateOf<BmiCalculationResult?>(null) }
    var bmiError by remember { mutableStateOf<String?>(null) }

    PdfToolScaffoldDialog(
        title = if (isEn) "Age & BMI Calculator" else "Hitung Umur & IMT Anak",
        subtitle = if (isEn) "Exact Age & Nutrition Check • Local Only" else "Umur Akurat & Status Gizi (IMT) • Offline",
        icon = Icons.Default.Calculate,
        palette = PopupHeaderPalettes.EmeraldGreen,
        sheetTestTag = "sheet_age_bmi_calc",
        closeTestTag = "btn_close_age_bmi_calc",
        closeContentDescription = if (isEn) "Close Calculator" else "Tutup Kalkulator",
        isBusy = false,
        onDismiss = onDismiss
    ) {
        item {
            PdfToolLocalOnlyBanner(
                isEn = isEn,
                accentColor = accent,
                bgColor = Color(0xFFECFDF5),
                borderColor = Color(0xFFA7F3D0),
                descriptionId = "Perhitungan umur & IMT dilakukan cepat secara offline di HP ini dan tidak mengubah data di database.",
                descriptionEn = "Age and BMI calculations run offline on your phone without modifying any database records.",
                testTag = "banner_age_bmi_local_only"
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                TabRow(selectedTabIndex = activeTab) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text(if (isEn) "Exact Age" else "Hitung Umur", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_calc_age")
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = { Text(if (isEn) "BMI / Growth" else "Cek IMT / Gizi", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_calc_bmi")
                    )
                }
            }
        }

        if (activeTab == 0) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEn) "Birth Date" else "Tanggal Lahir Anak",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier.heightIn(min = 48.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, accent)
                            ) {
                                Icon(Icons.Default.DateRange, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEn) "Calendar" else "Pilih Kalender", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = dayText,
                                onValueChange = { if (it.length <= 2) dayText = it.filter(Char::isDigit) },
                                singleLine = true,
                                label = { Text(if (isEn) "Day" else "Tgl") },
                                placeholder = { Text("17") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_age_day")
                            )
                            OutlinedTextField(
                                value = monthText,
                                onValueChange = { if (it.length <= 2) monthText = it.filter(Char::isDigit) },
                                singleLine = true,
                                label = { Text(if (isEn) "Month" else "Bulan") },
                                placeholder = { Text("08") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_age_month")
                            )
                            OutlinedTextField(
                                value = yearText,
                                onValueChange = { if (it.length <= 4) yearText = it.filter(Char::isDigit) },
                                singleLine = true,
                                label = { Text(if (isEn) "Year" else "Tahun") },
                                placeholder = { Text("2014") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("input_age_year")
                            )
                        }

                        ageError?.let { err ->
                            Text(err, color = Color(0xFFDC2626), fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                val d = dayText.toIntOrNull()
                                val m = monthText.toIntOrNull()
                                val y = yearText.toIntOrNull()
                                if (d == null || m == null || y == null) {
                                    ageError = if (isEn) "Enter valid day, month, and year." else "Isi tanggal, bulan, dan tahun lahir dengan benar."
                                    ageResult = null
                                } else {
                                    LocalFieldUtilitiesHelper.calculateExactAge(y, m, d)
                                        .onSuccess {
                                            ageResult = it
                                            ageError = null
                                        }
                                        .onFailure { err ->
                                            ageError = err.message
                                            ageResult = null
                                        }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("btn_calc_age_execute"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.Cake, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isEn) "Calculate Exact Age" else "Hitung Umur Sekarang", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            ageResult?.let { res ->
                item {
                    val summaryCopy = if (isEn) {
                        "Age: ${res.years} yrs ${res.months} mos ${res.days} days (${res.schoolStageSuggestionEn}) • ${res.totalDaysLived} days lived"
                    } else {
                        "Umur: ${res.years} tahun ${res.months} bulan ${res.days} hari (${res.schoolStageSuggestionId}) • Total ${res.totalDaysLived} hari"
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_age_result"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                        border = BorderStroke(1.dp, Color(0xFF6EE7B7))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${res.years} ${if (isEn) "Years" else "Tahun"}  ${res.months} ${if (isEn) "Months" else "Bulan"}  ${res.days} ${if (isEn) "Days" else "Hari"}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF065F46)
                            )
                            Text(
                                text = if (isEn) res.schoolStageSuggestionEn else res.schoolStageSuggestionId,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF047857)
                            )
                            Text(
                                text = if (isEn) {
                                    "Total days lived: ${res.totalDaysLived} • Next birthday in ${res.daysUntilNextBirthday} day(s)"
                                } else {
                                    "Total usia: ${res.totalDaysLived} hari • Ulang tahun berikutnya ${res.daysUntilNextBirthday} hari lagi"
                                },
                                fontSize = 12.sp,
                                color = Color(0xFF064E3B)
                            )
                            OutlinedButton(
                                onClick = {
                                    LocalFieldUtilitiesHelper.copyPlainTextToClipboard(context, "Age", summaryCopy)
                                    showMainThreadToast(context, if (isEn) "Copied!" else "Hasil umur disalin!")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, accent)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEn) "Copy Summary" else "Salin Ringkasan", color = accent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isEn) "Body Mass Index (BMI / IMT)" else "Cek Indeks Massa Tubuh (IMT)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { weightText = it.replace(',', '.') },
                                singleLine = true,
                                label = { Text(if (isEn) "Weight (kg)" else "Berat (kg)") },
                                placeholder = { Text("42.5") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_bmi_weight")
                            )
                            OutlinedTextField(
                                value = heightText,
                                onValueChange = { heightText = it.replace(',', '.') },
                                singleLine = true,
                                label = { Text(if (isEn) "Height (cm)" else "Tinggi (cm)") },
                                placeholder = { Text("148") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_bmi_height")
                            )
                        }

                        bmiError?.let { err ->
                            Text(err, color = Color(0xFFDC2626), fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                val w = weightText.toFloatOrNull()
                                val h = heightText.toFloatOrNull()
                                if (w == null || h == null) {
                                    bmiError = if (isEn) "Enter valid weight and height." else "Masukkan berat & tinggi badan dengan angka valid."
                                    bmiResult = null
                                } else {
                                    LocalFieldUtilitiesHelper.calculateBmi(w, h)
                                        .onSuccess {
                                            bmiResult = it
                                            bmiError = null
                                        }
                                        .onFailure { err ->
                                            bmiError = err.message
                                            bmiResult = null
                                        }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("btn_calc_bmi_execute"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.MonitorWeight, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isEn) "Calculate BMI" else "Hitung Status IMT", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            bmiResult?.let { res ->
                item {
                    val (cardBg, cardBorder, textColor) = when (res.category) {
                        BmiCategory.NORMAL -> Triple(Color(0xFFECFDF5), Color(0xFF6EE7B7), Color(0xFF065F46))
                        BmiCategory.UNDERWEIGHT -> Triple(Color(0xFFEFF6FF), Color(0xFF93C5FD), Color(0xFF1E3A8A))
                        BmiCategory.OVERWEIGHT -> Triple(Color(0xFFFFFBEB), Color(0xFFFCD34D), Color(0xFF92400E))
                        BmiCategory.OBESE -> Triple(Color(0xFFFEF2F2), Color(0xFFFCA5A5), Color(0xFF991B1B))
                    }
                    val bmiText = String.format(Locale.US, "%.1f", res.bmiValue)
                    val summaryCopy = if (isEn) {
                        "BMI: $bmiText (${res.categoryLabelEn}) • Weight $weightText kg, Height $heightText cm"
                    } else {
                        "IMT: $bmiText (${res.categoryLabelId}) • BB $weightText kg, TB $heightText cm"
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_bmi_result"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        border = BorderStroke(1.dp, cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "IMT: $bmiText — ${if (isEn) res.categoryLabelEn else res.categoryLabelId}",
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = textColor
                            )
                            Text(
                                text = if (isEn) res.guidanceEn else res.guidanceId,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = textColor
                            )
                            OutlinedButton(
                                onClick = {
                                    LocalFieldUtilitiesHelper.copyPlainTextToClipboard(context, "BMI", summaryCopy)
                                    showMainThreadToast(context, if (isEn) "Copied!" else "Hasil IMT disalin!")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, textColor)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = textColor, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEn) "Copy Result" else "Salin Hasil IMT", color = textColor, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = millis
                            }
                            dayText = cal.get(Calendar.DAY_OF_MONTH).toString()
                            monthText = (cal.get(Calendar.MONTH) + 1).toString()
                            yearText = cal.get(Calendar.YEAR).toString()
                            ageError = null
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (isEn) "Pick" else "Pilih")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
