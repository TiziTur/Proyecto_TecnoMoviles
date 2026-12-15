// Única Activity de la app. Aplica el tema y muestra el mapa de navegación.
package com.undef.superahorroturina

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.undef.superahorroturina.data.local.SettingsDataStore
import com.undef.superahorroturina.ui.navigation.NavGraph
import com.undef.superahorroturina.ui.theme.SuperAhorroTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

// Hereda de FragmentActivity porque lo necesita el cartel que pide la huella.
@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject lateinit var settingsDataStore: SettingsDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Es true cuando se abrió la app tocando una notificación de ahorro.
        val openPrices = intent.getBooleanExtra(EXTRA_OPEN_PRICES, false)

        setContent {
            val isDarkMode by settingsDataStore.isDarkMode.collectAsStateWithLifecycle(initialValue = false)
            SuperAhorroTheme(darkTheme = isDarkMode) {
                Surface {
                    NavGraph(rememberNavController(), openPrices)
                }
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_PRICES = "open_prices"
    }
}
