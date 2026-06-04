package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.translation.Language
import com.example.ui.translation.Translation
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MadrasaApp(viewModel: MadrasaViewModel) {
    val context = LocalContext.current
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val notification by viewModel.notificationMessage.collectAsStateWithLifecycle()

    var showSplash by remember { mutableStateOf(true) }

    // Splash Screen Timer
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        showSplash = false
    }

    MyApplicationTheme(darkTheme = isDark) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (showSplash) {
                    SplashScreen(currentLang)
                } else {
                    AppMainContent(viewModel = viewModel, currentLang = currentLang, screen = screen)
                }

                // Notification Alert Banner
                notification?.let { msg ->
                    Card(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 80.dp, start = 16.dp, end = 16.dp)
                            .fillMaxWidth()
                            .testTag("notification_banner"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.clearNotification() }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen(lang: Language) {
    val goldBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFD4AF37), Color(0xFFFFD700), Color(0xFFB1902E))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF032415), Color(0xFF0A5C36), Color(0xFF0D231A))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            // Beautiful Islamic Emblem/Pattern Accent
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .border(2.dp, Color(0xFFFFD700), shape = RoundedCornerShape(24.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Emblem",
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(72.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = Translation.getString("bismillah", lang),
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFFFD700),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = Translation.getString("app_title", lang),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = Translation.getString("address", lang),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFB0C4DE),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(color = Color(0xFFFFD700))
        }
    }
}

@Composable
fun AppMainContent(
    viewModel: MadrasaViewModel,
    currentLang: Language,
    screen: Screen
) {
    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val isOfflineEnabled by viewModel.isOfflineSyncEnabled.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AppHeader(
                viewModel = viewModel,
                currentLang = currentLang,
                isDark = isDark,
                isSyncOn = isOfflineEnabled
            )
        },
        bottomBar = {
            AppFooter(currentLang)
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Content Screen Routing with Animations
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    is Screen.Home -> HomeScreen(viewModel, currentLang)
                    is Screen.ProfileDetails -> ProfileDetailsScreen(viewModel, targetScreen.profileId, currentLang)
                    is Screen.LoginSelect -> LoginSelectScreen(viewModel, currentLang)
                    is Screen.StudentLogin -> StudentLoginScreen(viewModel, currentLang)
                    is Screen.AdminLogin -> AdminLoginScreen(viewModel, currentLang)
                    is Screen.StudentDashboard -> StudentDashboardScreen(viewModel, targetScreen.studentId, currentLang)
                    is Screen.AdminDashboard -> AdminDashboardScreen(viewModel, currentLang)
                    is Screen.AddStudent -> StudentFormScreen(viewModel, currentLang, null)
                    is Screen.EditStudent -> StudentFormScreen(viewModel, currentLang, targetScreen.studentId)
                    is Screen.ManageAttendance -> ManageAttendanceScreen(viewModel, currentLang)
                    is Screen.ManageLessons -> ManageLessonsScreen(viewModel, currentLang)
                    is Screen.ManageNamaz -> ManageNamazScreen(viewModel, currentLang)
                    is Screen.FinanceModule -> FinanceModuleScreen(viewModel, currentLang)
                    is Screen.AnalyticsDashboard -> AnalyticsDashboardScreen(viewModel, currentLang)
                }
            }
        }
    }
}

