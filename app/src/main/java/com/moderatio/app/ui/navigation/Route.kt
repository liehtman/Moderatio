package com.moderatio.app.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Route {

    @Serializable
    data object Home : Route

    @Serializable
    data object NewSession : Route

    @Serializable
    data object SessionBuilder : Route

    @Serializable
    data object DrinkPicker : Route

    @Serializable
    data class SessionDetail(val sessionId: Long) : Route

    @Serializable
    data object Analysis : Route
}
