package com.ridecrew.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ridecrew.app.ui.nav.AppRoot
import com.ridecrew.app.ui.theme.RideCrewTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Edge to edge with fully transparent system bars; the screen gradient draws behind them.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val container = (application as RideCrewApp).container
        setContent {
            RideCrewTheme {
                AppRoot(container)
            }
        }
    }
}
