package com.karthik.lull

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.karthik.lull.audio.AmbientSoundEngine
import com.karthik.lull.ui.LullApp
import com.karthik.lull.ui.theme.LullTheme

class MainActivity : ComponentActivity() {
    private val soundEngine = AmbientSoundEngine()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            LullTheme {
                LullApp(
                    soundEngine = soundEngine,
                    onBedsideModeChanged = { isBedside ->
                        applyBedsideWindow(isBedside)
                    }
                )
            }
        }
    }

    private fun applyBedsideWindow(isBedside: Boolean) {
        val attrs = window.attributes
        attrs.screenBrightness = if (isBedside) 0.02f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        window.attributes = attrs

        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (isBedside) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onDestroy() {
        soundEngine.release()
        super.onDestroy()
    }
}