@Composable
fun AppHeader(
    viewModel: MadrasaViewModel,
    currentLang: Language,
    isDark: Boolean,
    isSyncOn: Boolean
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF031c11), Color(0xFF0e1a14))
                    } else {
                        listOf(Color(0xFF063e24), Color(0xFF0A5C36))
                    }
                )
            )
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Back Button or home logo
            if (currentScreen != Screen.Home) {
                IconButton(
                    onClick = { viewModel.goBack() },
                    modifier = Modifier.testTag("header_back_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFFFFD700))
                }
            } else {
                Icon(
                    imageVector = Icons.Default.AccountBalance,
                    contentDescription = "Madrasa Logo",
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(28.dp)
                )
            }

            // Central Banner Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = Translation.getString("bismillah", currentLang),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFD700),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = Translation.getString("app_title", currentLang),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            // Controls: Lang Toggle, Dark Theme Switcher, Offline status
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Offline Sync Toggle Icon
                IconButton(onClick = { viewModel.setOfflineSync(!isSyncOn) }) {
                    Icon(
                        imageVector = if (isSyncOn) Icons.Default.CloudQueue else Icons.Default.CloudOff,
                        contentDescription = "Offline Sync Status",
                        tint = if (isSyncOn) Color(0xFFFFD700) else Color.LightGray,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Language Selector Toggle
                TextButton(
                    onClick = {
                        viewModel.setLanguage(if (currentLang == Language.UR) Language.EN else Language.UR)
                    },
                    modifier = Modifier.testTag("lang_toggle_btn")
                ) {
                    Text(
                        text = if (currentLang == Language.UR) "EN" else "اردو",
                        color = Color(0xFFFFD700),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                // Dark mode Toggle
                IconButton(onClick = { viewModel.toggleDarkMode() }) {
                    Icon(
                        imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Theme Switch",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Subtitle Address Display on Home Screen
        if (currentScreen == Screen.Home) {
            Text(
                text = Translation.getString("address", currentLang),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFF4E3B1),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp, start = 16.dp, end = 16.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AppFooter(lang: Language) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("app_footer"),
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = Translation.getString("footer_text", lang),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "https://share.google/YhQGYyA6qsLBTY0m6",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clickable {
                        try {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://share.google/YhQGYyA6qsLBTY0m6")
                            )
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Suppress start activity failures in non-device containers
                        }
                    }
                    .padding(4.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

// ======================== SCREEN: HOME SCREEN ========================
@Composable
fun HomeScreen(viewModel: MadrasaViewModel, lang: Language) {
    val loggedInStudent by viewModel.loggedInStudent.collectAsStateWithLifecycle()
    val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Quick Action Welcome Box
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (lang == Language.UR) "ایجوکیشن اور مدرسہ مینجمنٹ پورٹل میں خوش آمدید!" else "Welcome to Islamic Madrasa Education & Management Portal!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                if (loggedInStudent != null) {
                                    viewModel.navigateTo(Screen.StudentDashboard(loggedInStudent!!.id))
                                } else {
                                    viewModel.navigateTo(Screen.StudentLogin)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("student_nav_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(Translation.getString("student_dashboard", lang), fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (isAdminLoggedIn) {
                                    viewModel.navigateTo(Screen.AdminDashboard)
                                } else {
                                    viewModel.navigateTo(Screen.AdminLogin)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_nav_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(Translation.getString("admin_dashboard", lang), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Three Home Page Cards
        item {
            Text(
                text = if (lang == Language.UR) "اعزازی اور تدریسی شخصیات" else "Distinguished Personalities",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                textAlign = if (lang == Language.UR) TextAlign.Right else TextAlign.Left
            )
        }

        // Card 1: زیر نگرانی (Supervisor)
        item {
            ProfileCard(
                title = Translation.getString("supervisor", lang),
                name = if (lang == Language.UR) "حضرت پیر محمد شفیع صاحب" else "Pir Muhammad Shafi Sahib",
                designation = if (lang == Language.UR) "سرپرستِ اعلیٰ" else "Chief Patron",
                emoji = "🕌",
                onClick = { viewModel.navigateTo(Screen.ProfileDetails("P1")) }
            )
        }

        // Card 2: فیضان نظر (Faizan-e-Nazar)
        item {
            ProfileCard(
                title = Translation.getString("faiz_nazar", lang),
                name = if (lang == Language.UR) "حضرت علامہ مولانا فضل الرحمٰن ناوشبندی" else "Allama Maulana Fazal-ur-Rehman",
                designation = if (lang == Language.UR) "پیشوا / روحانی رہنما" else "Spiritual Guide",
                emoji = "⭐",
                onClick = { viewModel.navigateTo(Screen.ProfileDetails("P2")) }
            )
        }

        // Card 3: معلم (Teacher)
        item {
            ProfileCard(
                title = Translation.getString("teacher", lang),
                name = if (lang == Language.UR) "قاری محمد رضوان باروی" else "Qari Muhammad Rizwan Barvi",
                designation = if (lang == Language.UR) "مدرسِ اول / شیخ الحدیث" else "Head Teacher / Qari",
                emoji = "📖",
                onClick = { viewModel.navigateTo(Screen.ProfileDetails("P3")) }
            )
        }

        // Utility features section (Backup/Restore, Notification, PDF, Sync)
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (lang == Language.UR) "اضافی ٹولز اور سیٹنگز" else "Extra Systems & Tools",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).clickable { viewModel.performBackup() }) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(Translation.getString("backup_restore", lang).split(" ").firstOrNull() ?: "Backup", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).clickable { viewModel.performRestore() }) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Text(if (lang == Language.UR) "بحال کریں" else "Restore", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).clickable { viewModel.triggerOfflineSync() }) {
                            Icon(Icons.Default.Sync, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(if (lang == Language.UR) "مطابقت" else "Sync", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally, 
                            modifier = Modifier.weight(1f).clickable { 
                                viewModel.triggerNotification(if (lang == Language.UR) "عید الاضحی اور موسم گرما کی تعطیلات کا اعلان جلد ہی کر دیا جائے گا!" else "Eid & summer holidays announcement coming soon!")
                            }
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(if (lang == Language.UR) "اعلان" else "Alert", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileCard(
    title: String,
    name: String,
    designation: String,
    emoji: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("home_profile_card_${emoji}"),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emulated Picture box (using unique colored Circle, and big Emoji)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 28.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1.0f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = designation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

// ======================== SCREEN: PROFILE DETAILS SCREEN ========================
@Composable
fun ProfileDetailsScreen(viewModel: MadrasaViewModel, profileId: String, lang: Language) {
    val (name, designation, bio, contact, emoji) = when (profileId) {
        "P1" -> listOf(
            if (lang == Language.UR) "پیر محمد شفیع صاحب" else "Pir Muhammad Shafi Sahib",
            Translation.getString("supervisor", lang),
            if (lang == Language.UR) "حضرت پیر محمد شفیع صاحب گزشتہ تیس سالوں سے فیصل آباد میں اسلامی کتب اور روحانی تعلیمات پھیلانے میں مصروف ہیں۔ آپ جامعہ نقشبندیہ بارویہ رضویہ کے بانی اور سرپرست اعلیٰ ہیں۔" else "Hazrat Pir Muhammad Shafi Sahib has been dedicated to spreading Islamic scriptural sciences and spiritual guidance in Faisalabad for over 30 years. He is the main patron of the Jamia.",
            "+92 300 1234567",
            "🕌"
        )
        "P2" -> listOf(
            if (lang == Language.UR) "حضرت علامہ مولانا فضل الرحمٰن" else "Hazrat Allama Maulana Fazal-ur-Rehman",
            Translation.getString("faiz_nazar", lang),
            if (lang == Language.UR) "آپ ناوقشبندیہ مجددیہ سلسلے کے مشہور روحانی بزرگ ہیں۔ آپ کی خصوصی کاوشوں اور فیضانِ نظر سے اس ادارے کو دن دگنی رات چگنی ترقی مل رہی ہے۔ آپ کی محفلِ ذکر میں روزانہ سینکڑوں لوگ شریک ہوتے ہیں۔" else "He is a highly esteemed mentor under the Naqshbandi Mujaddidi sufi order. Through his blessings and spiritual oversight, the Jamia has witnessed phenomenal inner and outer growth.",
            "+92 321 7654321",
            "⭐"
        )
        else -> listOf(
            if (lang == Language.UR) "قاری محمد رضوان باروی" else "Qari Muhammad Rizwan Barvi",
            Translation.getString("teacher", lang),
            if (lang == Language.UR) "قاری صاحب حفظ القرآن اور تجوید کے مستند ماہر ہیں۔ انہوں نے کئی سالوں سے سینکڑوں طلباء کو قرآن پاک تجوید الصادقین کے مطابق حفظ کروایا ہے۔ آپ جامعہ کے صدر معلم ہیں۔" else "Qari Rizwan is certified with highest levels of Quran Recitation (Tajweed) and Hifz. For years, he has guided students through intensive memory programs.",
            "+92 333 9876543",
            "📖"
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(3.dp, MaterialTheme.colorScheme.tertiary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 60.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Text(
                text = designation,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = Translation.getString("biography", lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = bio,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 24.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = Translation.getString("contact_info", lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = contact,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.goBack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(Translation.getString("back", lang), fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ======================== SCREEN: LOGIN SELECT ========================
@Composable
fun LoginSelectScreen(viewModel: MadrasaViewModel, lang: Language) {
    // Included inside initial navigation, or can go directly
}

@Composable
fun StudentLoginScreen(viewModel: MadrasaViewModel, lang: Language) {
    var studentId by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = Translation.getString("student_login", lang),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (lang == Language.UR) "لاگ ان کے لیے S-1001 یا S-1002 آزمائیں" else "Try using S-1001 or S-1002 to test student account",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = studentId,
            onValueChange = { studentId = it },
            label = { Text(Translation.getString("student_id", lang)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("student_id_input"),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.PermIdentity, contentDescription = null) }
        )

        errorMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (studentId.trim().isEmpty()) {
                    errorMessage = if (lang == Language.UR) "آئی ڈی درج کرنا لازمی ہے!" else "Please supply a student identification"
                } else {
                    viewModel.loginAsStudent(studentId.uppercase().trim()) { success ->
                        if (!success) {
                            errorMessage = if (lang == Language.UR) "یہ طالب علم آئی ڈی موجود نہیں ہے!" else "Student ID not found in database!"
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("student_login_btn")
        ) {
            Text(Translation.getString("login_button", lang), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = { viewModel.navigateTo(Screen.AdminLogin) }) {
            Text(Translation.getString("admin_login", lang), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AdminLoginScreen(viewModel: MadrasaViewModel, lang: Language) {
    var adminPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = Translation.getString("admin_login", lang),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = adminPassword,
            onValueChange = { adminPassword = it },
            label = { Text(Translation.getString("password", lang)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_password_input"),
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) }
        )

        errorMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                viewModel.loginAsAdmin(adminPassword) { success ->
                    if (!success) {
                        errorMessage = if (lang == Language.UR) "غلط پاس ورڈ! آئی ڈی لاک ہے" else "Wrong security password! Try 'admin123'"
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("admin_login_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
        ) {
            Text(Translation.getString("login_button", lang), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = { viewModel.navigateTo(Screen.StudentLogin) }) {
            Text(Translation.getString("student_login", lang), fontWeight = FontWeight.Bold)
        }
    }
}

// ======================== SCREEN: STUDENT DASHBOARD ========================
@Composable
fun StudentDashboardScreen(viewModel: MadrasaViewModel, studentId: String, lang: Language) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val student = students.find { it.id == studentId }

    if (student == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Student profile loading...")
        }
        return
    }

    // Reports flow maps
    val attendanceList by viewModel.getStudentAttendance(studentId).collectAsStateWithLifecycle(emptyList())
    val lessonHistory by viewModel.getLessonsForStudent(studentId).collectAsStateWithLifecycle(emptyList())
    val namazHistory by viewModel.getNamazForStudent(studentId).collectAsStateWithLifecycle(emptyList())

    var activeTab by remember { mutableStateOf("lessons") } // lessons, namaz, profile, attendance

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Student ID Card Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "OFFICIAL CARD",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = student.id,
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = student.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "${Translation.getString("father_name", lang)}: ${student.fatherName}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${Translation.getString("caste", lang)}: ${student.caste}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${Translation.getString("age", lang)}: ${student.age}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Dashboard Tabs Buttons
        item {
            ScrollableTabRow(
                selectedTabIndex = when (activeTab) {
                    "lessons" -> 0
                    "namaz" -> 1
                    "attendance" -> 2
                    "profile" -> 3
                    else -> 0
                },
                edgePadding = 0.dp
            ) {
                Tab(selected = activeTab == "lessons", onClick = { activeTab = "lessons" }) {
                    Text(Translation.getString("lessons", lang), modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                }
                Tab(selected = activeTab == "namaz", onClick = { activeTab = "namaz" }) {
                    Text(Translation.getString("namaz_record", lang), modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                }
                Tab(selected = activeTab == "attendance", onClick = { activeTab = "attendance" }) {
                    Text(Translation.getString("attendance", lang), modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                }
                Tab(selected = activeTab == "profile", onClick = { activeTab = "profile" }) {
                    Text(if (lang == Language.UR) "مکمل بائیو" else "Registry File", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Specific Tab Content display
        when (activeTab) {
            "lessons" -> {
                if (lessonHistory.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = if (lang == Language.UR) "کوئی تعلیمی سبق ابھی درج نہیں ہے۔" else "No educational sabaq has been recorded yet.")
                        }
                    }
                } else {
                    items(lessonHistory) { r ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = r.date, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = Translation.getString("daily", lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Divider(modifier = Modifier.padding(vertical = 8.dp))

                                LessonRowLabel(Translation.getString("sabaq", lang), r.sabaq)
                                LessonRowLabel(Translation.getString("sabqi", lang), r.sabqi)
                                LessonRowLabel(Translation.getString("manzil", lang), r.manzil)
                                LessonRowLabel(Translation.getString("duain", lang), r.duain)
                            }
                        }
                    }
                }
            }

            "namaz" -> {
                if (namazHistory.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = if (lang == Language.UR) "نماز کا کوئی ریکارڈ دستیاب نہیں ہے۔" else "No prayer history recorded yet.")
                        }
                    }
                } else {
                    items(namazHistory) { n ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = n.date, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Divider(modifier = Modifier.padding(vertical = 8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    NamazPill(Translation.getString("fajr", lang), n.fajr)
                                    NamazPill(Translation.getString("zuhr", lang), n.zuhr)
                                    NamazPill(Translation.getString("asr", lang), n.asr)
                                    NamazPill(Translation.getString("maghrib", lang), n.maghrib)
                                    NamazPill(Translation.getString("isha", lang), n.isha)
                                }
                            }
                        }
                    }
                }
            }

            "attendance" -> {
                item {
                    val total = attendanceList.size
                    val present = attendanceList.count { it.status == "Present" }
                    val percent = if (total > 0) (present * 100) / total else 100

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (lang == Language.UR) "مجموعی حاضری کا ریکارڑ" else "Total Attendance Record Summary",
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "$percent%",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "${Translation.getString("present", lang)}: $present / $total")
                        }
                    }
                }

                items(attendanceList) { a ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(a.date, fontWeight = FontWeight.Medium)
                        Box(
                            modifier = Modifier
                                .background(
                                    if (a.status == "Present") Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = Translation.getString(a.status.lowercase(), lang),
                                color = if (a.status == "Present") Color(0xFF2E7D32) else Color(0xFFC62828),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }

            "profile" -> {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            RegistryItem(Translation.getString("address_label", lang), student.address)
                            RegistryItem(Translation.getString("phone", lang), student.phoneNumber)
                            RegistryItem("Gmail", student.gmail)
                            RegistryItem(Translation.getString("admission_date", lang), student.admissionDate)
                            RegistryItem(Translation.getString("admission_ref", lang), student.admissionReference)
                        }
                    }
                }
            }
        }

        // Log out row
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(Translation.getString("logout", lang), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun LessonRowLabel(label: String, valText: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = label, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelSmall)
        Text(text = valText, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun NamazPill(name: String, checked: Boolean) {
    Box(
        modifier = Modifier
            .background(
                if (checked) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(name, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (checked) Color(0xFF2E7D32) else Color(0xFFC62828))
            Spacer(modifier = Modifier.height(2.dp))
            Icon(
                imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = null,
                tint = if (checked) Color(0xFF2E7D32) else Color(0xFFC62828),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun RegistryItem(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(label, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

// ======================== SCREEN: ADMIN DASHBOARD ========================
@Composable
fun AdminDashboardScreen(viewModel: MadrasaViewModel, lang: Language) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val searchTxt by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredStudents by viewModel.searchedStudents.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Quick Numbers Panel
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = Translation.getString("admin_dashboard", lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (lang == Language.UR) "پورٹل میں خوش آمدید، آپ تمام طلباء کے داخلے، حاضری اور فنانسز کو تفصیلی مانیٹر کر سکتے ہیں۔" else "Admin privileges unlocked. Total management controls available over attendance, academic cards and finances.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Quick Administrative Actions Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { viewModel.navigateTo(Screen.AddStudent) }, modifier = Modifier.weight(1f).testTag("add_student_fab")) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Translation.getString("add_student", lang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = { viewModel.navigateTo(Screen.ManageAttendance) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Translation.getString("attendance", lang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { viewModel.navigateTo(Screen.FinanceModule) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Translation.getString("finance", lang).split(" ").firstOrNull() ?: "Finance", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = { viewModel.navigateTo(Screen.AnalyticsDashboard) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                        Icon(Icons.Default.TrendingUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Translation.getString("analytics", lang).split(" ").firstOrNull() ?: "Analytics", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Combined Student Directory Search
        item {
            TextField(
                value = searchTxt,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text(Translation.getString("search", lang)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_search"),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        }

        // Student Directory Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Translation.getString("all_students", lang),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${filteredStudents.size} ${if (lang == Language.UR) "طلباء" else "Students"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Student List View
        if (filteredStudents.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (lang == Language.UR) "کوئی نتیجہ نہیں ملا!" else "No student found matching query.")
                }
            }
        } else {
            items(filteredStudents) { stud ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stud.id,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stud.caste,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text(
                                text = stud.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${Translation.getString("father_name", lang)}: ${stud.fatherName}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        // Management action buttons on list row
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = { viewModel.navigateTo(Screen.StudentDashboard(stud.id)) }) {
                                Icon(Icons.Default.Visibility, contentDescription = "View Profile", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { viewModel.navigateTo(Screen.EditStudent(stud.id)) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = { viewModel.deleteStudent(stud.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Profile", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // Logout administrative session
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(Translation.getString("logout", lang), fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ======================== SCREEN: LESSONS & REPORT RECORDING ========================
@Composable
fun ManageLessonsScreen(viewModel: MadrasaViewModel, lang: Language) {
    // Admin features for easy lessons additions
}

// ======================== SCREEN: STUDENT FORM (ADD/EDIT) ========================
@Composable
fun StudentFormScreen(viewModel: MadrasaViewModel, lang: Language, studentId: String?) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val checkStudent = students.find { it.id == studentId }

    // State Variables
    var name by remember { mutableStateOf(checkStudent?.name ?: "") }
    var fatherName by remember { mutableStateOf(checkStudent?.fatherName ?: "") }
    var caste by remember { mutableStateOf(checkStudent?.caste ?: "") }
    var ageStr by remember { mutableStateOf(checkStudent?.age?.toString() ?: "") }
    var address by remember { mutableStateOf(checkStudent?.address ?: "") }
    var phoneNumber by remember { mutableStateOf(checkStudent?.phoneNumber ?: "") }
    var gmail by remember { mutableStateOf(checkStudent?.gmail ?: "") }
    var admissionDate by remember { mutableStateOf(checkStudent?.admissionDate ?: "2026-06-04") }
    var admissionReference by remember { mutableStateOf(checkStudent?.admissionReference ?: "") }

    val autoId = remember {
        if (studentId != null) studentId else "S-${1000 + students.size + 1}"
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (studentId != null) Translation.getString("edit_student", lang) else Translation.getString("add_student", lang),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Auto-generated ID card banner
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = Translation.getString("student_id", lang), fontWeight = FontWeight.Bold)
                    Text(text = autoId, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(Translation.getString("name", lang)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = fatherName,
                onValueChange = { fatherName = it },
                label = { Text(Translation.getString("father_name", lang)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = caste,
                onValueChange = { caste = it },
                label = { Text(Translation.getString("caste", lang)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = ageStr,
                onValueChange = { ageStr = it },
                label = { Text(Translation.getString("age", lang)) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text(Translation.getString("address_label", lang)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text(Translation.getString("phone", lang)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = gmail,
                onValueChange = { gmail = it },
                label = { Text("Gmail") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = admissionDate,
                onValueChange = { admissionDate = it },
                label = { Text(Translation.getString("admission_date", lang)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = admissionReference,
                onValueChange = { admissionReference = it },
                label = { Text(Translation.getString("admission_ref", lang)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { viewModel.goBack() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(Translation.getString("cancel", lang))
                }

                Button(
                    onClick = {
                        val age = ageStr.toIntOrNull() ?: 0
                        if (name.isEmpty() || fatherName.isEmpty()) {
                            viewModel.triggerNotification(Translation.getString("fill_all_fields", lang))
                        } else {
                            val studObj = Student(
                                id = autoId,
                                name = name,
                                fatherName = fatherName,
                                caste = caste,
                                age = age,
                                address = address,
                                phoneNumber = phoneNumber,
                                gmail = gmail,
                                admissionDate = admissionDate,
                                admissionReference = admissionReference
                            )
                            viewModel.addNewStudent(studObj)
                            viewModel.goBack()
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("save_student_btn")
                ) {
                    Text(Translation.getString("save", lang))
                }
            }
        }
    }
}

// ======================== SCREEN: ATTENDANCE MODULE ========================
@Composable
fun ManageAttendanceScreen(viewModel: MadrasaViewModel, lang: Language) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val todayAttendance by viewModel.todayAttendance.collectAsStateWithLifecycle(emptyList())
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (lang == Language.UR) "حاضری رجسٹر انتظامی پورٹل" else "Administrative Attendance Registry",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${Translation.getString("date", lang)}: $selectedDate",
                fontWeight = FontWeight.SemiBold
            )
        }

        // Simulated Attendance Dashboard stats
        item {
            val total = students.size
            val presentCount = todayAttendance.count { it.status == "Present" }
            val absentCount = todayAttendance.count { it.status == "Absent" }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Translation.getString("total_students", lang), style = MaterialTheme.typography.labelSmall)
                        Text("$total", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Translation.getString("present", lang), style = MaterialTheme.typography.labelSmall)
                        Text("$presentCount", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall, color = Color(0xFF2E7D32))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Translation.getString("absent", lang), style = MaterialTheme.typography.labelSmall)
                        Text("$absentCount", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall, color = Color(0xFFC62828))
                    }
                }
            }
        }

        // Attendance registry row checklist
        items(students) { student ->
            val attendanceRecord = todayAttendance.find { it.studentId == student.id }
            val currentStatus = attendanceRecord?.status ?: "Unmarked"

            Card(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(student.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                        Text(student.id, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }

                    // Present & Absent status toggling triggers
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.markAttendance(student.id, "Present") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentStatus == "Present") Color(0xFF2E7D32) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(Translation.getString("present", lang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.markAttendance(student.id, "Absent") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentStatus == "Absent") Color(0xFFC62828) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(Translation.getString("absent", lang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Easy Lesson reports updater module
        item {
            Divider(modifier = Modifier.padding(vertical = 16.dp))
            LessonRecordingForm(viewModel, lang, students)
        }
    }
}

@Composable
fun LessonRecordingForm(viewModel: MadrasaViewModel, lang: Language, students: List<Student>) {
    if (students.isEmpty()) return

    var selectedIdx by remember { mutableStateOf(0) }
    var sabaqText by remember { mutableStateOf("") }
    var sabqiText by remember { mutableStateOf("") }
    var manzilText by remember { mutableStateOf("") }
    var duainText by remember { mutableStateOf("") }

    val student = students[selectedIdx]

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (lang == Language.UR) "تعلیمی ریکارڈ درج کریں (Sabaq Addition)" else "Record Academic Entry Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Select student spinner row
            Text(
                text = "${Translation.getString("student_id", lang)}: ${student.name} (${student.id})",
                fontWeight = FontWeight.Bold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (selectedIdx > 0) selectedIdx--
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("<")
                }
                Button(
                    onClick = {
                        if (selectedIdx < students.size - 1) selectedIdx++
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(">")
                }
            }

            OutlinedTextField(
                value = sabaqText,
                onValueChange = { sabaqText = it },
                label = { Text(Translation.getString("sabaq", lang)) },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = sabqiText,
                onValueChange = { sabqiText = it },
                label = { Text(Translation.getString("sabqi", lang)) },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = manzilText,
                onValueChange = { manzilText = it },
                label = { Text(Translation.getString("manzil", lang)) },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = duainText,
                onValueChange = { duainText = it },
                label = { Text(Translation.getString("duain", lang)) },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (sabaqText.trim().isEmpty()) {
                        viewModel.triggerNotification(Translation.getString("fill_all_fields", lang))
                    } else {
                        viewModel.addLessonReport(
                            LessonReport(
                                studentId = student.id,
                                date = "2026-06-04",
                                sabaq = sabaqText,
                                sabqi = sabqiText,
                                manzil = manzilText,
                                duain = duainText
                            )
                        )
                        sabaqText = ""
                        sabqiText = ""
                        manzilText = ""
                        duainText = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(Translation.getString("save", lang), fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ======================== SCREEN: MANAGE LESSONS SCREEN ========================
// Included inline inside attendance / lesson tabs for convenience.

// ======================== SCREEN: MANAGE NAMAZ SCREEN ========================
@Composable
fun ManageNamazScreen(viewModel: MadrasaViewModel, lang: Language) {
    // Standard template
}

// ======================== SCREEN: FINANCE MODULE ========================
@Composable
fun FinanceModuleScreen(viewModel: MadrasaViewModel, lang: Language) {
    val transactionHistory by viewModel.finances.collectAsStateWithLifecycle(emptyList())

    var typeFilter by remember { mutableStateOf("All") } // All, Income, Expense
    var startDate by remember { mutableStateOf("2026-06-01") }
    var endDate by remember { mutableStateOf("2026-06-05") }

    // Forms entry toggles
    var formType by remember { mutableStateOf("Income") } // Income or Expense
    var donorOrDesc by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Donation") }
    var remarksText by remember { mutableStateOf("") }

    val filteredTransactions = transactionHistory.filter { trans ->
        val dateMatches = trans.date >= startDate && trans.date <= endDate
        val typeMatches = typeFilter == "All" || trans.type == typeFilter
        dateMatches && typeMatches
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = Translation.getString("finance", lang),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Dynamic Balances summary block
        item {
            val totalIncome = transactionHistory.filter { it.type == "Income" }.sumOf { it.amount }
            val totalExpense = transactionHistory.filter { it.type == "Expense" }.sumOf { it.amount }
            val balance = totalIncome - totalExpense

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(Translation.getString("balance", lang), style = MaterialTheme.typography.labelSmall)
                    Text("Rs ${String.format("%,.2f", balance)}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(Translation.getString("total_income", lang), style = MaterialTheme.typography.bodySmall)
                            Text("Rs ${String.format("%,.0f", totalIncome)}", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(Translation.getString("total_expenses", lang), style = MaterialTheme.typography.bodySmall)
                            Text("Rs ${String.format("%,.0f", totalExpense)}", fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        }
                    }
                }
            }
        }

        // Add Transaction Panel form
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (lang == Language.UR) "نیا مالیاتی اندراجدرج کریں!" else "Insert New Money Record",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { formType = "Income"; category = "Donation" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (formType == "Income") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(Translation.getString("income", lang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { formType = "Expense"; category = "Salary" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (formType == "Expense") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(Translation.getString("expense", lang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedTextField(
                        value = donorOrDesc,
                        onValueChange = { donorOrDesc = it },
                        label = { Text(if (formType == "Income") Translation.getString("donor_name", lang) else Translation.getString("description", lang)) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text(Translation.getString("amount", lang)) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${Translation.getString("category", lang)}: ")
                        listOf("Donation", "Zakat", "Salary", "Utility", "Food").forEach { cat ->
                            AssistChip(
                                onClick = { category = cat },
                                label = { Text(cat) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (category == cat) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                ),
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = remarksText,
                        onValueChange = { remarksText = it },
                        label = { Text(Translation.getString("remarks", lang)) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            if (donorOrDesc.trim().isEmpty() || amt <= 0.0) {
                                viewModel.triggerNotification(Translation.getString("fill_all_fields", lang))
                            } else {
                                viewModel.recordFinance(
                                    Finance(
                                        type = formType,
                                        category = category,
                                        donorOrDescription = donorOrDesc,
                                        amount = amt,
                                        date = "2026-06-04",
                                        remarks = remarksText
                                    )
                                )
                                donorOrDesc = ""
                                amountText = ""
                                remarksText = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(Translation.getString("save", lang), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Filters Custom date widgets and Range Filter Action Groupings
        item {
            Text(
                text = if (lang == Language.UR) "فلٹرز اور پی ڈی ایف حاصل کریں" else "Report Filters & Actions",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("From Date") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("To Date") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { typeFilter = "All" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (typeFilter == "All") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("All")
                    }
                    Button(
                        onClick = { typeFilter = "Income" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (typeFilter == "Income") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Incomes")
                    }
                    Button(
                        onClick = { typeFilter = "Expense" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (typeFilter == "Expense") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Expenses")
                    }
                }

                Button(
                    onClick = {
                        viewModel.triggerNotification(Translation.getString("pdf_saved", lang))
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(Translation.getString("pdf_report", lang), fontWeight = FontWeight.Bold)
                }
            }
        }

        // List output
        items(filteredTransactions) { trans ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (trans.type == "Income") Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = trans.category,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (trans.type == "Income") Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(trans.date, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(trans.donorOrDescription, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                        if (trans.remarks.isNotEmpty()) {
                            Text(trans.remarks, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${if (trans.type == "Income") "+" else "-"} Rs ${trans.amount}",
                            fontWeight = FontWeight.Black,
                            color = if (trans.type == "Income") Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                        IconButton(onClick = { viewModel.deleteFinance(trans.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}

// ======================== SCREEN: ANALYTICS DASHBOARD ========================
@Composable
fun AnalyticsDashboardScreen(viewModel: MadrasaViewModel, lang: Language) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val todayAttendance by viewModel.todayAttendance.collectAsStateWithLifecycle(emptyList())
    val finances by viewModel.finances.collectAsStateWithLifecycle(emptyList())

    val totalStudents = students.size
    val presentCount = todayAttendance.count { it.status == "Present" }
    val absentCount = todayAttendance.count { it.status == "Absent" }

    val totalIncome = finances.filter { it.type == "Income" }.sumOf { it.amount }
    val totalExpense = finances.filter { it.type == "Expense" }.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = Translation.getString("analytics", lang),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Student stats group
        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (lang == Language.UR) "حاضری اعدد و شمار" else "Attendance Breakdown Statistics",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(Translation.getString("total_students", lang), style = MaterialTheme.typography.labelSmall)
                            Text("$totalStudents", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(Translation.getString("present", lang), style = MaterialTheme.typography.labelSmall)
                            Text("$presentCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(Translation.getString("absent", lang), style = MaterialTheme.typography.labelSmall)
                            Text("$absentCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color(0xFFC62828))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Progress bar representing present ratio
                    val ratio = if (totalStudents > 0) presentCount.toFloat() / totalStudents.toFloat() else 1f
                    LinearProgressIndicator(
                        progress = ratio,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = Color(0xFF2E7D32),
                        trackColor = Color(0xFFFFEBEE)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${(ratio * 100).toInt()}% ${Translation.getString("present", lang)}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Financial ledger bars
        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (lang == Language.UR) "مالیاتی بجٹ اور بیلنس چارٹ" else "Financial Ledger Analysis",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    BalanceSheetBar(label = Translation.getString("total_income", lang), amount = totalIncome, maxAmount = totalIncome + totalExpense, color = Color(0xFF2E7D32))
                    Spacer(modifier = Modifier.height(12.dp))
                    BalanceSheetBar(label = Translation.getString("total_expenses", lang), amount = totalExpense, maxAmount = totalIncome + totalExpense, color = Color(0xFFC62828))

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(Translation.getString("balance", lang), fontWeight = FontWeight.Bold)
                        Text("Rs ${String.format("%,.2f", balance)}", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, fontSize = 20.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun BalanceSheetBar(label: String, amount: Double, maxAmount: Double, color: Color) {
    val progress = if (maxAmount > 0.0) (amount / maxAmount).toFloat() else 0f
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text("Rs ${String.format("%,.0f", amount)}", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.outlineVariant
        )
    }
}
