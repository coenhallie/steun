package com.steun

import androidx.compose.ui.window.ComposeUIViewController
import com.steun.ui.App
import com.steun.ui.di.uiModule
import org.koin.core.context.startKoin

fun MainViewController() = ComposeUIViewController(
    configure = {
        startKoin {
            modules(uiModule)
        }
    }
) {
    App()
}
