package com.example.concert.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.concert.model.Concert
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EditConcertDialog(concert: Concert, onDismiss: () -> Unit, onSave: (Concert) -> Unit) {
    var venue by remember { mutableStateOf(concert.venue) }
    var genre by remember { mutableStateOf(concert.genre) }
    var bandsText by remember { mutableStateOf(concert.bands.joinToString(", ")) }
    var attending by remember { mutableStateOf(concert.attending) }
    var platform by remember { mutableStateOf(concert.platform ?: "") }
    var ticketLink by remember { mutableStateOf(concert.ticketLink ?: "") }
    var infoLink by remember { mutableStateOf(concert.infoLink ?: "") }
    var dateMillis by remember { mutableStateOf(concert.dateMillis) }
    var timezoneId by remember { mutableStateOf(concert.timezoneId ?: TimeZone.getDefault().id) }

    val context = LocalContext.current
    val sdf = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())

    fun showDatePicker(initialMillis: Long) {
        val cal = Calendar.getInstance().apply { timeInMillis = initialMillis }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH)
        val d = cal.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(context, { _, year, month, dayOfMonth ->
            val c = Calendar.getInstance()
            c.set(Calendar.YEAR, year)
            c.set(Calendar.MONTH, month)
            c.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            // preserve time-of-day
            val prev = Calendar.getInstance().apply { timeInMillis = dateMillis }
            c.set(Calendar.HOUR_OF_DAY, prev.get(Calendar.HOUR_OF_DAY))
            c.set(Calendar.MINUTE, prev.get(Calendar.MINUTE))
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
            dateMillis = c.timeInMillis
        }, y, m, d).show()
    }

    fun showTimePicker(initialMillis: Long) {
        val cal = Calendar.getInstance().apply { timeInMillis = initialMillis }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)

        TimePickerDialog(context, { _, h, min ->
            val c = Calendar.getInstance()
            c.timeInMillis = dateMillis
            c.set(Calendar.HOUR_OF_DAY, h)
            c.set(Calendar.MINUTE, min)
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
            dateMillis = c.timeInMillis
        }, hour, minute, true).show()
    }

    var showTzPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Concert") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = venue, onValueChange = { venue = it }, label = { Text("Venue") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Genre") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                OutlinedTextField(value = bandsText, onValueChange = { bandsText = it }, label = { Text("Bands (comma separated)") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                    Checkbox(checked = attending, onCheckedChange = { attending = it })
                    Text("Attending", modifier = Modifier.padding(start = 8.dp))
                }
                OutlinedTextField(value = platform, onValueChange = { platform = it }, label = { Text("Platform (ticket seller)") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                OutlinedTextField(value = ticketLink, onValueChange = { ticketLink = it }, label = { Text("Ticket link (optional)") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                OutlinedTextField(value = infoLink, onValueChange = { infoLink = it }, label = { Text("Info link (optional)") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))

                // Date & time picker row
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Date: ${sdf.format(Date(dateMillis))}")
                        val timeFmt = java.text.SimpleDateFormat("HH:mm", Locale.getDefault())
                        Text(text = "Time: ${timeFmt.format(Date(dateMillis))}")
                        Text(text = "Timezone: $timezoneId")
                    }
                    Column {
                        TextButton(onClick = { showDatePicker(dateMillis) }) { Text("Change date") }
                        TextButton(onClick = { showTimePicker(dateMillis) }) { Text("Change time") }
                        TextButton(onClick = { showTzPicker = true }) { Text("Change timezone") }
                    }
                }

                if (showTzPicker) {
                    TimezonePickerDialog(initial = timezoneId, onSelect = { tz -> timezoneId = tz; showTzPicker = false }, onDismiss = { showTzPicker = false })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val updated = concert.copy(
                    dateMillis = dateMillis,
                    venue = venue,
                    genre = genre,
                    bands = bandsText.split(',').map { it.trim() }.filter { it.isNotEmpty() },
                    attending = attending,
                    platform = if (platform.isBlank()) null else platform,
                    ticketLink = if (ticketLink.isBlank()) null else ticketLink,
                    infoLink = if (infoLink.isBlank()) null else infoLink,
                    timezoneId = timezoneId
                )
                onSave(updated)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun TimezonePickerDialog(initial: String, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val all = remember { TimeZone.getAvailableIDs().toList() }
    val filtered = remember(query) { if (query.isBlank()) all else all.filter { it.contains(query, ignoreCase = true) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Timezone") },
        text = {
            Column {
                OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Search") }, modifier = Modifier.fillMaxWidth())
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(filtered) { id ->
                        ListItem(text = { Text(id) }, modifier = Modifier.clickable { onSelect(id) })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

