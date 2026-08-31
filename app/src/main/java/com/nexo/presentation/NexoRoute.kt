package com.nexo.presentation

sealed class NexoRoute(val route: String) {
    data object Home : NexoRoute("home")
    data object Files : NexoRoute("files")
    data object Cloud : NexoRoute("cloud")
    data object Tools : NexoRoute("tools")
}
