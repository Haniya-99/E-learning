package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import com.example.ui.IslamicMainApp
import com.example.ui.IslamicViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    val viewModel = ViewModelProvider(this)[IslamicViewModel::class.java]
    
    setContent {
      val darkTheme by viewModel.darkThemeEnabled.collectAsState()
      MyApplicationTheme(darkTheme = darkTheme, dynamicColor = false) {
        IslamicMainApp(viewModel = viewModel)
      }
    }
  }
}
