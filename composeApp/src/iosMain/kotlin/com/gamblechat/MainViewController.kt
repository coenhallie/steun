package com.gamblechat

import androidx.compose.ui.window.ComposeUIViewController
import com.gamblechat.ui.App
import com.gamblechat.ui.di.uiModule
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
