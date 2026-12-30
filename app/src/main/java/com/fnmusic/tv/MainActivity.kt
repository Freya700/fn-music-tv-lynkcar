package com.fnmusic.tv

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import com.fnmusic.tv.car.CarAutoStart
import com.fnmusic.tv.car.CarDisplayAdaptation
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.fnmusic.tv.core.model.preferences.ThemeMode
import com.fnmusic.tv.ui.FnMusicApp
import com.fnmusic.tv.ui.FnColors
import com.fnmusic.tv.update.UpdateEffect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var isExiting = false
    private val appContainer: AppContainer get() = (application as TvMusicApplication).container

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(CarDisplayAdaptation.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.getBooleanExtra(CarAutoStart.EXTRA_SILENT_BOOT, false)) {
            // 开机静默启动的兜底路径：不抢占桌面前台
            moveTaskToBack(true)
        }
        enableEdgeToEdge()
        val container = appContainer
        val themeMode = container.appPreferences.state.value.themeMode
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        FnColors.applyTheme(
            when (themeMode) {
                ThemeMode.System -> systemDark
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            },
        )
        setContent {
            FnMusicApp(container) { exitApplication(container) }
        }
        lifecycleScope.launch {
            container.updateCoordinator.effects.collectLatest { effect ->
                when (effect) {
                    is UpdateEffect.LaunchIntent -> runCatching { startActivity(effect.intent) }
                        .onFailure { container.updateCoordinator.handleIntentLaunchFailure() }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        appContainer.updateCoordinator.onForeground()
    }

    override fun onResume() {
        super.onResume()
        appContainer.updateCoordinator.onResumeFromSystem()
    }

    override fun onStop() {
        appContainer.updateCoordinator.onBackground(isChangingConfigurations)
        super.onStop()
    }

    private fun exitApplication(container: AppContainer) {
        if (isExiting) return
        isExiting = true
        lifecycleScope.launch {
            try {
                container.shutdownForExit()
            } finally {
                finishAndRemoveTask()
                android.os.Process.killProcess(android.os.Process.myPid())
            }
        }
    }
}
