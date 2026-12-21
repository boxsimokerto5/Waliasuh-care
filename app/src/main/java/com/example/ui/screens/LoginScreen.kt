package com.example.ui.screens

import android.app.Activity
import android.view.autofill.AutofillManager
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.AutofillNode
import androidx.compose.ui.autofill.AutofillType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalAutofill
import androidx.compose.ui.platform.LocalAutofillTree
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.HealthViewModel
import com.example.ui.LoginResult
import com.example.ui.dialogs.SchoolRegistrationDialog
import com.example.ui.theme.WaliPrimary
import com.example.util.SavedLoginAccount
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.LocalAppStrings

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun LoginScreen(
    viewModel: HealthViewModel,
    onLoginSuccessAdmin: () -> Unit,
    onLoginSuccessWali: (waliName: String) -> Unit,
    onLoginSuccessSuperAdmin: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isEn = LocalAppStrings.current.isEnglish
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val waliAccounts by viewModel.waliAccounts.collectAsStateWithLifecycle()
    val savedAccounts by viewModel.savedLoginAccounts.collectAsStateWithLifecycle()

    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f

    if (!view.isInEditMode) {
        DisposableEffect(view) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            val prevLightStatus = controller?.isAppearanceLightStatusBars
            controller?.isAppearanceLightStatusBars = false
            onDispose {
                if (prevLightStatus != null) {
                    controller.isAppearanceLightStatusBars = prevLightStatus
                }
            }
        }
    }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var showRegistrationDialog by remember { mutableStateOf(false) }
    var didInitialPrefill by remember { mutableStateOf(false) }
    var showAllSavedAccounts by remember { mutableStateOf(false) }

    LaunchedEffect(savedAccounts) {
        if (!didInitialPrefill && savedAccounts.isNotEmpty()) {
            if (username.isBlank() && password.isBlank()) {
                val latest = savedAccounts.first()
                username = latest.username
                password = latest.password
                rememberMe = true
            }
            didInitialPrefill = true
        }
    }

    val autofill = LocalAutofill.current
    val autofillTree = LocalAutofillTree.current
    val usernameAutofillNode = remember {
        AutofillNode(
            autofillTypes = listOf(AutofillType.Username),
            onFill = { filled ->
                username = filled
                errorMessage = null
            }
        )
    }
    val passwordAutofillNode = remember {
        AutofillNode(
            autofillTypes = listOf(AutofillType.Password),
            onFill = { filled ->
                password = filled
                errorMessage = null
            }
        )
    }
    DisposableEffect(usernameAutofillNode, passwordAutofillNode) {
        runCatching {
            autofillTree += usernameAutofillNode
            autofillTree += passwordAutofillNode
        }
        onDispose { }
    }

    val pageBg = if (isLight) Color(0xFFF3FAF8) else MaterialTheme.colorScheme.background
    val heroBrush = if (isLight) {
        Brush.verticalGradient(
            listOf(Color(0xFF064E78), Color(0xFF0A6C82), Color(0xFF0F766E))
        )
    } else {
        Brush.verticalGradient(
            listOf(Color(0xFF042B47), Color(0xFF064B5E), Color(0xFF0B534D))
        )
    }
    val cardBg = if (isLight) Color.White else MaterialTheme.colorScheme.surface
    val cardBorderColor = if (isLight) Color(0xFFBDE8E2) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val accentPrimary = if (isLight) Color(0xFF0A6C82) else WaliPrimary

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = pageBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            // Soft Atmospheric Ocean-Emerald Header Hero
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                    .background(heroBrush)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Soft ambient glow orbs
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-30).dp, y = (-20).dp)
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFF5EEAD4).copy(alpha = 0.22f), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 24.dp, y = 24.dp)
                        .size(160.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFFDE68A).copy(alpha = 0.18f), Color.Transparent)
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = Color(0xFF99F6E4),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isEn) "Care Portal" else "Portal Asuh",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                val nextLang = if (appLanguage == AppLanguage.ENGLISH) {
                                    AppLanguage.INDONESIAN
                                } else {
                                    AppLanguage.ENGLISH
                                }
                                viewModel.setAppLanguage(nextLang)
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("btn_login_toggle_language")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = if (isEn) "Switch Language" else "Ganti Bahasa",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (appLanguage == AppLanguage.ENGLISH) "EN • English" else "ID • Indonesia",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Luminous Crest
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 8.dp,
                        border = BorderStroke(2.5.dp, Color(0xFFCCFBF1).copy(alpha = 0.95f)),
                        modifier = Modifier.size(90.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_sr_care),
                            contentDescription = if (isEn) "Wali Asuh Care Logo" else "Logo Wali Asuh Care",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                                .clip(CircleShape)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Wali Asuh Care",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 0.3.sp
                        )
                        Text(
                            text = if (isEn) {
                                "Integrated School & Asrama Care Platform"
                            } else {
                                "Platform Kesehatan, Ibadah & Asrama Terpadu"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFCCFBF1),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isEn) {
                                "Referral & Student Health Monitoring System"
                            } else {
                                "Sistem Rujukan & Pemantauan Anak Asuh"
                            },
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.80f),
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Form & Action Cards Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Login Card Form Bernuansa Lembut
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cardBorderColor, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = cardBg),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isLight) Color(0xFFE6FFFA) else accentPrimary.copy(alpha = 0.16f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = accentPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "Sign In to Account" else "Masuk ke Akun",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isEn) {
                                        "Wali Asuh • Admin • Parent Portal"
                                    } else {
                                        "Wali Asuh • Admin • Portal Orang Tua"
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = accentPrimary
                                )
                            }
                        }

                        Text(
                            text = if (isEn) {
                                "Please enter the username and password provided by the Administrator."
                            } else {
                                "Silakan masukkan username dan password yang diberikan oleh Administrator."
                            },
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )

                        // Pilihan Akun Tersimpan di Perangkat
                        if (savedAccounts.isNotEmpty()) {
                            SavedAccountsQuickPicker(
                                savedAccounts = savedAccounts,
                                currentUsername = username,
                                currentPassword = password,
                                showAll = showAllSavedAccounts,
                                onToggleShowAll = { showAllSavedAccounts = !showAllSavedAccounts },
                                onSelectAccount = { selected ->
                                    username = selected.username
                                    password = selected.password
                                    rememberMe = true
                                    errorMessage = null
                                },
                                onRemoveAccount = { removed ->
                                    val wasSelected = username.trim().equals(removed.username, ignoreCase = true)
                                    viewModel.removeSavedLoginAccount(removed.username)
                                    if (wasSelected) {
                                        val nextAccount = savedAccounts.firstOrNull {
                                            !it.username.equals(removed.username, ignoreCase = true)
                                        }
                                        username = nextAccount?.username.orEmpty()
                                        password = nextAccount?.password.orEmpty()
                                    }
                                },
                                isLight = isLight,
                                isEn = isEn,
                                accentPrimary = accentPrimary
                            )
                        }

                        // Error Banner
                        if (errorMessage != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.errorContainer)
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = errorMessage ?: "",
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        val fieldColors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentPrimary,
                            unfocusedBorderColor = if (isLight) Color(0xFFBAE6FD) else MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = if (isLight) Color(0xFFF8FEFD) else Color.Transparent,
                            unfocusedContainerColor = if (isLight) Color(0xFFF9FCFB) else Color.Transparent,
                            focusedLabelColor = accentPrimary
                        )

                        // Input Username
                        OutlinedTextField(
                            value = username,
                            onValueChange = {
                                username = it
                                errorMessage = null
                            },
                            label = { Text("Username") },
                            placeholder = { Text(if (isEn) "Wali, Admin, or Parent username" else "Username Wali, Admin, atau Orang Tua") },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null, tint = accentPrimary)
                            },
                            colors = fieldColors,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Ascii,
                                imeAction = ImeAction.Next
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned {
                                    runCatching { usernameAutofillNode.boundingBox = it.boundsInWindow() }
                                }
                                .onFocusChanged { focusState ->
                                    runCatching {
                                        if (focusState.isFocused) {
                                            autofill?.requestAutofillForNode(usernameAutofillNode)
                                        } else {
                                            autofill?.cancelAutofillForNode(usernameAutofillNode)
                                        }
                                    }
                                }
                                .testTag("login_input_username")
                        )

                        // Input Password
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                errorMessage = null
                            },
                            label = { Text("Password") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = accentPrimary)
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (passwordVisible) {
                                            if (isEn) "Hide password" else "Sembunyikan password"
                                        } else {
                                            if (isEn) "Show password" else "Lihat password"
                                        },
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            colors = fieldColors,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned {
                                    runCatching { passwordAutofillNode.boundingBox = it.boundsInWindow() }
                                }
                                .onFocusChanged { focusState ->
                                    runCatching {
                                        if (focusState.isFocused) {
                                            autofill?.requestAutofillForNode(passwordAutofillNode)
                                        } else {
                                            autofill?.cancelAutofillForNode(passwordAutofillNode)
                                        }
                                    }
                                }
                                .testTag("login_input_password")
                        )

                        // Ingat Saya Checkbox
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { rememberMe = !rememberMe },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it },
                                colors = CheckboxDefaults.colors(checkedColor = accentPrimary),
                                modifier = Modifier.testTag("login_checkbox_remember")
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isEn) "Remember my account on this device" else "Ingat akun saya di perangkat ini",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Tombol Masuk
                        Button(
                            onClick = {
                                errorMessage = null
                                isLoading = true
                                viewModel.login(username, password, rememberMe) { result ->
                                    isLoading = false
                                    if (result !is LoginResult.Error) {
                                        runCatching {
                                            context.getSystemService(AutofillManager::class.java)?.commit()
                                        }
                                    }
                                    when (result) {
                                        is LoginResult.SuccessSuperAdmin -> {
                                            Toast.makeText(
                                                context,
                                                if (isEn) "Welcome to the Superadmin Portal!" else "Selamat datang di Portal Superadmin!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            onLoginSuccessSuperAdmin?.invoke()
                                        }
                                        is LoginResult.SuccessAdmin -> {
                                            Toast.makeText(
                                                context,
                                                if (isEn) "Welcome, Administrator!" else "Selamat datang, Administrator!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            onLoginSuccessAdmin()
                                        }
                                        is LoginResult.SuccessWali -> {
                                            Toast.makeText(
                                                context,
                                                if (isEn) "Welcome aboard, ${result.account.name}!" else "Selamat bertugas, ${result.account.name}!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            onLoginSuccessWali(result.account.name)
                                        }
                                        is LoginResult.SuccessGuruNgaji -> {
                                            Toast.makeText(
                                                context,
                                                if (isEn) {
                                                    "Welcome, Ustadz/ah ${result.account.name} (Mengaji Portal)!"
                                                } else {
                                                    "Selamat bertugas, ${result.account.name} (Portal Mengaji)!"
                                                },
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            onLoginSuccessWali(result.account.name)
                                        }
                                        is LoginResult.SuccessPetugasKesehatan -> {
                                            Toast.makeText(
                                                context,
                                                if (isEn) {
                                                    "Welcome, ${result.account.name} (Health Officer Portal)!"
                                                } else {
                                                    "Selamat bertugas, ${result.account.name} (Portal Kesehatan)!"
                                                },
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            onLoginSuccessWali(result.account.name)
                                        }
                                        is LoginResult.SuccessParent -> {
                                            Toast.makeText(
                                                context,
                                                if (isEn) {
                                                    "Welcome, ${result.link.parentName.ifBlank { "Parent" }}!"
                                                } else {
                                                    "Selamat datang, ${result.link.parentName.ifBlank { "Orang Tua" }}!"
                                                },
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        is LoginResult.Error -> {
                                            errorMessage = result.message
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accentPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_login_submit")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (isLoading) {
                                        if (isEn) "Signing in..." else "Memproses..."
                                    } else {
                                        if (isEn) "Sign In" else "Masuk ke Aplikasi"
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Kartu Pendaftaran Sekolah Baru Bernuansa Krem-Amber Hangat
                OutlinedCard(
                    onClick = { showRegistrationDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_open_school_registration"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isLight) Color(0xFFFDE68A) else Color(0xFFD97706).copy(alpha = 0.45f)
                    ),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = if (isLight) Color(0xFFFFFBEB) else Color(0xFF282115)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isLight) Color(0xFFFEF3C7) else Color(0xFFD97706).copy(alpha = 0.25f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        tint = if (isLight) Color(0xFFB45309) else Color(0xFFFBBF24),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isEn) "Sekolah Rakyat not registered yet?" else "Sekolah Rakyat belum terdaftar?",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isEn) {
                                        "Tap to register your Sekolah Rakyat unit & admin account"
                                    } else {
                                        "Klik untuk mengisi formulir pendaftaran Sekolah Rakyat baru"
                                    },
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = if (isLight) Color(0xFFB45309) else Color(0xFFFBBF24),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Branding 3 Logo (Kemensos, Wali Asuh Care, Sekolah Rakyat)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.testTag("login_branding_logos"),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, cardBorderColor),
                            shadowElevation = 1.dp
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_kemensos),
                                contentDescription = "Logo Kementerian Sosial RI",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                            )
                        }

                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.5.dp, accentPrimary.copy(alpha = 0.35f)),
                            shadowElevation = 2.dp
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_sr_care),
                                contentDescription = if (isEn) "Wali Asuh Care Logo" else "Logo Wali Asuh Care",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                                    .clip(CircleShape)
                            )
                        }

                        Surface(
                            modifier = Modifier.size(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, cardBorderColor),
                            shadowElevation = 1.dp
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_sekolah_rakyat),
                                contentDescription = "Logo Sekolah Rakyat",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(5.dp)
                            )
                        }
                    }

                    Text(
                        text = "Wali Asuh Care v1.0",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = if (isEn) {
                        "Integrated School & Asrama Health Application\nPlease use official credentials issued by the Administrator."
                    } else {
                        "Aplikasi Kesehatan Sekolah & Asrama Terpadu\nSilakan gunakan kredensial resmi yang diterbitkan oleh Administrator."
                    },
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isLight) Color(0xFFEAF6F3) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        0.8.dp,
                        if (isLight) Color(0xFFBDE8E2) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                        .testTag("login_independent_disclaimer")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = if (isEn) "Application status information" else "Informasi status aplikasi",
                            tint = accentPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.disclaimer_short),
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (showRegistrationDialog) {
                    SchoolRegistrationDialog(
                        onDismiss = { showRegistrationDialog = false },
                        onSubmit = { schoolName, address, city, estimatedWali, picName, picEmail, picPhone, onSubmitted ->
                            viewModel.submitSchoolRegistration(
                                schoolName = schoolName,
                                address = address,
                                city = city,
                                estimatedWaliCount = estimatedWali,
                                picName = picName,
                                picEmail = picEmail,
                                picPhone = picPhone,
                                onComplete = onSubmitted
                            )
                        }
                    )
                }
            }

            // Ilustrasi Siluet Pegunungan & Orang Tua Mengajari Anak Naik Sepeda di Bawah Halaman Login
            LoginFooterScenicIllustration(
                pageBg = pageBg,
                isLight = isLight,
                isEn = isEn
            )
            }

            // Solid status bar backdrop so scrolling header text never collides with system icons
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .align(Alignment.TopCenter)
                    .background(if (isLight) Color(0xFF064E78) else Color(0xFF042B47))
            )
        }
    }
}

