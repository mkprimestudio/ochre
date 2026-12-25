package app.ochre

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import app.ochre.ui.FamilyTheme
import app.ochre.ui.OchreApp

/** Ochre's accent: a burnt amber, one of the family's accents. */
val OchreAccent = androidx.compose.ui.graphics.Color(0xFFA2571C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            FamilyTheme(accent = OchreAccent) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    OchreApp(accent = OchreAccent)
                }
            }
        }
    }
}
