package com.example.concert.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.concert.model.Concert
import java.util.*

@Composable
fun MonthCalendar(year: Int, month: Int, concerts: List<Concert>, onDayClick: (Long) -> Unit) {
    val cal = Calendar.getInstance()
    cal.set(Calendar.YEAR, year)
    cal.set(Calendar.MONTH, month)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)

    val firstDayWeek = cal.get(Calendar.DAY_OF_WEEK) // 1 = Sunday
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    // map concerts to day-start millis
    val map = mutableMapOf<Long, MutableList<Concert>>()
    concerts.forEach { c ->
        val dstart = startOfDay(c.dateMillis)
        map.getOrPut(dstart) { mutableListOf() }.add(c)
    }

    val totalCells = ((firstDayWeek - 1) + daysInMonth)

    Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        // Weekday header
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("Sun","Mon","Tue","Wed","Thu","Fri","Sat").forEach { wd ->
                Text(wd, modifier = Modifier.weight(1f), maxLines = 1)
            }
        }

        LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.heightIn(min = 200.dp)) {
            // leading blanks
            items((0 until totalCells).toList()) { idx ->
                val dayNumber = idx - (firstDayWeek - 2)
                if (dayNumber <= 0) {
                    Box(modifier = Modifier.size(48.dp)) { }
                } else {
                    val dayCal = Calendar.getInstance()
                    dayCal.set(Calendar.YEAR, year)
                    dayCal.set(Calendar.MONTH, month)
                    dayCal.set(Calendar.DAY_OF_MONTH, dayNumber)
                    dayCal.set(Calendar.HOUR_OF_DAY, 0)
                    dayCal.set(Calendar.MINUTE, 0)
                    dayCal.set(Calendar.SECOND, 0)
                    dayCal.set(Calendar.MILLISECOND, 0)
                    val dayStart = dayCal.timeInMillis
                    val has = map[dayStart]?.isNotEmpty() == true

                    Card(modifier = Modifier
                        .padding(4.dp)
                        .size(48.dp)
                        .clickable { onDayClick(dayStart) }) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(dayNumber.toString())
                                if (has) Box(modifier = Modifier
                                    .size(6.dp)
                                    .background(Color.Red)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun startOfDay(timeMillis: Long): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = timeMillis
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}