@Composable
private fun LoginFooterScenicIllustration(
    pageBg: Color,
    isLight: Boolean,
    isEn: Boolean
) {
    val colorFilter = remember(isLight, pageBg) {
        if (!isLight) {
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        -0.38f, 0f, 0f, 0f, 112f,
                        0f, -0.36f, 0f, 0f, 114f,
                        0f, 0f, -0.34f, 0f, 118f,
                        0f, 0f, 0f, 0.85f, 0f
                    )
                )
            )
        } else {
            ColorFilter.tint(pageBg, BlendMode.Multiply)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(185.dp)
            .testTag("login_scenic_footer")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_login_mountain_bicycle),
            contentDescription = if (isEn) {
                "Mountain scenery silhouette with parents teaching children to ride a bicycle"
            } else {
                "Ilustrasi siluet pegunungan dengan orang tua mengajari anak-anak naik sepeda"
            },
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            colorFilter = colorFilter,
            alpha = if (!isLight) 0.88f else 0.94f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(pageBg, pageBg.copy(alpha = 0f))
                    )
                )
        )
    }
}

@Composable
private fun SavedAccountsQuickPicker(
    savedAccounts: List<SavedLoginAccount>,
    currentUsername: String,
    currentPassword: String,
    showAll: Boolean,
    onToggleShowAll: () -> Unit,
    onSelectAccount: (SavedLoginAccount) -> Unit,
    onRemoveAccount: (SavedLoginAccount) -> Unit,
    isLight: Boolean,
    isEn: Boolean,
    accentPrimary: Color
) {
    val visibleAccounts = if (showAll || savedAccounts.size <= 3) {
        savedAccounts
    } else {
        savedAccounts.take(3)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isLight) Color(0xFFF0FDFA) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            1.dp,
            if (isLight) Color(0xFF99F6E4) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_saved_accounts_section")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        tint = accentPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Column {
                        Text(
                            text = if (isEn) {
                                "Saved Accounts on Device (${savedAccounts.size})"
                            } else {
                                "Akun Tersimpan di Perangkat (${savedAccounts.size})"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isEn) {
                                "Tap to fill username & password automatically"
                            } else {
                                "Ketuk untuk mengisi username & password otomatis"
                            },
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            visibleAccounts.forEach { account ->
                val isSelected = currentUsername.trim().equals(account.username, ignoreCase = true) &&
                    currentPassword == account.password
                val roleSpec = remember(account.roleLabel, isEn, isLight) {
                    savedAccountRoleBadgeSpec(account.roleLabel, isEn, isLight)
                }

                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = if (isSelected) {
                        if (isLight) Color.White else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        if (isLight) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) {
                            accentPrimary
                        } else if (isLight) {
                            Color(0xFFCCFBF1)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_saved_account_${account.username}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { onSelectAccount(account) }
                                .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
                                .testTag("btn_select_saved_account_${account.username}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = roleSpec.bgColor
                            ) {
                                Text(
                                    text = roleSpec.label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = roleSpec.textColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = account.displayName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val sub = buildString {
                                    append("@")
                                    append(account.username)
                                    if (account.schoolName.isNotBlank()) {
                                        append(" • ")
                                        append(account.schoolName)
                                    }
                                }
                                Text(
                                    text = sub,
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = { onRemoveAccount(account) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_remove_saved_account_${account.username}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isEn) {
                                    "Remove saved account ${account.username}"
                                } else {
                                    "Hapus akun tersimpan ${account.username}"
                                },
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (savedAccounts.size > 3) {
                TextButton(
                    onClick = onToggleShowAll,
                    modifier = Modifier
                        .align(Alignment.End)
                        .heightIn(min = 48.dp)
                        .testTag("btn_toggle_all_saved_accounts")
                ) {
                    Text(
                        text = if (showAll) {
                            if (isEn) "Show fewer" else "Tampilkan lebih sedikit"
                        } else {
                            if (isEn) "Show all (${savedAccounts.size})" else "Lihat semua (${savedAccounts.size})"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentPrimary
                    )
                }
            }
        }
    }
}

private data class SavedRoleBadgeSpec(
    val label: String,
    val bgColor: Color,
    val textColor: Color
)

private fun savedAccountRoleBadgeSpec(
    roleLabel: String,
    isEn: Boolean,
    isLight: Boolean
): SavedRoleBadgeSpec {
    return when (roleLabel.uppercase()) {
        "ADMIN" -> SavedRoleBadgeSpec(
            label = "Admin",
            bgColor = if (isLight) Color(0xFFE0F2FE) else Color(0xFF0C4A6E),
            textColor = if (isLight) Color(0xFF0369A1) else Color(0xFFBAE6FD)
        )
        "SUPERADMIN" -> SavedRoleBadgeSpec(
            label = "Superadmin",
            bgColor = if (isLight) Color(0xFFEDE9FE) else Color(0xFF4C1D95),
            textColor = if (isLight) Color(0xFF6D28D9) else Color(0xFFDDD6FE)
        )
        "GURU_NGAJI" -> SavedRoleBadgeSpec(
            label = if (isEn) "Mengaji" else "Guru Ngaji",
            bgColor = if (isLight) Color(0xFFFEF3C7) else Color(0xFF78350F),
            textColor = if (isLight) Color(0xFFB45309) else Color(0xFFFDE68A)
        )
        "PETUGAS_KESEHATAN" -> SavedRoleBadgeSpec(
            label = if (isEn) "Health" else "Kesehatan",
            bgColor = if (isLight) Color(0xFFFFE4E6) else Color(0xFF881337),
            textColor = if (isLight) Color(0xFFBE123C) else Color(0xFFFECDD3)
        )
        "PARENT" -> SavedRoleBadgeSpec(
            label = if (isEn) "Parent" else "Orang Tua",
            bgColor = if (isLight) Color(0xFFDCFCE7) else Color(0xFF14532D),
            textColor = if (isLight) Color(0xFF15803D) else Color(0xFFBBF7D0)
        )
        else -> SavedRoleBadgeSpec(
            label = "Wali Asuh",
            bgColor = if (isLight) Color(0xFFCCFBF1) else Color(0xFF134E4A),
            textColor = if (isLight) Color(0xFF0F766E) else Color(0xFF99F6E4)
        )
    }
}
