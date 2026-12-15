package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LavenderHeaderDarkEnd
import com.example.ui.theme.LavenderHeaderDarkMid
import com.example.ui.theme.LavenderHeaderDarkStart
import com.example.ui.theme.LavenderHeaderEnd
import com.example.ui.theme.LavenderHeaderMid
import com.example.ui.theme.LavenderHeaderStart
import com.example.util.i18n.LocalAppStrings

@Composable
fun WaliTopBar(
    notificationCount: Int = 0,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
    isDoctorIcon: Boolean = false,
    schoolName: String = "SRT 1 Kabupaten Kediri",
    waliName: String = "",
    waliPhotoUrl: String = "",
    waliPhotoFallbackUrl: String = "",
    waliDormitory: String = "",
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isEn = s.isEnglish
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val headerGradient = if (isDarkSurface) {
        Brush.horizontalGradient(
            listOf(LavenderHeaderDarkStart, LavenderHeaderDarkMid, LavenderHeaderDarkEnd)
        )
    } else {
        Brush.horizontalGradient(
            listOf(LavenderHeaderStart, LavenderHeaderMid, LavenderHeaderEnd)
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerGradient),
            contentAlignment = Alignment.Center
        ) {
            // Soft pastel care illustration watermark blended into the right half of the header
            Image(
                painter = painterResource(id = R.drawable.img_header_lavender_care),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.CenterEnd,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(if (isDarkSurface) 0.28f else 0.72f)
            )
            // Left readability gradient veil so white brand text pops crisply
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to (if (isDarkSurface) LavenderHeaderDarkStart.copy(alpha = 0.85f) else Color(0xFF7C3AED).copy(alpha = 0.76f)),
                                0.52f to (if (isDarkSurface) LavenderHeaderDarkMid.copy(alpha = 0.45f) else Color(0xFF9333EA).copy(alpha = 0.28f)),
                                1.0f to Color.Transparent
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .displayCutoutPadding(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo & Brand Name: "Wali Asuh Care"
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                            .testTag("brand_logo_title")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.92f))
                                .border(1.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_sr_care),
                                contentDescription = "Logo Wali Asuh Care",
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Wali Asuh Care",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 0.15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = schoolName.ifBlank { "Sekolah Rakyat" }.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 13.sp,
                                letterSpacing = 0.35.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }

                    // Right Action: Notification Bell OR Doctor Avatar + Wali Profile Avatar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isDoctorIcon) {
                            IconButton(
                                onClick = onNotificationClick,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = if (isDarkSurface) 0.18f else 0.72f))
                                    .testTag("btn_doctor_icon")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MedicalServices,
                                    contentDescription = if (isEn) "Medical Records" else "Rekam Medis Dokter",
                                    tint = if (isDarkSurface) Color.White else Color(0xFF6D28D9),
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        } else {
                            IconButton(
                                onClick = onNotificationClick,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("btn_notification_bell")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (notificationCount > 0) {
                                            Badge(
                                                containerColor = Color(0xFFEF4444),
                                                contentColor = Color.White
                                            ) {
                                                Text(
                                                    text = if (notificationCount > 99) "99+" else "$notificationCount",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = if (isDarkSurface) 0.18f else 0.72f))
                                            .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Notifications,
                                            contentDescription = if (isEn) "Reminder Notifications" else "Notifikasi Pengingat",
                                            tint = if (isDarkSurface) Color.White else Color(0xFF6D28D9),
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Avatar Thumbnail with luminous white ring
                        val avatarGender = if (waliDormitory.contains("putri", ignoreCase = true)) "P" else "L"
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.85f))
                                .border(2.dp, Color.White, CircleShape)
                                .clickable(onClick = onProfileClick)
                                .testTag("btn_top_avatar"),
                            contentAlignment = Alignment.Center
                        ) {
                            StudentAvatar(
                                name = waliName.ifBlank { "Wali" },
                                gender = avatarGender,
                                size = 35.dp,
                                photoUrl = waliPhotoUrl,
                                photoFallbackUrl = waliPhotoFallbackUrl
                            )
                        }
                    }
                }
            }
        }
    }
}
