package com.bancodemo.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bancodemo.app.data.demo.DemoLaunchOptions
import com.bancodemo.app.ui.navigation.BancoDemoApp
import com.bancodemo.app.ui.theme.BancoDemoTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as BancoDemoApplication).container
        if (container.demoToolsEnabled && savedInstanceState == null) {
            DemoLaunchOptions.apply(intent?.extras, container.demoSettings)
        }

        setContent {
            BancoDemoTheme {
                BancoDemoApp(container)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val container = (application as BancoDemoApplication).container
        if (container.demoToolsEnabled) {
            DemoLaunchOptions.apply(intent.extras, container.demoSettings)
        }
    }
}
