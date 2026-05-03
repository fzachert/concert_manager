package com.example.concert.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.concert.model.Concert
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DayConcertsDialog(
    dayStart: Long,
    concerts: List<Concert>,
    onDismiss: () -> Unit,
    onAdd: (Concert) -> Unit,
    onDelete: (Concert) -> Unit,
    onToggleAttending: (Concert) -> Unit,
    onEditRequested: (Concert) -> Unit
) {
    val sdf = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(sdf.format(Date(dayStart))) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (concerts.isEmpty()) {
                    Text("No concerts on this day")
                } else {
                    LazyColumn(modifier = Modifier.heightIn(200.dp)) {
                        items(concerts) { c ->
                            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(c.venue)
                                    Text(c.bands.joinToString(", "))
                                }
                                Column {
                                        val timeFmt = java.text.SimpleDateFormat("HH:mm z", java.util.Locale.getDefault())
                                        val tz = java.util.TimeZone.getTimeZone(c.timezoneId ?: java.util.TimeZone.getDefault().id)
                                        timeFmt.timeZone = tz
                                        Text(if (c.attending) "Going - ${timeFmt.format(java.util.Date(c.dateMillis))}" else "Saved - ${timeFmt.format(java.util.Date(c.dateMillis))}")
                                        Row {
                                            TextButton(onClick = { onToggleAttending(c) }) { Text("Toggle") }
                                            TextButton(onClick = { onEditRequested(c) }) { Text("Edit") }
                                            TextButton(onClick = { onDelete(c) }) { Text("Delete") }
                                        }
                                    }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val c = Concert(
                    dateMillis = dayStart,
                    attending = false,
                    venue = "",
                    genre = "",
                    bands = emptyList(),
                    platform = null,
                    ticketLink = null,
                    infoLink = null,
                    timezoneId = java.util.TimeZone.getDefault().id
                )
                onAdd(c)
            }) { Text("Add Concert") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
