package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.*
import com.example.util.HijriDate
import com.example.util.HijriCalendarHelper
import kotlinx.coroutines.launch
import java.util.*

val LocalAppTheme = staticCompositionLocalOf { false }
val LocalLanguage = staticCompositionLocalOf { "en" }

val GreenPrimary: Color
    @Composable get() = if (LocalAppTheme.current) Color(0xFF34D399) else Color(0xFF047857)

val GreenDark: Color
    @Composable get() = if (LocalAppTheme.current) Color(0xFF021612) else Color(0xFF064E3B)

val GreenLight: Color
    @Composable get() = if (LocalAppTheme.current) Color(0xFF0A251F) else Color(0xFFECFDF5)

val GoldAccent: Color
    @Composable get() = if (LocalAppTheme.current) Color(0xFFF59E0B) else Color(0xFFD97706)

val CharcoalDark: Color
    @Composable get() = if (LocalAppTheme.current) Color(0xFFF8FAFC) else Color(0xFF1E293B)

val CardBg: Color
    @Composable get() = if (LocalAppTheme.current) Color(0xFF0F172A) else Color(0xFFFFFFFF)

val LightBg: Color
    @Composable get() = if (LocalAppTheme.current) Color(0xFF020617) else Color(0xFFF8FAF9)

val BorderColor: Color
    @Composable get() = if (LocalAppTheme.current) Color(0xFF1E293B) else Color(0xFFE2E8F0)

val DividerColor: Color
    @Composable get() = if (LocalAppTheme.current) Color(0xFF0F172A) else Color(0xFFF1F5F9)

@Composable
fun translate(en: String, am: String): String {
    return if (LocalLanguage.current == "am") am else en
}

@Composable
fun formatHijri(hijriDate: HijriDate): String {
    val lang = LocalLanguage.current
    if (lang != "am") return hijriDate.formatted
    
    val hijriMonthsAmharic = listOf(
        "ሙሀረም", "ሶፈር", "ረቢዕ አል-አወል", "ረቢዕ አል-ታኒ",
        "ጁማዳል አወል", "ጁማዳል ታኒ", "ረጀብ", "ሻዕባን",
        "ረመዳን", "ሸዋል", "ዙልቂዕዳህ", "ዙልሂጃህ"
    )
    val amMonth = hijriMonthsAmharic.getOrNull(hijriDate.month - 1) ?: hijriDate.monthName
    return "${hijriDate.day} $amMonth ${hijriDate.year} ሂ.አ"
}

