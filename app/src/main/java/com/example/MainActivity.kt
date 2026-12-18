package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CapitalRepository
import com.example.data.EggLocalDatabase
import com.example.data.EggSupplyRepository
import com.example.data.SrCompanionRepository
import com.example.ui.screens.EggMainShell
import com.example.ui.theme.EggSupplyTheme
import com.example.ui.viewmodel.EggDashboardViewModel
import com.example.ui.viewmodel.SrCompanionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkTheme by rememberSaveable { mutableStateOf(false) }
            EggSupplyTheme(darkTheme = darkTheme) {
                val dashboardViewModel: EggDashboardViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY]) {
                                "APPLICATION_KEY missing from CreationExtras"
                            }
                            val localDb = EggLocalDatabase.getInstance(app)
                            val localDao = localDb.eggSupplyDao()
                            EggDashboardViewModel(
                                repository = EggSupplyRepository(localDao),
                                capitalRepository = CapitalRepository(localDb, localDao),
                                roomDb = localDb,
                                dao = localDao
                            )
                        }
                    }
                )
                val srCompanionViewModel: SrCompanionViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY]) {
                                "APPLICATION_KEY missing from CreationExtras"
                            }
                            val localDb = EggLocalDatabase.getInstance(app)
                            SrCompanionViewModel(SrCompanionRepository(localDb))
                        }
                    }
                )

                EggMainShell(
                    viewModel = dashboardViewModel,
                    srViewModel = srCompanionViewModel,
                    darkTheme = darkTheme,
                    onToggleTheme = { darkTheme = !darkTheme }
                )
            }
        }
    }
}
