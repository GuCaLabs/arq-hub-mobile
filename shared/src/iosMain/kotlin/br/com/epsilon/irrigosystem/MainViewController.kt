package br.com.gucalabs.arqhub

import androidx.compose.ui.window.ComposeUIViewController
import br.com.gucalabs.arqhub.core.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = { initKoin() }
) { App() }