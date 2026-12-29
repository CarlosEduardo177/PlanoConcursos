package br.com.planoconcursos

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.planoconcursos.ui.App
import br.com.planoconcursos.ui.PlanoTheme

class MainActivity : ComponentActivity() {
    private var reportRequest by mutableStateOf(false)

    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(newBase.localized())

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        reportRequest = intent.getBooleanExtra("report", false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) reportRequest = intent.getBooleanExtra("report", false)
        Sounds.volume = prefsNow()[VOLUME] ?: 0.7f
        scheduleReport(this)
        setContent {
            PlanoTheme {
                Surface(Modifier.fillMaxSize()) {
                    App(viewModel(), reportRequest, { reportRequest = false }) { tag ->
                        savePref(LANG, tag)
                        recreate()
                    }
                }
            }
        }
    }
}
