package com.example.artmi.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

// enum class : static values that should not change
enum class UserRole { ARTIST, BUYER }

data class UserProfile(
    @get:PropertyName("uid") @set:PropertyName("uid") var uid: String = "",
    @get:PropertyName("fullname") @set:PropertyName("fullname") var fullname: String = "",
    @get:PropertyName("email") @set:PropertyName("email") var email: String = "",
    @get:PropertyName("role") @set:PropertyName("role") var role: String = "artist" // default artist
) {
    // toMap will reference live values from firebase
    // for credential checkup
    fun toMap(): Map<String, Any> = mapOf(
        "fullname" to fullname,
        "email" to email,
        "role" to role,
        "uid" to uid
    )

    // will return appropriate user role
    fun userRole(): UserRole =
        if (role.equals("buyer", ignoreCase = true)) UserRole.BUYER else UserRole.ARTIST
}

// model for media assets
data class MediaItem(
    @get:PropertyName("id") @set:PropertyName("id") var id: String = "",
    @get:PropertyName("title") @set:PropertyName("title") var title: String = "",
    @get:PropertyName("description") @set:PropertyName("description") var description: String = "",
    @get:PropertyName("imageUrl") @set:PropertyName("imageUrl") var imageUrl: String = "",
    @get:PropertyName("ownerName") @set:PropertyName("ownerName") var ownerName: String = "",
    @get:PropertyName("ownerId") @set:PropertyName("ownerId") var ownerId: String = "",
    @get:PropertyName("isPublic") @set:PropertyName("isPublic") var isPublic: String = "",
    @get:PropertyName("category") @set:PropertyName("category") var category: String = "",
    @get:PropertyName("price") @set:PropertyName("price") var price: Double = 0.0,
    @get:PropertyName("uploadedAt") @set:PropertyName("uploadedAt") var uploadedAt: Timestamp = Timestamp.now()
) {
    // fire store needs what we call a non-arg constructor
    // sth to map the values to the fires tore collection
    fun toMap(): Map<String, Any> = mapOf(
        "title" to title,
        "description" to description,
        "imageUrl" to imageUrl, // cloudinary
        "ownerName" to ownerName,
        "ownerId" to ownerId,
        "isPublic" to isPublic,
        "category" to category,
        "price" to price,
        "uploadedAt" to uploadedAt
    )
}