// Islamic Arch Shape for custom graphics
val IslamicArchShape = RoundedCornerShape(
    topStartPercent = 40,
    topEndPercent = 40,
    bottomStartPercent = 8,
    bottomEndPercent = 8
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicMainApp(viewModel: IslamicViewModel) {
    val isDarkTheme by viewModel.darkThemeEnabled.collectAsStateWithLifecycle()
    val currentLang by viewModel.appLanguage.collectAsStateWithLifecycle()
    val currentTabState by viewModel.currentTab.collectAsStateWithLifecycle()
    val todayHijri by viewModel.todayHijri.collectAsStateWithLifecycle()
    val todayAlerts by viewModel.todayAlerts.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    CompositionLocalProvider(
        LocalAppTheme provides isDarkTheme,
        LocalLanguage provides currentLang
    ) {
        val calculatedGreenPrimary = GreenPrimary
        val calculatedGreenDark = GreenDark
        val calculatedGreenLight = GreenLight
        val calculatedGoldAccent = GoldAccent
        val calculatedCardBg = CardBg
        val calculatedLightBg = LightBg

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(IslamicArchShape)
                                    .background(calculatedGoldAccent)
                                    .padding(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Logo",
                                    tint = calculatedGreenDark,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = translate("Noor al-Ilm", "ኑር አል-ኢልም"),
                                    fontWeight = FontWeight.Bold,
                                    color = calculatedGreenLight,
                                    fontSize = 17.sp,
                                    fontFamily = FontFamily.Serif
                                )
                                Text(
                                    text = translate("Islamic Educational Academy", "የእስልምና ትምህርት አካዳሚ"),
                                    fontWeight = FontWeight.Light,
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    },
                    actions = {
                        // Quick Theme Toggle
                        IconButton(
                            onClick = { viewModel.toggleTheme() },
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(calculatedGoldAccent.copy(alpha = 0.15f))
                        ) {
                            Text(
                                text = if (isDarkTheme) "☀️" else "🌙",
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Quick Language Switcher
                        Box(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(calculatedGoldAccent.copy(alpha = 0.15f))
                                .border(1.dp, calculatedGoldAccent.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.setLanguage(if (currentLang == "en") "am" else "en")
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (currentLang == "en") "EN" else "አማ",
                                color = calculatedGoldAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        // Hijri Date Badge
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clip(RoundedCornerShape(50))
                                .background(calculatedGoldAccent.copy(alpha = 0.2f))
                                .border(1.dp, calculatedGoldAccent, RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = formatHijri(todayHijri),
                                color = calculatedGoldAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = calculatedGreenDark,
                        titleContentColor = Color.White
                    )
                )
            },
        bottomBar = {
            NavigationBar(
                containerColor = calculatedCardBg,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                val items = listOf(
                    Triple(translate("Dashboard", "ዳሽቦርድ"), Icons.Default.Home, 0),
                    Triple(translate("Courses", "ኮርሶች"), Icons.Default.Menu, 1),
                    Triple(translate("Charity", "ሰደቃ"), Icons.Default.Star, 2),
                    Triple(translate("Contact", "እውቂያ"), Icons.Default.Send, 3)
                )
                items.forEach { (label, icon, tabIdx) ->
                    NavigationBarItem(
                        selected = currentTabState == tabIdx,
                        onClick = { viewModel.currentTab.value = tabIdx },
                        icon = { Icon(imageVector = icon, contentDescription = label) },
                        label = { Text(text = label, fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = calculatedGreenPrimary,
                            selectedTextColor = calculatedGreenPrimary,
                            indicatorColor = calculatedGreenLight,
                            unselectedIconColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8), // Slate 500 dry vs Slate 400
                            unselectedTextColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8)
                        ),
                        modifier = Modifier.testTag("tab_button_$tabIdx")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(LightBg)
        ) {
            AnimatedContent(
                targetState = currentTabState,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "TabTransition"
            ) { tab ->
                when (tab) {
                    0 -> DashboardScreen(viewModel)
                    1 -> CoursesScreen(viewModel)
                    2 -> CharityScreen(viewModel)
                    3 -> ContactScreen(viewModel)
                }
            }
        }
    }
}
}

// ==========================================
// 1. STUDENT DASHBOARD SCREEN
// ==========================================
@Composable
fun DashboardScreen(viewModel: IslamicViewModel) {
    val context = LocalContext.current
    val bookmarks by viewModel.allBookmarks.collectAsStateWithLifecycle()
    val progressList by viewModel.allProgress.collectAsStateWithLifecycle()
    val todayAlerts by viewModel.todayAlerts.collectAsStateWithLifecycle()
    val systemTime by viewModel.systemTimeMillis.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Image Welcome Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = GreenDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("welcome_card")
            ) {
                Box(modifier = Modifier.height(180.dp)) {
                    // Try to load generated premium hero banner, with a fallback gradient if missing
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = "Noor Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, GreenDark.copy(alpha = 0.95f)),
                                    startY = 100f
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = "Assalamu Alaikum",
                            color = GoldAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            text = translate("Welcome to Noor al-Ilm", "እንኳን ወደ ኑር አል-ኢልም በሰላም መጡ"),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Serif
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = translate("Purity of intention is the foundation of sacred learning.", "ትክክለኛ ኒያ የእውቀት ሁሉ መሰረት ነው።"),
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Integrated Hijri calendar and active Devotional alerts
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = translate("Today's Sacred Triggers", "የዛሬው ቅዱስ ተግባሮች"),
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary,
                            fontSize = 16.sp
                        )
                        
                        // Small dynamic icon
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(GreenLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Fasting Alerts",
                                tint = GreenPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    if (todayAlerts.isNotEmpty()) {
                        Text(
                            text = translate("Recommended acts based on Islamic guidelines for today:", "በዛሬው ዕለት ለእናንተ የሚመከሩ ተግባራት፡"),
                            fontSize = 13.sp,
                            color = CharcoalDark,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        todayAlerts.forEach { alert ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GreenLight.copy(alpha = 0.5f))
                                    .border(0.5.dp, GreenPrimary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = alert,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GreenPrimary
                                )
                            }
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(GreenLight.copy(alpha = 0.3f))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = translate("Keep constant in your study routine! Today is a beautiful opportunity for extra Du'as and educational seek.", "በትምህርትዎ ላይ ይበርቱ! ዛሬ ለዱዓ እና ለእውቀት ፍለጋ መልካም እና ምርጥ አጋጣሚ ነው።"),
                                fontSize = 13.sp,
                                color = CharcoalDark,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = translate("Tip: Sunnah fasts occur every Monday & Thursday.", "ማስታወሻ፡ የሱና ፆም ሰኞ እና ሐሙስ ይገኛሉ።"),
                                fontSize = 11.sp,
                                color = GreenPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Simulated Travel Tool for testing calendar ticks
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = BorderColor)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = translate("Calendar Time Travel (Verify Hijri Clocks & Alerts):", "የቀን መቁጠሪያ ማስመሰያ (ሂጅሪ ሰዓቶች እና ማንቂያዎች):"),
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { viewModel.simulateDaysAhead(1) },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                        ) {
                            Text(translate("+1 Day", "+1 ቀን"), fontSize = 11.sp, color = Color.White)
                        }
                        Button(
                            onClick = { viewModel.simulateDaysAhead(4) },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                        ) {
                            Text(translate("+4 Days", "+4 ቀን"), fontSize = 11.sp, color = Color.White)
                        }
                        OutlinedButton(
                            onClick = { viewModel.resetSimulationTime() },
                            border = BorderStroke(1.dp, GreenPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                        ) {
                            Text(translate("Reset", "መልስ"), fontSize = 11.sp, color = GreenPrimary)
                        }
                    }
                }
            }
        }

        // Learning Milestones Progress Bar Row
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = translate("Overall Study Milestones", "አጠቃላይ የትምህርት ደረጃዎች"),
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val totalPossibleLessons = 100 * 70 // 100 courses with roughly 70 lessons each
                    val completedCount = progressList.size
                    val progressPercent = if (completedCount > 0) {
                        (completedCount.toFloat() / totalPossibleLessons.toFloat()) * 100f
                    } else 0f

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = translate("Lessons Mastered", "የቀሰሟቸው ትምህርቶች"),
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = translate("$completedCount / $totalPossibleLessons completed", "$completedCount / $totalPossibleLessons ተጠናቀዋል"),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalDark
                            )
                        }
                        // Circular progress representation
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(54.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = (progressPercent / 100f).coerceAtLeast(0.01f),
                                color = GoldAccent,
                                trackColor = GreenLight,
                                strokeWidth = 5.dp
                              )
                            Text(
                                text = String.format("%.2f%%", progressPercent),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GreenPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = (progressPercent / 100f).coerceIn(0f, 1f),
                        color = GoldAccent,
                        trackColor = GreenLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }
        }

        // Course Resume Bookmarks segment
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = translate("Resume Bookmarks", "ያቆሙበትን ይቀጥሉ"),
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                if (bookmarks.isNotEmpty()) {
                    bookmarks.take(3).forEach { bookmark ->
                        val matchingCourse = IslamicCourseProvider.allCourses.firstOrNull { it.id == bookmark.courseId }
                        if (matchingCourse != null) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, BorderColor),
                                colors = CardDefaults.cardColors(containerColor = CardBg),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.resumeBookmark(bookmark) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = matchingCourse.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = CharcoalDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${matchingCourse.category} • " + translate("Lesson", "ትምህርት") + " ${bookmark.lessonId}",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                        Text(
                                            text = translate("Ustadh: ", "መምህር፡ ") + bookmark.ustadhName,
                                            fontSize = 11.sp,
                                            color = GreenPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    
                                    // Elegant play action
                                    IconButton(
                                        onClick = { viewModel.resumeBookmark(bookmark) },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = GreenLight,
                                            contentColor = GreenPrimary
                                        ),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Resume play"
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "No bookmarks",
                                    tint = Color.LightGray,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = translate("No bookmarks found", "ምንም የተቀመጡ ትምህርቶች አልተገኙም"),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = translate("Start a course to automatically save bookmarks.", "ትምህርት ሲጀምሩ እዚህ በራስ-ሰር ይቀመጣሉ።"),
                                    fontSize = 11.sp,
                                    color = Color.LightGray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. COURSES / ACADEMICS SCREEN
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoursesScreen(viewModel: IslamicViewModel) {
    val selectedCourseState by viewModel.selectedCourse.collectAsStateWithLifecycle()
    val searchQuery by viewModel.courseSearchQuery.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.courseCategoryFilter.collectAsStateWithLifecycle()
    val allProgressState by viewModel.allProgress.collectAsStateWithLifecycle()

    val filteredCourses = remember(searchQuery, categoryFilter) {
        IslamicCourseProvider.allCourses.filter { course ->
            val matchesSearch = course.title.contains(searchQuery, ignoreCase = true) ||
                    course.description.contains(searchQuery, ignoreCase = true)
            val matchesCategory = categoryFilter == "All" || course.category.equals(categoryFilter, ignoreCase = true)
            matchesSearch && matchesCategory
        }
    }

    if (selectedCourseState != null) {
        CourseDetailScreen(viewModel, selectedCourseState!!)
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = translate("Explore 100 Islamic Courses", "100 የኢስላማዊ እውቀት ኮርሶች"),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = GreenDark,
                fontFamily = FontFamily.Serif
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Search Bar
            TextField(
                value = searchQuery,
                onValueChange = { viewModel.courseSearchQuery.value = it },
                placeholder = { Text(translate("Search Course Titles...", "ኮርሶችን ይፈልጉ...")) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "SearchIcon") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.courseSearchQuery.value = "" }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CardBg,
                    unfocusedContainerColor = CardBg,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = CharcoalDark,
                    unfocusedTextColor = CharcoalDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                    .testTag("course_search_bar")
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Horizontal Category Pills
            val categories = listOf("All", "Aqeedah", "Fiqh", "Hadith", "Seerah", "Tajweed", "Tafsir", "Adab", "Arabic", "History")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { category ->
                    val isSelected = category == categoryFilter
                    val categoryNameAm = when(category) {
                        "All" -> "ሁሉንም"
                        "Aqeedah" -> "አቂዳ"
                        "Fiqh" -> "ፊቅህ"
                        "Hadith" -> "ሐዲስ"
                        "Seerah" -> "ሲራ"
                        "Tajweed" -> "ተጅዊድ"
                        "Tafsir" -> "ተፍሲር"
                        "Adab" -> "አዳብ"
                        "Arabic" -> "ዓረብኛ"
                        "History" -> "ታሪክ"
                        else -> category
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isSelected) GreenPrimary else GreenLight)
                            .clickable { viewModel.courseCategoryFilter.value = category }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = translate(category, categoryNameAm),
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else GreenPrimary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Grid items mapping 100 courses safely
            LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("courses_grid")
            ) {
                items(filteredCourses, key = { it.id }) { course ->
                    val progressCount = allProgressState.count { it.courseId == course.id }
                    val progressFraction = progressCount.toFloat() / course.totalLessons.toFloat()

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectCourse(course) }
                    ) {
                        Column {
                            val coverImageRes = course.imageResId ?: R.drawable.img_generic_course
                            Image(
                                painter = painterResource(id = coverImageRes),
                                contentDescription = course.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.padding(12.dp)) {
                                // Category Badge
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(GoldAccent.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = course.category,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                }
                                Text(
                                    text = "${course.totalLessons} " + translate("Audios", "ኦዲዮዎች"),
                                    fontSize = 9.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = course.title,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = CharcoalDark,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.height(36.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = course.description,
                                fontSize = 11.sp,
                                maxLines = 2,
                                color = Color.Gray,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.height(30.dp)
                            )

                            // Local Progress Bar
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                LinearProgressIndicator(
                                    progress = progressFraction,
                                    color = GreenPrimary,
                                    trackColor = GreenLight,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${(progressFraction * 100).toInt()}%",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GreenPrimary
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

// Course details screen with Ustadh choice, lesson audios, pdf summaries and notes editor
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CourseDetailScreen(viewModel: IslamicViewModel, course: Course) {
    val activeUstadh by viewModel.selectedUstadh.collectAsStateWithLifecycle()
    val activeLesson by viewModel.selectedLesson.collectAsStateWithLifecycle()
    val allProgressState by viewModel.allProgress.collectAsStateWithLifecycle()
    val bookmarkedLessons = remember(allProgressState) {
        allProgressState.filter { it.courseId == course.id }.map { it.lessonId }.toSet()
    }

    // Dynamic lessons generation based on current Ustadh teaches selection
    val lessons = remember(course.id, activeUstadh?.name) {
        IslamicCourseProvider.getLessonsForCourse(course.id, activeUstadh?.name ?: "Unknown")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Back Navigation Button
        item {
            IconButton(
                onClick = { viewModel.clearSelectedCourse() },
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = GreenPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("All Courses", color = GreenPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // Exit to Catalog Button
        item {
            Row(modifier = Modifier.padding(bottom = 8.dp)) {
                OutlinedButton(
                    onClick = { viewModel.clearSelectedCourse() },
                    border = BorderStroke(1.dp, GreenPrimary),
                    modifier = Modifier.testTag("detail_back_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Return", tint = GreenPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Exit to Catalog", color = GreenPrimary)
                }
            }
        }

        // Course Header Overview CARD
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = GreenPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    val coverImageRes = course.imageResId ?: R.drawable.img_generic_course
                    Image(
                        painter = painterResource(id = coverImageRes),
                        contentDescription = course.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = course.category.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    Text(
                        text = course.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Serif
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = course.description,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Total Curriculum Size: ${course.totalLessons} lectures • ~${course.durationHours} hours study paths",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                }
            }
        }
    }

        // CHOOSE AN USTADH SEGMENT
        item {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                     text = "Select Teaching Ustadh for this Course:",
                     fontWeight = FontWeight.Bold,
                     color = GreenDark,
                     fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(course.teachers) { teacher ->
                        val isChosen = activeUstadh?.id == teacher.id
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = 1.5.dp,
                                color = if (isChosen) GoldAccent else Color(0xFFE2E8F0)
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isChosen) GreenLight else CardBg
                            ),
                            modifier = Modifier
                                .width(220.dp)
                                .clickable { viewModel.selectUstadh(teacher) }
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Draw placeholder arch-shaped avatar color
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(IslamicArchShape)
                                        .background(if (isChosen) GoldAccent else GreenPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = teacher.name.firstOrNull()?.toString() ?: "U",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = teacher.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = CharcoalDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = teacher.specialty,
                                        fontSize = 10.sp,
                                        color = Color.Gray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${teacher.rating} ★ Rating",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active details sub-dock / sticky drawer for Audio play, notes, and PDF chapters
        if (activeLesson != null) {
            item {
                ActiveLessonDockWidget(viewModel, activeLesson!!, activeUstadh?.name ?: "Ustadh")
            }
        }

        // AUDIO LECTURES HEADER
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Academy Lessons (${course.totalLessons})",
                    fontWeight = FontWeight.ExtraBold,
                    color = GreenPrimary,
                    fontSize = 15.sp
                )
                
                // Show completed fractions
                val completeCount = bookmarkedLessons.size
                Text(
                    text = "$completeCount / ${course.totalLessons} Completed",
                    fontSize = 11.sp,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Lessons scroll items
        items(lessons) { lesson ->
            val isCompleted = bookmarkedLessons.contains(lesson.id)
            val isSelected = activeLesson?.id == lesson.id

            Card(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) GreenPrimary else Color(0xFFF1F5F9)
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) GreenLight.copy(alpha = 0.5f) else CardBg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("lesson_item_${lesson.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Completed Checkbox
                    Checkbox(
                        checked = isCompleted,
                        onCheckedChange = { viewModel.toggleLessonCompletion(course.id, lesson.id, isCompleted) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = GreenPrimary,
                            uncheckedColor = Color.Gray
                        ),
                        modifier = Modifier.size(36.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(6.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Lesson ${lesson.id}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCompleted) Color.Gray else GoldAccent
                        )
                        Text(
                            text = lesson.title,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = CharcoalDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Duration",
                                tint = Color.Gray,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Duration: ${lesson.durationString} • Book: ${lesson.pdfBookName}",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    // Tappable Actions Launcher (Study / Play)
                    IconButton(
                        onClick = { viewModel.selectLesson(lesson) },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isSelected) GoldAccent else GreenPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Default.Edit else Icons.Default.PlayArrow,
                            contentDescription = "Study"
                        )
                    }
                }
            }
        }
    }
}

// STICKY FLOATING LESSON PLAYER, PDF GUIDE READER, AND NOTES PERSISTER
@Composable
fun ActiveLessonDockWidget(
    viewModel: IslamicViewModel,
    lesson: Lesson,
    ustadhName: String
) {
    val isPlayingState by viewModel.isPlaying.collectAsStateWithLifecycle()
    val progressState by viewModel.playbackProgress.collectAsStateWithLifecycle()
    val activeNoteText by viewModel.activeNoteText.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSavingNote.collectAsStateWithLifecycle()
    var isPdfReaderOpen by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, GoldAccent),
        colors = CardDefaults.cardColors(containerColor = GreenDark),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .testTag("active_lesson_panel")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "NOW STUDYING: LESSON ${lesson.id}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    Text(
                        text = lesson.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Mark Completion Quick Node
                Button(
                    onClick = { viewModel.markActiveLessonCompleted() },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("Seal complete", fontSize = 10.sp, color = GreenDark, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // AUDIO CONTROLS + PROGRESS SCRUBBER
            val progressFraction = progressState.toFloat() / lesson.durationSeconds.toFloat()
            Slider(
                value = progressState.toFloat(),
                onValueChange = { viewModel.seekAudio(it) },
                valueRange = 0f..lesson.durationSeconds.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = GoldAccent,
                    activeTrackColor = GoldAccent,
                    inactiveTrackColor = Color.LightGray.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Play / Pause round action
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.togglePlayPause() },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = GoldAccent,
                            contentColor = GreenDark
                        ),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlayingState) Icons.Default.Refresh else Icons.Default.PlayArrow,
                            contentDescription = "Play Control"
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPlayingState) "Streaming lecture..." else "Audio paused",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Play time tracks
                Text(
                    text = "${progressState / 60}:${String.format("%02d", progressState % 60)} / ${lesson.durationString}",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.White.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(12.dp))

            // PDF Lesson Book summary section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "PDF Book guide",
                        tint = GoldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Lessons PDF Manual Attachment:",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                        Text(
                            text = lesson.pdfBookName,
                            fontSize = 12.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedButton(
                    onClick = { isPdfReaderOpen = !isPdfReaderOpen },
                    border = BorderStroke(1.dp, GoldAccent),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccent),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(if (isPdfReaderOpen) "Hide Book" else "Read PDF", fontSize = 10.sp)
                }
            }

            // PDF Reader sheet simulation
            AnimatedVisibility(visible = isPdfReaderOpen) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, GoldAccent, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PDF DIGITIZED VIEWER - PAGE 1",
                            fontSize = 9.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(GreenPrimary)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("BOOKMARKED", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = lesson.pdfBookSummary,
                        fontSize = 12.sp,
                        color = CharcoalDark,
                        lineHeight = 18.sp,
                        fontFamily = FontFamily.Serif
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "• End of Document Section •",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.White.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(12.dp))

            // LOCAL STUDY NOTES CORNER
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Notes",
                    tint = GoldAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Personal Lecture Journal (Notes):",
                    fontSize = 11.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = activeNoteText,
                onValueChange = { viewModel.activeNoteText.value = it },
                placeholder = { Text("Write down key lessons, definitions and study plans...", fontSize = 12.sp, color = Color.Gray) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = CharcoalDark,
                    unfocusedTextColor = CharcoalDark,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .testTag("note_input_field")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = { viewModel.saveActiveNote() },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text(
                        text = if (isSaving) "Saving journal..." else "Save Lecture Note",
                        fontSize = 11.sp,
                        color = GreenDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ==========================================
// 3. DAILY TASBIH TRAINER (DEVOTIONS) SCREEN
// ==========================================
@Composable
fun DevotionalScreen(viewModel: IslamicViewModel) {
    val dhikrCounts by viewModel.allDhikrCounts.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = GreenPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = translate("DAILY DHIKR & TASBIH COUNTER", "የዕለት ተዕለት ዚክር እና ተስቢህ መቁጠሪያ"),
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = translate("Educational Devotion Room", "የመንፈሳዊ እውቀት እና ዚክር ማዕከል"),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Serif
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = translate(
                            "The Messenger of Allah (PBUH) said: 'The most beloved speech to Allah are four: SubhanAllah, Alhamdulillah, La ilaha illallah, and Allahu Akbar.' (Sahih Muslim)",
                            "የአላህ መልእክተኛ (ሰ.ዐ.ወ) እንዲህ ብለዋል፡ 'ከቃል ሁሉ ወደ አላህ ተወዳጅ የሆኑት አራት ናቸው፡ ሱብሀነላህ፣ አልሀምዱሊላህ፣ ላ ኢላሀ ኢለላህ፣ እና አላሁ አክበር።' (ሶሒሕ ሙስሊም)"
                        ),
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        items(dhikrCounts) { dhikr ->
            val progressFraction = (dhikr.count.toFloat() / dhikr.dailyGoal.toFloat()).coerceIn(0f, 1f)
            val localizedDhikrName = when(dhikr.dhikrName) {
                "SubhanAllah" -> translate("SubhanAllah", "ሱብሀነላህ")
                "Alhamdulillah" -> translate("Alhamdulillah", "አልሀምዱሊላህ")
                "La ilaha illallah" -> translate("La ilaha illallah", "ላ ኢላሃ ኢለላህ")
                "Allahu Akbar" -> translate("Allahu Akbar", "አላሁ አክበር")
                "Astaghfirullah" -> translate("Astaghfirullah", "አስተግፊሩላህ")
                else -> dhikr.dhikrName
            }
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dhikr_${dhikr.dhikrName}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = localizedDhikrName,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalDark,
                                fontSize = 14.sp
                            )
                            Text(
                                text = translate("Daily Goal: ${dhikr.dailyGoal} recitations", "የዕለት ግብ፡ ${dhikr.dailyGoal} ጊዜ"),
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        // Reset indicator
                        IconButton(
                            onClick = { viewModel.resetDhikr(dhikr.dhikrName) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Reset Beads",
                                tint = Color.LightGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Progress bead display
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(GreenLight)
                        ) {
                            Text(
                                text = "${dhikr.count}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GreenPrimary
                            )
                        }

                        // Increment trigger bead
                        Button(
                            onClick = { viewModel.incrementDhikr(dhikr.dhikrName) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = CircleShape,
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("count_btn_${dhikr.dhikrName.take(5)}")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Click Bead", tint = GreenDark)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(translate("Recite bead", "ተስቢህ ቁጠር"), fontWeight = FontWeight.Bold, color = GreenDark)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = progressFraction,
                        color = GoldAccent,
                        trackColor = GreenLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }
        }
    }
}

// ==========================================
// 4. CHARITY LIST FOR MASJID PROJECTS
// ==========================================
@Composable
fun CharityScreen(viewModel: IslamicViewModel) {
    val context = LocalContext.current
    var selectedProject by remember { mutableStateOf<MasjidProject?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = GreenPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = translate("SADAQAH JARIYAH CENTRE", "ሰደቃህ ጃሪያህ ማዕከል"),
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = translate("Masjid Building Charity Waqf", "ለመስጂድ ግንባታ የበጎ አድራጎት ዋቅፍ"),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Serif
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = translate(
                            "The Prophet Muhammad (PBUH) said: 'Whoever builds a Masjid for Allah, Allah will build for him a house in Paradise.' (Sahih Al-Bukhari)",
                            "ነቢዩ ሙሐመድ (ሰ.ዐ.ወ) እንዲህ ብለዋል፡ 'ለአላህ ሲል መስጂድን የገነባ ሰው፣ አላህ በጀነት ውስጥ መኖሪያ ቤት ይገነባለታል።' (ሶሒሕ አል-ቡኻሪ)"
                        ),
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        items(IslamicCourseProvider.charityProjects) { project ->
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.name,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalDark,
                                fontSize = 15.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Location",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = project.location,
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        // Urgent Tag
                        if (project.urgent) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFEF4444).copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = translate("URGENT NEED", "አስቸኳይ ድጋፍ"),
                                    color = Color(0xFFEF4444),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = project.description,
                        fontSize = 12.sp,
                        color = CharcoalDark.copy(alpha = 0.8f),
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress info
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = translate("Raised: \$", "የተሰበሰበ፡ \$") + String.format("%,.0f", project.raisedAmount),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary
                        )
                        Text(
                            text = translate("Target: \$", "ግብ፡ \$") + String.format("%,.0f", project.targetAmount),
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = project.progress,
                        color = GoldAccent,
                        trackColor = GreenLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { selectedProject = project },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(translate("Learn and Support Waqf", "መረጃ ያግኙና ይደግፉ"), color = Color.White)
                    }
                }
            }
        }
    }

    // Charity Donation Detail Modal Alert
    if (selectedProject != null) {
        val proj = selectedProject!!
        AlertDialog(
            onDismissRequest = { selectedProject = null },
            title = { Text(proj.name, color = GreenPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = translate(
                            "To participate in this noble Sadaqah Waqf building project, please follow these guidelines:",
                            "በዚህ ተወዳጅ የሰደቃ ዋቅፍ ግንባታ ፕሮጀክት ላይ ለመሳተፍ የሚከተሉትን መመሪያዎች ይከተሉ፡"
                        ),
                        fontSize = 13.sp,
                        color = CharcoalDark
                    )
                    HorizontalDivider(color = BorderColor)
                    Text(
                        text = translate("1. Direct Support Channels:", "1. በቀጥታ መደገፊያ መንገዶች፡"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = GoldAccent
                    )
                    Text(
                        text = translate(
                            "Please reach out to our audited financial administrator via official Telegram handle @Noor_Al_Jannah or the support hub sohih_hadith_amharic.",
                            "እባኮትን በቴሌግራም አድራሻችን @Noor_Al_Jannah ወይም በድጋፍ ማዕከላችን sohih_hadith_amharic በኩል የሂሳብ አስተዳዳሪያችንን ያነጋግሩ።"
                        ),
                        fontSize = 12.sp,
                        color = CharcoalDark
                    )
                    Text(
                        text = translate("2. Bank Details verification:", "2. የባንክ ዝርዝሮች ማረጋገጫ፡"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = GoldAccent
                    )
                    Text(
                        text = translate(
                            "Ensure you verify block receipts, transactions reference numbers, and building site images from our certified committee before making payments.",
                            "እባክዎን ክፍያዎችን ከመፈጸምዎ በፊት ደረሰኞችን ፣ የግብይት ቁጥሮችን እና የግንባታ ቦታውን ምስሎች በኮሚቴያችን በኩል ማረጋገጥዎን ያረጋግጡ።"
                        ),
                        fontSize = 12.sp,
                        color = CharcoalDark
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Open support handle directly
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/Noor_Al_Jannah"))
                        context.startActivity(intent)
                        selectedProject = null
                    }
                ) {
                    Text(translate("Telegram Coordinator", "በቴሌግራም አግኙን"), color = GoldAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedProject = null }) {
                    Text(translate("Close", "ዝጋ"), color = Color.Gray)
                }
            }
        )
    }
}

// ==========================================
// 5. OFFICIAL CONTACTS & GUIDELINES
// ==========================================
@Composable
fun ContactScreen(viewModel: IslamicViewModel) {
    val context = LocalContext.current
    val coroutine = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = GreenPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = translate("ACADEMY SUPPORT PORTAL", "የአካዳሚ ድጋፍ ፖርታል"),
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = translate("Noor al-Ilm Desk", "የኑር አል-ኢልም ድጋፍ መስመር"),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Serif
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = translate(
                            "Connect directly with our administrators and join our broadcast channel to receive daily lessons, authentic hadiths, and academic updates.",
                            "ዕለታዊ ትምህርቶችን፣ ትክክለኛ ሐዲሶችን እና አካዳሚያዊ መረጃዎችን ለማግኘት ከአስተዳዳሪዎቻችን ጋር በቀጥታ ይገናኙ እና የቴሌግራም ቻናላችንን ይቀላቀሉ።"
                        ),
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Contact Nodes
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = translate("Official Communication Handles", "ኦፊሴላዊ የመገናኛ አድራሻዎች"),
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Telegram Coordinator
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/Noor_Al_Jannah"))
                                context.startActivity(intent)
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .background(GreenLight.copy(alpha = 0.5f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(GreenPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Telegram", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = translate("Contact Telegram Coordinator", "ቴሌግራም አስተባባሪን ያነጋግሩ"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = CharcoalDark
                            )
                            Text(
                                text = translate("Username: @Noor_Al_Jannah", "ተጠቃሚ ስም: @Noor_Al_Jannah"),
                                fontSize = 11.sp,
                                color = GreenPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Telegram Broadcast Channel
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/sohih_hadith_amharic"))
                                context.startActivity(intent)
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .background(GreenLight.copy(alpha = 0.5f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(GoldAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = "Channel", tint = GreenDark)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = translate("Official Broadcast Channel", "ኦፊሴላዊ የቴሌግራም ቻናል"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = CharcoalDark
                            )
                            Text(
                                text = translate("Channel: @sohih_hadith_amharic", "ቻናል: @sohih_hadith_amharic"),
                                fontSize = 11.sp,
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Additional Important Islamic Learning Guidelines Feature (Adab)
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = translate("Islamic Guidelines for Seekers of Knowledge", "ለእውቀት ፈላጊዎች የሚመከሩ ኢስላማዊ መመሪያዎች (አዳብ)"),
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val guidelines = listOf(
                        Pair(
                            "Purification of Intention (Ikhlas): Learn solely for the sake of Allah and to remove ignorance from oneself.",
                            "ኒያን ማጥራት (ኢኽላስ)፡ እውቀትን ለአላህ ሲሉ ብቻ መማር እና ስንፍናን ከራስ ላይ ማስወገድ።"
                        ),
                        Pair(
                            "Respect for Instructors (Adab with Ustadhs): Give full attention and respect when listening to lessons.",
                            "መምህራንን ማክበር (ከኡስታዞች ጋር የሚኖር አዳብ)፡ ትምህርቶችን በሚያዳምጡበት ጊዜ ሙሉ ትኩረትና አክብሮት መስጠት።"
                        ),
                        Pair(
                            "Consistency (Istiqamah): Keep static milestones. Regular small lessons excel giant irregular batches.",
                            "ቀጣይነት (ኢስቲቃማህ)፡ በየቀኑ ጥቂትም ቢሆን ዘውትር መማር አልፎ አልፎ ከሚማሩት ትልቅ ክፍለ ጊዜ ይበልጣል።"
                        ),
                        Pair(
                            "Action upon knowledge (Amal): Act upon the wisdom you acquire to seal the blessings of learning.",
                            "በእውቀት መስራት (ዐመል)፡ የመማርን በረከት ለማግኘት የተማሩትን ጥበብ በተግባር ላይ ማዋል አስፈላጊ ነው።"
                        )
                    )

                    guidelines.forEachIndexed { index, guide ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${index + 1}.",
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldAccent,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = translate(guide.first, guide.second),
                                fontSize = 12.sp,
                                color = CharcoalDark,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
