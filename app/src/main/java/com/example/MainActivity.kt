package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ClockViewModel
import com.example.ui.MonkeyClockScreen
import com.example.ui.theme.MonkeyOClockTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MonkeyOClockTheme {
        val clockViewModel: ClockViewModel = viewModel()
        MonkeyClockScreen(viewModel = clockViewModel)
      }
    }
  }
}
