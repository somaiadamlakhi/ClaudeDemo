package com.blueray.claudedemo

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.blueray.claudedemo.ui.nav.TodoNavHost
import com.blueray.claudedemo.ui.theme.ClaudeDemoTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClaudeDemoTheme {
                TodoNavHost()
            }
        }
    }
}
