package com.deapm.pasoavoz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.deapm.pasoavoz.ui.PasoAVozApp
import com.deapm.pasoavoz.ui.PasoAVozTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()   // Splash Screen (tema en themes.xml)
        super.onCreate(savedInstanceState)
        setContent {
            val vm: PasoAVozViewModel = viewModel()
            val dark by vm.dark.collectAsState()
            PasoAVozTheme(dark) { PasoAVozApp(vm) }
        }
    }
}
