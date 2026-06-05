package com.cshubh.glancewidgettry

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import java.time.format.TextStyle as CalendarTextStyle

class YearCalendarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        provideContent {
            YearCalendarLayout(today)
        }
    }
}

@Composable
fun YearCalendarLayout(today: LocalDate) {
    val currentYear = today.year

    // Define adaptive colors for the widget background
    val widgetBackground = ColorProvider(
        day = Color.White, night = Color(0xFF1E1E1E) // Dark gray for night mode
    )

    // Adaptive text color (Black in day, White in night)
    val adaptiveTextColor = ColorProvider(day = Color.Black, night = Color.White)

    Column(
        modifier = GlanceModifier.fillMaxSize()
            .background(widgetBackground) // Solid, adaptive background
            .padding(12.dp),
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        // Wrap the header in a Row so they sit side-by-side
        Row(
            modifier = GlanceModifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            // The Year Header
            Text(
                text = currentYear.toString(), style = TextStyle(
                    color = adaptiveTextColor, fontSize = 20.sp, fontWeight = FontWeight.Bold
                )
            )

            // The Refresh Button
            Text(
                text = "  🔄", // Added spaces so it isn't completely flush with the year
                style = TextStyle(fontSize = 14.sp),
                modifier = GlanceModifier.clickable(actionRunCallback<RefreshCalendarAction>())
            )
        }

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
                        RenderMonth(
                            year = currentYear,
                            month = monthValue,
                            today = today,
                            textColor = adaptiveTextColor
                        )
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
        day = Color.LightGray, night = Color.DarkGray
    )

    // Month Label
    Text(
        text = monthName.uppercase(), style = TextStyle(
            color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold
        ), modifier = GlanceModifier.padding(bottom = 4.dp)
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
                        text = day, style = TextStyle(
                            color = textColor, fontSize = 8.sp, fontWeight = FontWeight.Medium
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
                        GlanceModifier.defaultWeight().background(Color.Transparent)
                    }

                    Column(
                        modifier = cellModifier,
                        horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                    ) {
                        if ((week == 0 && dayOfWeek < firstDayOfWeek) || currentDay > daysInMonth) {
                            Text(text = " ", style = TextStyle(fontSize = 8.sp))
                        } else {
                            Text(
                                text = currentDay.toString(), style = TextStyle(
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


class RefreshCalendarAction : ActionCallback {
    override suspend fun onAction(
        context: Context, glanceId: GlanceId, parameters: ActionParameters
    ) {
        // This tells Android to recalculate and redraw every instance of your widget
        YearCalendarWidget().updateAll(context)
    }
}
