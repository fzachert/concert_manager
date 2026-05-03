package com.example.concert.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.concert.ConcertViewModel
import com.example.concert.model.Concert
import java.util.*

@Composable
fun CalendarScreen(viewModel: ConcertViewModel) {
    val concerts by viewModel.concerts.collectAsState()
    val now = Calendar.getInstance()
    var selectedDayStart by remember { mutableStateOf<Long?>(null) }
    val context = LocalContext.current

    // Export: Create document, then write JSON
    val createLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            try {
                val json = com.example.concert.data.ExportImportUtils.toJson(concerts)
                context.contentResolver.openOutputStream(uri)?.use { os ->
                    OutputStreamWriter(os).use { it.write(json) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Import: Open document and read JSON
    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { ins ->
                    val reader = BufferedReader(InputStreamReader(ins))
                    val json = reader.readText()
                    val list = com.example.concert.data.ExportImportUtils.fromJson(json)
                    viewModel.importFromList(list) { }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Concerts") }, actions = {
                var expanded by remember { mutableStateOf(false) }
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "menu")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(onClick = {
                        // export
                        expanded = false
                        val name = "concerts_export_${System.currentTimeMillis()}.json"
                        createLauncher.launch(name)
                    }) { Text("Export JSON") }
                    DropdownMenuItem(onClick = {
                        // import
                        expanded = false
                        openLauncher.launch(arrayOf("application/json", "text/*"))
                    }) { Text("Import JSON") }
                }
            })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                // open add dialog for today
                selectedDayStart = startOfDayMillis(now.timeInMillis)
            }) { Text("+") }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            MonthCalendar(
                year = now.get(Calendar.YEAR),
                month = now.get(Calendar.MONTH),
                concerts = concerts
            ) { dayStart ->
                selectedDayStart = dayStart
            }
        }
    }

    if (selectedDayStart != null) {
        val dayStart = selectedDayStart!!
        val dayEnd = dayStart + 24 * 60 * 60 * 1000 - 1
        val dayConcerts = concerts.filter { it.dateMillis in dayStart..dayEnd }

        DayConcertsDialog(
            dayStart = dayStart,
            concerts = dayConcerts,
            onDismiss = { selectedDayStart = null },
            onAdd = { concert ->
                viewModel.insert(concert) { viewModel.refreshAll() }
            },
            onDelete = { concert ->
                viewModel.delete(concert) { viewModel.refreshAll() }
            },
            onToggleAttending = { concert ->
                val toggled = concert.copy(attending = !concert.attending)
                viewModel.update(toggled) { viewModel.refreshAll() }
            },
            onEditRequested = { concert ->
                // open edit dialog for the requested concert
                selectedEditConcert = concert
            }
        )
    }

    var selectedEditConcert by remember { mutableStateOf<com.example.concert.model.Concert?>(null) }

    if (selectedEditConcert != null) {
        val toEdit = selectedEditConcert!!
        EditConcertDialog(concert = toEdit, onDismiss = { selectedEditConcert = null }, onSave = { updated ->
            viewModel.update(updated) { viewModel.refreshAll(); selectedEditConcert = null }
        })
    }
}

fun startOfDayMillis(timeMillis: Long): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = timeMillis
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

