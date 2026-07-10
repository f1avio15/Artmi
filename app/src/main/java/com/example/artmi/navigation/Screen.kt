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

    object ChatList : Screen("chat_list")
    
    object ChatDetail : Screen("chat_detail/{chatId}/{otherUserName}") {
        fun passChatInfo(chatId: String, otherUserName: String): String {
            val encodedName = android.net.Uri.encode(otherUserName)
            return "chat_detail/$chatId/$encodedName"
        }
    }

    object MyArtworks : Screen("my_artworks")
    object EditProfile : Screen("edit_profile")
    object PurchasedArt : Screen("purchased_art")
    object Settings : Screen("settings")

    object MpesaPayment : Screen("mpesa_payment/{artworkId}/{amount}") {
        fun passPaymentDetails(artworkId: String, amount: String): String {
            return "mpesa_payment/$artworkId/$amount"
        }
    }
}
