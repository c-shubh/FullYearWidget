package com.cshubh.glancewidgettry

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle as CalendarTextStyle
import java.util.Locale

class YearCalendarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            YearCalendarLayout()
        }
    }
}

@Composable
fun YearCalendarLayout() {
    val today = LocalDate.now()
    val currentYear = today.year

    // Define adaptive colors for the widget background
    val widgetBackground = ColorProvider(
        day = Color.White,
        night = Color(0xFF1E1E1E) // Dark gray for night mode
    )

    // Adaptive text color (Black in day, White in night)
    val adaptiveTextColor = ColorProvider(day = Color.Black, night = Color.White)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(widgetBackground) // Solid, adaptive background
            .padding(12.dp),
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        // Year Header
        Text(
            text = currentYear.toString(),
            style = TextStyle(
                color = adaptiveTextColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = GlanceModifier.padding(bottom = 8.dp)
        )

        for (quarter in 0 until 4) {
            Row(
                modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                verticalAlignment = Alignment.Vertical.Top
            ) {
                for (monthOffset in 1..3) {
                    val monthValue = (quarter * 3) + monthOffset

                    Column(
                        modifier = GlanceModifier.defaultWeight().padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                    ) {
                        RenderMonth(year = currentYear, month = monthValue, today = today, textColor = adaptiveTextColor)
                    }
                }
            }
        }
    }
}

@Composable
fun RenderMonth(year: Int, month: Int, today: LocalDate, textColor: ColorProvider) {
    val yearMonth = YearMonth.of(year, month)
    val monthName = yearMonth.month.getDisplayName(CalendarTextStyle.SHORT, Locale.getDefault())
    val isCurrentMonth = (year == today.year && month == today.monthValue)

    // Adaptive color for the "Today" highlight block
    val highlightColor = ColorProvider(
        day = Color.LightGray,
        night = Color.DarkGray
    )

    // Month Label
    Text(
        text = monthName.uppercase(),
        style = TextStyle(
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        ),
        modifier = GlanceModifier.padding(bottom = 4.dp)
    )

    Column(modifier = GlanceModifier.fillMaxWidth()) {

        // Days of Week Header
        Row(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 2.dp)) {
            val daysOfWeek = listOf("M", "T", "W", "T", "F", "S", "S")
            daysOfWeek.forEach { day ->
                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                ) {
                    Text(
                        text = day,
                        style = TextStyle(
                            color = textColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }

        val firstDayOfWeek = yearMonth.atDay(1).dayOfWeek.value - 1
        val daysInMonth = yearMonth.lengthOfMonth()
        var currentDay = 1

        for (week in 0 until 6) {
            Row(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 2.dp)) {
                for (dayOfWeek in 0 until 7) {
                    val isToday = isCurrentMonth && currentDay == today.dayOfMonth

                    // Apply adaptive highlight if it is today
                    val cellModifier = if (isToday && currentDay <= daysInMonth) {
                        GlanceModifier.defaultWeight().background(highlightColor)
                    } else {
                        GlanceModifier.defaultWeight()
                    }

                    Column(
                        modifier = cellModifier,
                        horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                    ) {
                        if ((week == 0 && dayOfWeek < firstDayOfWeek) || currentDay > daysInMonth) {
                            Text(text = " ", style = TextStyle(fontSize = 8.sp))
                        } else {
                            Text(
                                text = currentDay.toString(),
                                style = TextStyle(
                                    color = textColor,
                                    fontSize = 8.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                            currentDay++
                        }
                    }
                }
            }
        }
    }
}