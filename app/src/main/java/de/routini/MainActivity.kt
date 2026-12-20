package de.routini

import android.content.Context
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.datastore.preferences.preferencesDataStore
import de.routini.data.DataStoreRoutineStore
import de.routini.ui.RoutineRoute
import de.routini.ui.RoutineViewModel
import de.routini.ui.theme.RoutiniTheme

private val Context.routiniDataStore by preferencesDataStore(name = "routini")

class MainActivity : ComponentActivity() {

    private val viewModel: RoutineViewModel by viewModels {
        RoutineViewModel.factory(DataStoreRoutineStore(applicationContext.routiniDataStore))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Wirkt nur, solange das Fenster sichtbar ist (App im Vordergrund).
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            RoutiniTheme {
                RoutineRoute(viewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.onAppStarted()
    }
}
