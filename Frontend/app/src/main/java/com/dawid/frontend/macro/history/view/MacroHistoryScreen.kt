package com.dawid.frontend.macro.history.view

import CalendarRangePicker
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.format.DateTimeFormatter


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MacroHistoryScreen(navController: NavController) {
    var startDate by remember { mutableStateOf(LocalDate.now().minusDays(7)) }
    var endDate by remember { mutableStateOf(LocalDate.now()) }
    var showCalendarDialog by remember { mutableStateOf(false) }
    val dayMonthFormat = DateTimeFormatter.ofPattern("dd, MMM")
    val fullDateFormat = DateTimeFormatter.ofPattern("dd MMM yyyy")
    var selectedTab by remember { mutableStateOf("list") } // "list" lub "chart"
    BaseScreen(
        navController = navController,
        content = { modifier ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(CustomFrontendTheme.colors.background)
                    .verticalScroll(rememberScrollState())
            ) {

                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(12.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        Modifier
                            .weight(1f)
                            .background(
                                CustomFrontendTheme.colors.background,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Początek",
                            fontSize = 12.sp,
                            color = CustomFrontendTheme.colors.defaultText
                        )
                        Text(
                            "${startDate.format(fullDateFormat)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CustomFrontendTheme.colors.defaultText
                        )
                    }

                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = CustomFrontendTheme.colors.accent
                    )

                    Column(
                        Modifier
                            .weight(1f)
                            .background(
                                CustomFrontendTheme.colors.background,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Koniec",
                            fontSize = 12.sp,
                            color = CustomFrontendTheme.colors.defaultText
                        )
                        Text(
                            "${endDate.format(fullDateFormat)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CustomFrontendTheme.colors.defaultText
                        )
                    }

                    IconButton(
                        onClick = {
                            showCalendarDialog = true
                        },
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(40.dp)
                            .background(
                                CustomFrontendTheme.colors.accent.copy(alpha = 0.2f),
                                RoundedCornerShape(10.dp)
                            )
                    ) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = CustomFrontendTheme.colors.accent
                        )
                    }
                }
                if (showCalendarDialog) { // Tymczasowe daty dla podglądu w kalendarzu
                    var tempStart by remember { mutableStateOf(startDate) }
                    var tempEnd by remember { mutableStateOf(endDate) }
                    AlertDialog(
                        onDismissRequest = { showCalendarDialog = false },
                        title = {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = "Wybierz zakres dat",
                                    color = CustomFrontendTheme.colors.defaultText,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = tempStart?.toString() ?: "--",
                                        color = CustomFrontendTheme.colors.textSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = " - ",
                                        color = CustomFrontendTheme.colors.textSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Normal
                                    )
                                    Text(
                                        text = tempEnd?.toString() ?: "--",
                                        color = CustomFrontendTheme.colors.textSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        },
                        containerColor = CustomFrontendTheme.colors.itemCard,
                        text = {
                            CalendarRangePicker(
                                initialStart = tempStart,
                                initialEnd = tempEnd,
                                onTempRangeSelected = { s, e ->
                                    tempStart = s
                                    tempEnd = e
                                },
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                startDate = tempStart
                                endDate = tempEnd
                                showCalendarDialog = false
                            }) { Text("OK", color = CustomFrontendTheme.colors.accent) }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                showCalendarDialog = false
                            }) { Text("Anuluj", color = CustomFrontendTheme.colors.accent) }
                        }
                    )
                }
                // Main chart card
                Column(
                    Modifier
                        .padding(horizontal = 16.dp)
                        .background(Color.Transparent)
                        .border(
                            1.dp,
                            CustomFrontendTheme.colors.itemCard,
                            RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp)
                ) {

                    // Header row
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Podsumowanie okresu",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = CustomFrontendTheme.colors.defaultText
                            )
                            Text(
                                "${startDate.format(dayMonthFormat)} - ${
                                    endDate.format(
                                        dayMonthFormat
                                    )
                                }",
                                fontSize = 14.sp,
                                color = CustomFrontendTheme.colors.textSecondary
                            )
                        }

                        Row(
                            Modifier
                                .background(
                                    CustomFrontendTheme.colors.itemCard,
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.List,
                                contentDescription = "List view",
                                tint = if (selectedTab == "list") CustomFrontendTheme.colors.accent else CustomFrontendTheme.colors.textSecondary,
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        if (selectedTab == "list") CustomFrontendTheme.colors.accent.copy(
                                            alpha = 0.3f
                                        ) else Color.Transparent,
                                        RoundedCornerShape(100)
                                    )
                                    .clickable { selectedTab = "list" }
                                    .padding(4.dp)
                            )

                            Spacer(Modifier.width(8.dp))

                            Icon(
                                Icons.Default.BarChart,
                                contentDescription = "Chart view",
                                tint = if (selectedTab == "chart") CustomFrontendTheme.colors.accent else CustomFrontendTheme.colors.textSecondary,
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        if (selectedTab == "chart") CustomFrontendTheme.colors.accent.copy(
                                            alpha = 0.3f
                                        ) else Color.Transparent,
                                        RoundedCornerShape(100)
                                    )
                                    .clickable { selectedTab = "chart" }
                                    .padding(4.dp)
                            )

                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    when (selectedTab) {
                        "list" ->
                            ListChart()

                        "chart" ->
                            NutritionChart(
                                proteinData = listOf(125f, 110f, 140f, 130f, 120f),
                                fatData = listOf(70f, 60f, 80f, 75f, 65f),
                                carbsData = listOf(200f, 180f, 210f, 190f, 220f),
                                startDate = startDate,
                                endDate = endDate,

                                )

                    }

                }
                Spacer(Modifier.height(16.dp))
                // Popular meals
                Text(
                    "Najpopularniejsze w tym tygodniu",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = CustomFrontendTheme.colors.defaultText,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                PopularMealsList(
                    CustomFrontendTheme.colors.itemCard,
                    CustomFrontendTheme.colors.defaultText,
                    CustomFrontendTheme.colors.textSecondary
                )
            }
        },
        topBar = {
            SimpleTopBar(title = "Macro history", navController = navController)
        },
    )
}


