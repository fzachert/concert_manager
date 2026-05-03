package com.example.concert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.concert.ui.CalendarScreen

class MainActivity : ComponentActivity() {
    private val vm: ConcertViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalendarScreen(viewModel = vm)
        }
    }
}
