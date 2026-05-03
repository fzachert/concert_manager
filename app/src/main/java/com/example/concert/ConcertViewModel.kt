package com.example.concert

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.concert.data.AppDatabase
import com.example.concert.model.Concert
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ConcertViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val dao = db.concertDao()

    private val _concerts = MutableStateFlow<List<Concert>>(emptyList())
    val concerts: StateFlow<List<Concert>> = _concerts

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            _concerts.value = dao.getAll()
        }
    }

    fun insert(concert: Concert, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            dao.insert(concert)
            refreshAll()
            onDone?.invoke()
        }
    }

    fun update(concert: Concert, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            dao.update(concert)
            refreshAll()
            onDone?.invoke()
        }
    }

    fun delete(concert: Concert, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            dao.delete(concert)
            refreshAll()
            onDone?.invoke()
        }
    }

    fun importFromList(concerts: List<Concert>, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            // insert each concert; reset id to 0 to let Room assign new ids
            concerts.forEach { c ->
                val toInsert = c.copy(id = 0)
                dao.insert(toInsert)
            }
            refreshAll()
            onDone?.invoke()
        }
    }
}
