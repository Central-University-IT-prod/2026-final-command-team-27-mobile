package com.prod.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Route {

    @Serializable
    object Onboarding : Route()

    @Serializable
    sealed class Auth : Route() {

        @Serializable
        object Root : Auth()

        @Serializable
        object Form : Auth()

        @Serializable
        object Login : Auth()

        @Serializable
        object Register : Auth()
    }

    @Serializable
    sealed class Main : Route() {

        @Serializable
        object Root : Main()

        @Serializable
        object Matching : Main()

        @Serializable
        object Chats : Main()

        @Serializable
        object Requests : Main()

        @Serializable
        data class ChatDetail(val matchId: String) : Main()

        @Serializable
        data class MeetupVerify(val matchId: String) : Main()

        @Serializable
        object Profile : Main()

        @Serializable
        object DebugPanel : Main()
    }
}
