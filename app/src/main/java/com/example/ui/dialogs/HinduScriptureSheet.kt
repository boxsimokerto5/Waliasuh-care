package com.example.ui.dialogs

import android.os.Build
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.BhagavadGitaChapterSpec
import com.example.data.model.HinduPujaPrayerSpec
import com.example.data.model.HinduSacredDaySpec
import com.example.data.model.HinduScriptureBookmark
import com.example.data.model.HinduScriptureCatalog
import com.example.data.model.HinduScriptureNote
import com.example.data.model.HinduSlokaItem
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import java.util.Locale

private enum class HinduScriptureTab {
    GITA,
    SARASAMUCCAYA,
    PUJA,
    HARI_SUCI
}

@Composable
fun HinduScriptureSheet(
    bookmarks: List<HinduScriptureBookmark>,
    notes: List<HinduScriptureNote>,
    initialEnglish: Boolean = false,
    useDialogWindow: Boolean = false,
    onToggleBookmark: (
        sectionKey: String,
        chapterNumber: Int,
        slokaNumber: Int,
        title: String,
        sanskritText: String,
        translationId: String,
        translationEn: String,
        onResult: (Boolean, String) -> Unit
    ) -> Unit,
    onDeleteBookmark: (HinduScriptureBookmark, (String) -> Unit) -> Unit,
    onSaveNote: (
        existingNote: HinduScriptureNote?,
        referenceLabel: String,
        title: String,
        content: String,
        categoryTag: String,
        onResult: (Boolean, String) -> Unit
    ) -> Unit,
    onDeleteNote: (HinduScriptureNote, (String) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val content = @Composable {
        HinduScriptureReaderContent(
            bookmarks = bookmarks,
            notes = notes,
            initialEnglish = initialEnglish,
            onToggleBookmark = onToggleBookmark,
            onDeleteBookmark = onDeleteBookmark,
            onSaveNote = onSaveNote,
            onDeleteNote = onDeleteNote,
            onDismiss = onDismiss
        )
    }

    if (useDialogWindow) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            ConfigureEdgeToEdgeDialogWindow(lightStatusBars = true)
            val safeInsets = rememberEdgeToEdgeDialogSafeInsets()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFFFBF2))
                    .windowInsetsPadding(safeInsets)
            ) {
                content()
            }
        }
    } else {
        BackHandler { onDismiss() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFFBF2))
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Bottom))
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HinduScriptureReaderContent(
    bookmarks: List<HinduScriptureBookmark>,
    notes: List<HinduScriptureNote>,
    initialEnglish: Boolean,
    onToggleBookmark: (
        sectionKey: String,
        chapterNumber: Int,
        slokaNumber: Int,
        title: String,
        sanskritText: String,
        translationId: String,
        translationEn: String,
        onResult: (Boolean, String) -> Unit
    ) -> Unit,
    onDeleteBookmark: (HinduScriptureBookmark, (String) -> Unit) -> Unit,
    onSaveNote: (
        existingNote: HinduScriptureNote?,
        referenceLabel: String,
        title: String,
        content: String,
        categoryTag: String,
        onResult: (Boolean, String) -> Unit
    ) -> Unit,
    onDeleteNote: (HinduScriptureNote, (String) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    var activeTab by remember { mutableStateOf(HinduScriptureTab.GITA) }
    var isEnglish by remember { mutableStateOf(initialEnglish) }
    var selectedGitaChapterIndex by remember { mutableIntStateOf(1) } // Bab 2 default (inti Bhagavad Gita)
    var searchQuery by remember { mutableStateOf("") }

    // Note Editor dialog state
    var showNoteEditor by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<HinduScriptureNote?>(null) }
    var notePrefillRef by remember { mutableStateOf("BG 2.47") }
    var noteTitleInput by remember { mutableStateOf("") }
    var noteContentInput by remember { mutableStateOf("") }
    var noteTagInput by remember { mutableStateOf("Dharma") }

    // TTS Engine for Sanskrit/ID/EN recitation
    var ttsReady by remember { mutableStateOf(false) }
    var speakingKey by remember { mutableStateOf<String?>(null) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
            }
        }
        ttsEngine = engine
        onDispose {
            runCatching {
                engine?.stop()
                engine?.shutdown()
            }
            ttsEngine = null
        }
    }

    fun speakText(key: String, text: String, englishVoice: Boolean) {
        val engine = ttsEngine
        if (!ttsReady || engine == null) {
            Toast.makeText(
                context,
                if (isEnglish) "Audio voice not ready yet" else "Suara pembaca belum siap",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (speakingKey == key) {
            runCatching { engine.stop() }
            speakingKey = null
            return
        }
        val locale = if (englishVoice) Locale.US else Locale("id", "ID")
        val langRes = engine.setLanguage(locale)
        if (langRes == TextToSpeech.LANG_MISSING_DATA || langRes == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.ENGLISH)
        }
        engine.setSpeechRate(0.92f)
        speakingKey = key
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, key)
        } else {
            @Suppress("DEPRECATION")
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null)
        }
    }

    val saffronDeep = Color(0xFF9A3412)
    val saffronMain = Color(0xFFB45309)
    val saffronBright = Color(0xFFD97706)
    val creamBg = if (isDark) Color(0xFF1C1917) else Color(0xFFFFFBF2)

    val gitaChapters = HinduScriptureCatalog.BHAGAVAD_GITA_CHAPTERS
    val activeChapterSpec: BhagavadGitaChapterSpec = gitaChapters[
        selectedGitaChapterIndex.coerceIn(0, gitaChapters.lastIndex)
    ]

    val isBookmarked: (String, Int, Int) -> Boolean = { secKey, ch, sl ->
        bookmarks.any { it.sectionKey == secKey && it.chapterNumber == ch && it.slokaNumber == sl }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(creamBg)
            .testTag("sheet_hindu_scripture")
    ) {
        // Warm Saffron & Gold Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF7C2D12), Color(0xFFB45309), Color(0xFFD97706))
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.5.dp, Color(0xFFFDE68A), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_menu_hindu_scripture),
                            contentDescription = if (isEnglish) "Hindu Scriptures" else "Pustaka Suci Hindu",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEnglish) "Sacred Hindu Library" else "Pustaka Suci Hindu",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isEnglish) {
                                "Bhagavad Gita • Sarasamuccaya • Tri Sandhya"
                            } else {
                                "Bhagavad Gita (18 Bab) • Sarasamuccaya • Tri Sandhya"
                            },
                            fontSize = 10.5.sp,
                            color = Color(0xFFFEF3C7),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { isEnglish = !isEnglish },
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .testTag("btn_hindu_scripture_lang")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isEnglish) "EN" else "ID",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_close_hindu_scripture")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = if (isEnglish) "Close" else "Tutup",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = if (isEnglish) {
                            "Search sloka, Tri Sandhya, karma, dharma..."
                        } else {
                            "Cari sloka, Tri Sandhya, dharma, guru..."
                        },
                        fontSize = 12.sp,
                        color = Color(0xFF78350F).copy(alpha = 0.7f)
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = saffronMain, modifier = Modifier.size(18.dp))
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = saffronMain, modifier = Modifier.size(16.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White.copy(alpha = 0.94f),
                    focusedBorderColor = Color(0xFFFDE68A),
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = Color(0xFF1C1917),
                    unfocusedTextColor = Color(0xFF1C1917)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_search_hindu_scripture")
            )
        }

        // Main Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            val q = searchQuery.trim().lowercase()
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .testTag("list_hindu_scripture"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (activeTab) {
                    HinduScriptureTab.GITA -> {
                        // Chapter horizontal switcher
                        item(key = "gita_chapter_strip") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isEnglish) "Bhagavad Gītā • 18 Chapters" else "Bhagavad Gītā • 18 Bab Inti",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = saffronDeep
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        IconButton(
                                            onClick = { if (selectedGitaChapterIndex > 0) selectedGitaChapterIndex-- },
                                            enabled = selectedGitaChapterIndex > 0,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Prev Chapter", tint = saffronMain)
                                        }
                                        IconButton(
                                            onClick = { if (selectedGitaChapterIndex < gitaChapters.lastIndex) selectedGitaChapterIndex++ },
                                            enabled = selectedGitaChapterIndex < gitaChapters.lastIndex,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Next Chapter", tint = saffronMain)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    gitaChapters.forEachIndexed { idx, ch ->
                                        val isPicked = idx == selectedGitaChapterIndex && q.isBlank()
                                        FilterChip(
                                            selected = isPicked,
                                            onClick = {
                                                searchQuery = ""
                                                selectedGitaChapterIndex = idx
                                            },
                                            label = {
                                                Text(
                                                    text = "Bab ${ch.chapter}",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = saffronMain,
                                                selectedLabelColor = Color.White
                                            ),
                                            modifier = Modifier.testTag("chip_gita_bab_${ch.chapter}")
                                        )
                                    }
                                }
                            }
                        }

                        if (q.isBlank()) {
                            item(key = "gita_chapter_header") {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                                    border = BorderStroke(1.dp, Color(0xFFFCD34D))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = activeChapterSpec.sanskritTitle,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = saffronDeep
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = saffronMain
                                            ) {
                                                Text(
                                                    text = "${activeChapterSpec.totalVersesInCanon} Sloka",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (isEnglish) activeChapterSpec.titleEn else activeChapterSpec.titleId,
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF451A03)
                                        )
                                        Text(
                                            text = if (isEnglish) activeChapterSpec.summaryEn else activeChapterSpec.summaryId,
                                            fontSize = 12.5.sp,
                                            lineHeight = 18.sp,
                                            color = Color(0xFF78350F)
                                        )
                                    }
                                }
                            }

                            items(activeChapterSpec.slokas, key = { "gita_${it.chapter}_${it.slokaNumber}" }) { sloka ->
                                HinduSlokaCard(
                                    sloka = sloka,
                                    isEnglish = isEnglish,
                                    isBookmarked = isBookmarked("GITA", sloka.chapter, sloka.slokaNumber),
                                    isSpeaking = speakingKey == sloka.label,
                                    onSpeak = {
                                        val speechText = if (isEnglish) sloka.translationEn else sloka.translationId
                                        speakText(sloka.label, "${sloka.label}. $speechText", isEnglish)
                                    },
                                    onCopy = {
                                        val body = "${sloka.label}\n${sloka.sanskritTranslit}\n\n${if (isEnglish) sloka.translationEn else sloka.translationId}"
                                        clipboard.setText(AnnotatedString(body))
                                        Toast.makeText(
                                            context,
                                            if (isEnglish) "Sloka copied" else "Sloka disalin",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onBookmark = {
                                        onToggleBookmark(
                                            "GITA",
                                            sloka.chapter,
                                            sloka.slokaNumber,
                                            sloka.label,
                                            sloka.sanskritTranslit,
                                            sloka.translationId,
                                            sloka.translationEn
                                        ) { _, msg ->
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onAddNote = {
                                        editingNote = null
                                        notePrefillRef = sloka.label
                                        noteTitleInput = if (isEnglish) "Reflection ${sloka.label}" else "Renungan ${sloka.label}"
                                        noteContentInput = if (isEnglish) sloka.studentReflectionEn else sloka.studentReflectionId
                                        noteTagInput = "Bhagavad Gita"
                                        showNoteEditor = true
                                    }
                                )
                            }
                        } else {
                            val matchingSlokas = (gitaChapters.flatMap { it.slokas } + HinduScriptureCatalog.SARASAMUCCAYA_SLOKAS)
                                .filter {
                                    it.label.lowercase().contains(q) ||
                                        it.sanskritTranslit.lowercase().contains(q) ||
                                        it.translationId.lowercase().contains(q) ||
                                        it.translationEn.lowercase().contains(q) ||
                                        it.studentReflectionId.lowercase().contains(q)
                                }
                            if (matchingSlokas.isEmpty()) {
                                item(key = "search_empty") {
                                    HinduEmptyCard(
                                        icon = Icons.Rounded.Search,
                                        title = if (isEnglish) "No matching sloka found" else "Tidak ada sloka yang cocok",
                                        subtitle = if (isEnglish) "Try keywords like karma, dharma, guru, peace, or Tri Sandhya." else "Coba kata kunci lain seperti dharma, karma, guru, satya, atau Tri Sandhya."
                                    )
                                }
                            } else {
                                items(matchingSlokas, key = { "search_${it.sourceKey}_${it.chapter}_${it.slokaNumber}" }) { sloka ->
                                    HinduSlokaCard(
                                        sloka = sloka,
                                        isEnglish = isEnglish,
                                        isBookmarked = isBookmarked(sloka.sourceKey, sloka.chapter, sloka.slokaNumber),
                                        isSpeaking = speakingKey == sloka.label,
                                        onSpeak = {
                                            speakText(sloka.label, "${sloka.label}. ${if (isEnglish) sloka.translationEn else sloka.translationId}", isEnglish)
                                        },
                                        onCopy = {
                                            val body = "${sloka.label}\n${sloka.sanskritTranslit}\n\n${if (isEnglish) sloka.translationEn else sloka.translationId}"
                                            clipboard.setText(AnnotatedString(body))
                                            Toast.makeText(context, if (isEnglish) "Sloka copied" else "Sloka disalin", Toast.LENGTH_SHORT).show()
                                        },
                                        onBookmark = {
                                            onToggleBookmark(
                                                sloka.sourceKey,
                                                sloka.chapter,
                                                sloka.slokaNumber,
                                                sloka.label,
                                                sloka.sanskritTranslit,
                                                sloka.translationId,
                                                sloka.translationEn
                                            ) { _, msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
                                        },
                                        onAddNote = {
                                            editingNote = null
                                            notePrefillRef = sloka.label
                                            noteTitleInput = sloka.label
                                            noteContentInput = if (isEnglish) sloka.studentReflectionEn else sloka.studentReflectionId
                                            noteTagInput = "Dharma"
                                            showNoteEditor = true
                                        }
                                    )
                                }
                            }
                        }
                    }

                    HinduScriptureTab.SARASAMUCCAYA -> {
                        item(key = "sarasamuccaya_hdr") {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEDD5)),
                                border = BorderStroke(1.dp, Color(0xFFFDBA74))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (isEnglish) "Sārasamuccaya — Nusantara Hindu Ethics" else "Sārasamuccaya — Etika & Budi Pekerti Hindu Nusantara",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF7C2D12)
                                    )
                                    Text(
                                        text = if (isEnglish) {
                                            "Classical Kawi-Sanskrit teachings on Tri Kaya Parisudha, truthfulness, gratitude for human birth, and respect for parents & teachers."
                                        } else {
                                            "Ajaran luhur Jawa Kuno & Sanskerta tentang Tri Kaya Parisudha, kejujuran (Satya), berbakti pada Catur Guru, dan cinta kasih."
                                        },
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = Color(0xFF9A3412)
                                    )
                                }
                            }
                        }

                        val saraList = HinduScriptureCatalog.SARASAMUCCAYA_SLOKAS.filter {
                            q.isBlank() || it.label.lowercase().contains(q) ||
                                it.translationId.lowercase().contains(q) ||
                                it.translationEn.lowercase().contains(q)
                        }
                        items(saraList, key = { "sara_${it.slokaNumber}" }) { sloka ->
                            HinduSlokaCard(
                                sloka = sloka,
                                isEnglish = isEnglish,
                                isBookmarked = isBookmarked("SARASAMUCCAYA", sloka.chapter, sloka.slokaNumber),
                                isSpeaking = speakingKey == sloka.label,
                                onSpeak = {
                                    speakText(sloka.label, "${sloka.label}. ${if (isEnglish) sloka.translationEn else sloka.translationId}", isEnglish)
                                },
                                onCopy = {
                                    val body = "${sloka.label}\n${sloka.sanskritTranslit}\n\n${if (isEnglish) sloka.translationEn else sloka.translationId}"
                                    clipboard.setText(AnnotatedString(body))
                                    Toast.makeText(context, if (isEnglish) "Sloka copied" else "Sloka disalin", Toast.LENGTH_SHORT).show()
                                },
                                onBookmark = {
                                    onToggleBookmark(
                                        "SARASAMUCCAYA",
                                        sloka.chapter,
                                        sloka.slokaNumber,
                                        sloka.label,
                                        sloka.sanskritTranslit,
                                        sloka.translationId,
                                        sloka.translationEn
                                    ) { _, msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
                                },
                                onAddNote = {
                                    editingNote = null
                                    notePrefillRef = sloka.label
                                    noteTitleInput = sloka.label
                                    noteContentInput = if (isEnglish) sloka.studentReflectionEn else sloka.studentReflectionId
                                    noteTagInput = "Sarasamuccaya"
                                    showNoteEditor = true
                                }
                            )
                        }
                    }

                    HinduScriptureTab.PUJA -> {
                        val prayers = HinduScriptureCatalog.PUJA_PRAYERS.filter { spec ->
                            q.isBlank() || spec.titleId.lowercase().contains(q) ||
                                spec.titleEn.lowercase().contains(q) ||
                                spec.mantras.any {
                                    it.mantraText.lowercase().contains(q) ||
                                        it.meaningId.lowercase().contains(q) ||
                                        it.subTitleId.lowercase().contains(q)
                                }
                        }
                        items(prayers, key = { "puja_${it.id}" }) { prayer ->
                            HinduPujaPrayerCard(
                                spec = prayer,
                                isEnglish = isEnglish,
                                speakingKey = speakingKey,
                                onSpeakVerse = { key, text -> speakText(key, text, isEnglish) },
                                onCopyPrayer = {
                                    val full = buildString {
                                        appendLine(if (isEnglish) prayer.titleEn else prayer.titleId)
                                        appendLine()
                                        prayer.mantras.forEach { m ->
                                            appendLine("${m.stepNumber}. ${if (isEnglish) m.subTitleEn else m.subTitleId}")
                                            appendLine(m.mantraText)
                                            appendLine(if (isEnglish) m.meaningEn else m.meaningId)
                                            appendLine()
                                        }
                                    }
                                    clipboard.setText(AnnotatedString(full))
                                    Toast.makeText(
                                        context,
                                        if (isEnglish) "Puja copied" else "Teks Puja disalin",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }
                    }

                    HinduScriptureTab.HARI_SUCI -> {
                        item(key = "sacred_days_hdr") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isEnglish) "Sacred Days & Tri Hita Karana" else "Hari Suci & Nilai Hidup Hindu",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = saffronDeep
                                )
                                TextButton(
                                    onClick = {
                                        editingNote = null
                                        notePrefillRef = "Refleksi Dharma"
                                        noteTitleInput = ""
                                        noteContentInput = ""
                                        noteTagInput = "Dharma"
                                        showNoteEditor = true
                                    },
                                    modifier = Modifier.testTag("btn_add_hindu_note")
                                ) {
                                    Icon(Icons.Rounded.EditNote, contentDescription = null, tint = saffronMain, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isEnglish) "+ Note" else "+ Catatan",
                                        fontWeight = FontWeight.Bold,
                                        color = saffronMain
                                    )
                                }
                            }
                        }

                        items(HinduScriptureCatalog.SACRED_DAYS_AND_VALUES, key = { "day_${it.id}" }) { day ->
                            HinduSacredDayCard(day = day, isEnglish = isEnglish)
                        }

                        item(key = "bookmarks_hdr") {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isEnglish) "Saved Sloka Bookmarks (${bookmarks.size})" else "Bookmark Sloka Tersimpan (${bookmarks.size})",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = saffronDeep
                            )
                        }

                        if (bookmarks.isEmpty()) {
                            item(key = "bookmarks_empty") {
                                HinduEmptyCard(
                                    icon = Icons.Rounded.BookmarkBorder,
                                    title = if (isEnglish) "No Bookmarks Yet" else "Belum Ada Bookmark",
                                    subtitle = if (isEnglish) "Tap the bookmark icon on any sloka to save it here." else "Ketuk ikon bookmark pada sloka mana saja untuk menyimpannya di sini."
                                )
                            }
                        } else {
                            items(bookmarks, key = { "bm_${it.id}" }) { bm ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, Color(0xFFFCD34D))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(bm.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = saffronDeep)
                                            IconButton(
                                                onClick = {
                                                    onDeleteBookmark(bm) { msg ->
                                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete bookmark", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        if (bm.sanskritText.isNotBlank()) {
                                            Text(bm.sanskritText, fontSize = 12.sp, fontStyle = FontStyle.Italic, color = Color(0xFF78350F))
                                        }
                                        Text(
                                            text = if (isEnglish) bm.translationEn else bm.translationId,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "notes_hdr") {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isEnglish) "Personal Dharma Notes (${notes.size})" else "Catatan Refleksi Pribadi (${notes.size})",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = saffronDeep
                            )
                        }

                        if (notes.isEmpty()) {
                            item(key = "notes_empty") {
                                HinduEmptyCard(
                                    icon = Icons.Rounded.Description,
                                    title = if (isEnglish) "No Notes Yet" else "Belum Ada Catatan",
                                    subtitle = if (isEnglish) "Add your reflections from slokas or Puja sessions." else "Catat renungan sloka atau catatan pembelajaran siswa di sini."
                                )
                            }
                        } else {
                            items(notes, key = { "note_${it.id}" }) { note ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, Color(0xFFFDBA74))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(note.title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = "${note.referenceLabel} • ${note.categoryTag}",
                                                    fontSize = 10.5.sp,
                                                    color = saffronMain,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        editingNote = note
                                                        notePrefillRef = note.referenceLabel
                                                        noteTitleInput = note.title
                                                        noteContentInput = note.content
                                                        noteTagInput = note.categoryTag
                                                        showNoteEditor = true
                                                    },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(Icons.Rounded.EditNote, contentDescription = "Edit note", tint = saffronMain, modifier = Modifier.size(19.dp))
                                                }
                                                IconButton(
                                                    onClick = {
                                                        onDeleteNote(note) { msg ->
                                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                        }
                                                    },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                        Text(note.content, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom 4-Tab Bar
        Surface(
            tonalElevation = 4.dp,
            shadowElevation = 6.dp,
            color = if (isDark) Color(0xFF292524) else Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HinduScriptureBottomItem(
                    label = if (isEnglish) "Gita (18)" else "B. Gita",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    selected = activeTab == HinduScriptureTab.GITA,
                    onClick = { activeTab = HinduScriptureTab.GITA },
                    testTag = "tab_hindu_gita",
                    modifier = Modifier.weight(1f)
                )
                HinduScriptureBottomItem(
                    label = "Sārasamuccaya",
                    icon = Icons.Rounded.AutoAwesome,
                    selected = activeTab == HinduScriptureTab.SARASAMUCCAYA,
                    onClick = { activeTab = HinduScriptureTab.SARASAMUCCAYA },
                    testTag = "tab_hindu_sarasamuccaya",
                    modifier = Modifier.weight(1f)
                )
                HinduScriptureBottomItem(
                    label = if (isEnglish) "Puja & Prayers" else "Puja & Doa",
                    icon = Icons.Default.SelfImprovement,
                    selected = activeTab == HinduScriptureTab.PUJA,
                    onClick = { activeTab = HinduScriptureTab.PUJA },
                    testTag = "tab_hindu_puja",
                    modifier = Modifier.weight(1f)
                )
                HinduScriptureBottomItem(
                    label = if (isEnglish) "Sacred & Notes" else "Hari Suci",
                    icon = Icons.Rounded.Event,
                    selected = activeTab == HinduScriptureTab.HARI_SUCI,
                    onClick = { activeTab = HinduScriptureTab.HARI_SUCI },
                    testTag = "tab_hindu_sacred",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showNoteEditor) {
        AlertDialog(
            onDismissRequest = { showNoteEditor = false },
            title = {
                Text(
                    text = if (editingNote != null) {
                        if (isEnglish) "Edit Reflection Note" else "Edit Catatan Refleksi"
                    } else {
                        if (isEnglish) "New Dharma Reflection" else "Catatan Refleksi Dharma"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = notePrefillRef,
                        onValueChange = { notePrefillRef = it },
                        label = { Text(if (isEnglish) "Reference" else "Referensi Sloka") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteTitleInput,
                        onValueChange = { noteTitleInput = it },
                        label = { Text(if (isEnglish) "Title" else "Judul Catatan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteContentInput,
                        onValueChange = { noteContentInput = it },
                        label = { Text(if (isEnglish) "Reflection / Insight" else "Isi Renungan / Pelajaran") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveNote(
                            editingNote,
                            notePrefillRef,
                            noteTitleInput,
                            noteContentInput,
                            noteTagInput
                        ) { ok, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (ok) showNoteEditor = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = saffronMain),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (isEnglish) "Save" else "Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteEditor = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(if (isEnglish) "Cancel" else "Batal")
                }
            }
        )
    }
}

@Composable
private fun HinduScriptureBottomItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val activeColor = Color(0xFFB45309)
    val inactiveColor = Color(0xFF78716C)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .heightIn(min = 48.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) activeColor else inactiveColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (selected) activeColor else inactiveColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HinduSlokaCard(
    sloka: HinduSlokaItem,
    isEnglish: Boolean,
    isBookmarked: Boolean,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
    onCopy: () -> Unit,
    onBookmark: () -> Unit,
    onAddNote: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_hindu_sloka_${sloka.sourceKey}_${sloka.chapter}_${sloka.slokaNumber}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFEF3C7)
                ) {
                    Text(
                        text = sloka.label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF9A3412),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSpeak, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = if (isEnglish) "Listen" else "Dengarkan",
                            tint = if (isSpeaking) Color(0xFFDC2626) else Color(0xFFB45309),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onBookmark, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isEnglish) "Bookmark" else "Simpan Bookmark",
                            tint = if (isBookmarked) Color(0xFFD97706) else Color(0xFF78716C),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onCopy, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = if (isEnglish) "Copy" else "Salin",
                            tint = Color(0xFF78716C),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onAddNote, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = if (isEnglish) "Add Note" else "Tambah Catatan",
                            tint = Color(0xFF0F766E),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFFFBEB),
                border = BorderStroke(1.dp, Color(0xFFFDE68A).copy(alpha = 0.8f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = sloka.sanskritTranslit,
                        fontSize = 13.5.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        fontStyle = FontStyle.Italic,
                        color = Color(0xFF7C2D12),
                        lineHeight = 20.sp
                    )
                    if (sloka.pronunciationHint.isNotBlank()) {
                        Text(
                            text = (if (isEnglish) "Read: " else "Pelafalan: ") + sloka.pronunciationHint,
                            fontSize = 11.sp,
                            color = Color(0xFF9A3412).copy(alpha = 0.8f),
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            Text(
                text = if (isEnglish) sloka.translationEn else sloka.translationId,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF0FDF4),
                border = BorderStroke(1.dp, Color(0xFFBBF7D0))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Spa,
                        contentDescription = null,
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                    )
                    Text(
                        text = if (isEnglish) sloka.studentReflectionEn else sloka.studentReflectionId,
                        fontSize = 11.5.sp,
                        lineHeight = 16.5.sp,
                        color = Color(0xFF166534),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun HinduPujaPrayerCard(
    spec: HinduPujaPrayerSpec,
    isEnglish: Boolean,
    speakingKey: String?,
    onSpeakVerse: (key: String, text: String) -> Unit,
    onCopyPrayer: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFFDBA74)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_hindu_puja_${spec.id}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEnglish) spec.titleEn else spec.titleId,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF7C2D12)
                    )
                    Text(
                        text = if (isEnglish) spec.timeHintEn else spec.timeHintId,
                        fontSize = 11.sp,
                        color = Color(0xFFB45309)
                    )
                }
                OutlinedButton(
                    onClick = onCopyPrayer,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 40.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isEnglish) "Copy" else "Salin", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            HorizontalDivider(color = Color(0xFFFDE68A))

            spec.mantras.forEach { verse ->
                val verseKey = "${spec.id}_${verse.stepNumber}"
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFFBEB),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(11.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEnglish) verse.subTitleEn else verse.subTitleId,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF9A3412),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    val spoken = "${verse.mantraText}. ${if (isEnglish) verse.meaningEn else verse.meaningId}"
                                    onSpeakVerse(verseKey, spoken)
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (speakingKey == verseKey) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = if (isEnglish) "Play audio" else "Putar suara mantra",
                                    tint = if (speakingKey == verseKey) Color(0xFFDC2626) else Color(0xFFB45309),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Text(
                            text = verse.mantraText,
                            fontSize = 13.5.sp,
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF451A03),
                            lineHeight = 20.sp
                        )
                        Text(
                            text = if (isEnglish) verse.meaningEn else verse.meaningId,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 17.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HinduSacredDayCard(
    day: HinduSacredDaySpec,
    isEnglish: Boolean
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFFDE68A))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEnglish) day.titleEn else day.titleId,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9A3412)
                )
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEF3C7)) {
                    Text(
                        text = if (isEnglish) day.cycleEn else day.cycleId,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = if (isEnglish) day.essenceEn else day.essenceId,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HinduEmptyCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(28.dp))
            Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
