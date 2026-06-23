package com.robertwchen.plushbrain

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.robertwchen.plushbrain.state.PlushViewModel
import com.robertwchen.plushbrain.ui.AdminScreen
import com.robertwchen.plushbrain.ui.FaceScreen
import com.robertwchen.plushbrain.ui.theme.PlushBrainTheme

/**
 * Single-activity host. Runs fullscreen-immersive, keeps the screen awake (it's
 * an appliance), and swaps between the [FaceScreen] and the hidden
 * [AdminScreen].
 */
class MainActivity : ComponentActivity() {

    private val viewModel: PlushViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            PlushBrainTheme {
                val ui by viewModel.ui.collectAsState()
                var showAdmin by remember { mutableStateOf(false) }

                if (showAdmin) {
                    BackHandler { showAdmin = false }
                    AdminScreen(
                        config = viewModel.currentConfig(),
                        configPath = viewModel.configPath,
                        onSave = { viewModel.saveConfig(it) },
                        onClose = { showAdmin = false },
                    )
                } else {
                    FaceScreen(
                        state = ui,
                        onSubmit = { viewModel.submitText(it) },
                        onOpenAdmin = { showAdmin = true },
                    )
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
