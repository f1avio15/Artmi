package com.example.artmi.navigation

sealed class Screen(val route: String) {

    object Splash : Screen("splash")

    object Login : Screen("login")

    object Register : Screen("register")

    object ForgotPassword : Screen("forgot_password")

    object Dashboard : Screen("dashboard")

    object Profile : Screen("profile")

    object UploadArtwork : Screen("upload_artwork")

    object ArtworkDetail :
        Screen("artwork_detail/{artworkId}") {

        fun passArtworkId(artworkId: String): String {
            return "artwork_detail/$artworkId"
        }
    }

    object EditArtwork :
        Screen("edit_artwork/{artworkId}") {

        fun passArtworkId(artworkId: String): String {
            return "edit_artwork/$artworkId"
        }
    }
}