@Composable
fun PopularMealsList(border: Color, text: Color, textSecond: Color) {
    Column(modifier = Modifier.padding(16.dp)) {
        val meals = listOf(
            Triple(
                "Sałatka z kurczakiem i awokado", "Spożyto 3 razy",
                "https://lh3.googleusercontent.com/aida-public/AB6AXuByKsABQAFFNWPU4cs9KdzzI14Wmu1IWwxZecwdGCl5lO2imxDiYt6XCOOKxZCQpasBXtH_QS3K82XE68XTczJzROnK8tUhquMJchx41IKxfiAX62Um8_JmrSzpQxJQHD_UlvBjSgNmB4Xg07EiFu3u1KqWxK43gwSTGx_EhjUMa46Zgtvv9_66Z6WLxI-qc5Php_-scfTo6Jf-snh4JB_wXec8oCvHDmW3Whotd_4AErUeRlJpnGa23f7W2D8_YtFBFE9rztesmztH"
            ),
            Triple(
                "Omlet z warzywami", "Spożyto 2 razy",
                "https://lh3.googleusercontent.com/aida-public/AB6AXuAsRtJ-jKatQYtFSFGA64qbUR6OnXSgknAK1KQetg5ej72cQaV8HK4J4w9zlKYtMcAjL5ypsKG9N-lUHw6kTPPcZ_4r4bIfoDBSad8fwDTdT_fxE_gM5L0SmN8OxgsFiLSF8SSjLMvLFYDpdbpO45acJmSeWcQwuttmxLYOSpHRkiisicSKoHqSKSvI1LORhfmWcs7h3pbTysJkHcYJc77WMcJd-aSmgCCG50QPczaRuYsAdCADyT51l9gNonMaiEEm-LvJFcY6Sl4u"
            ),
            Triple(
                "Owsianka proteinowa", "Spożyto 2 razy",
                "https://lh3.googleusercontent.com/aida-public/AB6AXuCzP0mTk4CFcVd8ReSpBcj65YbGospJeFb4wz13TTEN9gkM2Lc5NKr8RwkngFkbMKXnJBpl84qKNIj6G6hxb8NH7QtQAeIkBUOPzzACZnPaZuBziECck4iDYvWwBp9woIf8BVvVXTFBykm2ulN5g4gOKH_gnutISbrzjBFrqY_uMBgGVn-zfcBYOEYd-b8ZiZepWlOgHL22VuHBjOfcQIkqxbVcdGWtXkjjSVNX9IhLOgrDqZTQ9y0QvA79idaUCZKLqa2dlQPe2Eil"
            )
        )

        meals.forEach { (title, subtitle, image) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, border, RoundedCornerShape(12.dp))
                    .padding(12.dp)
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = image,
                    contentDescription = null,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = text, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, color = textSecond, fontSize = 13.sp)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = textSecond)
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
