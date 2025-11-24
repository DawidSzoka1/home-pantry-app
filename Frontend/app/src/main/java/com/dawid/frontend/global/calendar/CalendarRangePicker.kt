import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import java.util.*
import com.dawid.frontend.R
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarRangePicker(
    modifier: Modifier = Modifier,
    initialStart: LocalDate? = null,
    initialEnd: LocalDate? = null,
    onTempRangeSelected: (start: LocalDate?, end: LocalDate?) -> Unit
) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var startDate by remember { mutableStateOf(initialStart) }
    var endDate by remember { mutableStateOf(initialEnd) }

// Stały rozmiar siatki 6 wierszy x 7 dni
    val totalRows = 6
    val totalCols = 7
    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOfMonth = currentMonth.atDay(1)
    val firstDayOfWeek = (firstDayOfMonth.dayOfWeek.value + 6) % 7// Monday = 1
    val weekDays = listOf(
        stringResource(R.string.day_mon),
        stringResource(R.string.day_tue),
        stringResource(R.string.day_wed),
        stringResource(R.string.day_thu),
        stringResource(R.string.day_fri),
        stringResource(R.string.day_sat),
        stringResource(R.string.day_sun)
    )

    Column(modifier = modifier.padding(8.dp)) {
        // Nagłówek z możliwością wyboru miesiąca i roku
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                Text(
                    "<",
                    color = CustomFrontendTheme.colors.accent
                )
            }

            // Klikalny miesiąc/rok
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {

            }) {
                Text(
                    text = "${
                        currentMonth.month.getDisplayName(
                            java.time.format.TextStyle.FULL,
                            Locale.getDefault()
                        )
                    } ${currentMonth.year}",
                    fontWeight = FontWeight.Bold,
                    color = CustomFrontendTheme.colors.defaultText
                )
            }

            TextButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                Text(
                    ">",
                    color = CustomFrontendTheme.colors.accent
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Weekday labels
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            weekDays.forEach { day ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        day,
                        fontWeight = FontWeight.SemiBold,
                        color = CustomFrontendTheme.colors.defaultText
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        Column {
            for (row in 0 until totalRows) {
                Row(Modifier.fillMaxWidth()) {
                    for (col in 0 until totalCols) {
                        val cellIndex = row * totalCols + col
                        val dayNumber = cellIndex - firstDayOfWeek + 1
                        if (dayNumber in 1..daysInMonth) {
                            val date = currentMonth.atDay(dayNumber)
                            val isSelected =
                                startDate != null && endDate != null && date >= startDate!! && date <= endDate!!
                            val isStart = date == startDate
                            val isEnd = date == endDate

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .background(
                                        color = when {
                                            isStart || isEnd -> CustomFrontendTheme.colors.accent
                                            isSelected -> CustomFrontendTheme.colors.accent.copy(
                                                alpha = 0.3f
                                            )

                                            else -> Color.Transparent
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        if (startDate == null || (startDate != null && endDate != null)) {
                                            startDate = date
                                            endDate = null
                                        } else {
                                            if (date < startDate!!) startDate = date
                                            else endDate = date
                                        }
                                        if (startDate != null && endDate != null)
                                            onTempRangeSelected(startDate, endDate)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNumber.toString(),
                                    color = if (isStart || isEnd) Color.White else CustomFrontendTheme.colors.defaultText,
                                    fontWeight = if (isStart || isEnd) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
