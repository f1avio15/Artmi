package com.example.artmi.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artmi.model.MediaItem
import com.example.artmi.utils.CloudinaryUploader
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class MediaState {
    object Idle : MediaState()
    object Loading : MediaState()
    data class Success(val message: String) : MediaState()
    data class Error(val message: String) : MediaState()
}

class MediaViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _mediaState = MutableStateFlow<MediaState>(MediaState.Idle)
    val mediaState: StateFlow<MediaState> = _mediaState

    private val _uploadProgress = MutableStateFlow(0f)
    val uploadProgress: StateFlow<Float> = _uploadProgress

    private val _publicMedia = MutableStateFlow<List<MediaItem>>(emptyList())
    val publicMedia: StateFlow<List<MediaItem>> = _publicMedia

    private val _myMedia = MutableStateFlow<List<MediaItem>>(emptyList())
    val myMedia: StateFlow<List<MediaItem>> = _myMedia

    private val _allMedia = MutableStateFlow<List<MediaItem>>(emptyList())
    val allMedia: StateFlow<List<MediaItem>> = _allMedia

    fun loadPublicMedia() {
        viewModelScope.launch {
            try {
                // Removing orderBy temporarily to avoid missing index errors
                val snapshot = db.collection("media")
                    .whereEqualTo("isPublic", "Public")
                    .get().await()
                
                val items = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(MediaItem::class.java)?.copy(id = doc.id)
                }.sortedByDescending { it.uploadedAt }
                
                _publicMedia.value = items
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadMyMedia() {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                // Removing orderBy temporarily to avoid missing index errors
                val snapshot = db.collection("media")
                    .whereEqualTo("ownerId", userId)
                    .get().await()
                
                val items = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(MediaItem::class.java)?.copy(id = doc.id)
                }.sortedByDescending { it.uploadedAt }
                
                _myMedia.value = items
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadAllMedia() {
        viewModelScope.launch {
            try {
                // Removing orderBy temporarily to avoid missing index errors
                val snapshot = db.collection("media")
                    .get().await()
                
                val items = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(MediaItem::class.java)?.copy(id = doc.id)
                }.sortedByDescending { it.uploadedAt }

                _allMedia.value = items
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun uploadMedia(
        context: Context,
        title: String,
        description: String,
        category: String,
        isPublic: Boolean,
        uri: Uri,
        ownerName: String,
        price: Double = 0.0
    ) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _mediaState.value = MediaState.Loading
            try {
                val url = CloudinaryUploader.uploadImage(context, uri) { progress ->
                    _uploadProgress.value = progress
                }
                
                val docRef = db.collection("media").document()
                val mediaItem = MediaItem(
                    id = docRef.id,
                    title = title,
                    description = description,
                    imageUrl = url,
                    category = category,
                    isPublic = if (isPublic) "Public" else "Private",
                    ownerName = ownerName,
                    ownerId = userId,
                    price = price
                )

                docRef.set(mediaItem.toMap()).await()
                _mediaState.value = MediaState.Success("Uploaded successfully")
                loadPublicMedia()
                loadMyMedia()
            } catch (e: Exception) {
                _mediaState.value = MediaState.Error(e.message ?: "Upload failed")
            }
        }
    }

    fun seedArtworks(ownerId: String, ownerName: String) {
        viewModelScope.launch {
            _mediaState.value = MediaState.Loading
            try {
                val seedData = listOf(
                    MediaItem(
                        title = "Eternal Bloom",
                        description = "A vibrant oil painting on canvas capturing the delicate textures and vivid colors of a spring meadow in full bloom.",
                        imageUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b6a5?q=80&w=1000&auto=format&fit=crop",
                        category = "Painted artwork",
                        isPublic = "Public",
                        ownerName = ownerName,
                        ownerId = ownerId,
                        price = 15000.0
                    ),
                    MediaItem(
                        title = "Industrial Soul",
                        description = "A powerful sculpture crafted from weathered steel beams, representing the raw strength of industrial heritage.",
                        imageUrl = "https://images.unsplash.com/photo-1561839561-b13bcfe95249?q=80&w=1000&auto=format&fit=crop",
                        category = "Metal artwork",
                        isPublic = "Public",
                        ownerName = ownerName,
                        ownerId = ownerId,
                        price = 45000.0
                    ),
                    MediaItem(
                        title = "Ocean Guardian",
                        description = "This recycled masterpiece is made entirely from plastic bottles recovered from beaches, highlighting the beauty in sustainability.",
                        imageUrl = "https://images.unsplash.com/photo-1605600611284-1b523367176a?q=80&w=1000&auto=format&fit=crop",
                        category = "Recycled artwork",
                        isPublic = "Public",
                        ownerName = ownerName,
                        ownerId = ownerId,
                        price = 12000.0
                    )
                )

                seedData.forEach { item ->
                    val docRef = db.collection("media").document()
                    val finalItem = item.copy(id = docRef.id)
                    docRef.set(finalItem.toMap()).await()
                }
                
                loadPublicMedia()
                loadMyMedia()
                loadAllMedia()
                _mediaState.value = MediaState.Success("Sample artworks added successfully!")
            } catch (e: Exception) {
                _mediaState.value = MediaState.Error(e.message ?: "Failed to seed artworks")
                e.printStackTrace()
            }
        }
    }

    fun updateMedia(item: MediaItem) {
        viewModelScope.launch {
            _mediaState.value = MediaState.Loading
            try {
                db.collection("media").document(item.id).set(item.toMap()).await()
                _mediaState.value = MediaState.Success("Updated successfully")
                loadPublicMedia()
                loadMyMedia()
                loadAllMedia()
            } catch (e: Exception) {
                _mediaState.value = MediaState.Error(e.message ?: "Update failed")
            }
        }
    }

    fun deleteMedia(item: MediaItem) {
        viewModelScope.launch {
            _mediaState.value = MediaState.Loading
            try {
                db.collection("media").document(item.id).delete().await()
                _mediaState.value = MediaState.Success("Deleted successfully")
                loadPublicMedia()
                loadMyMedia()
                loadAllMedia()
            } catch (e: Exception) {
                _mediaState.value = MediaState.Error(e.message ?: "Delete failed")
            }
        }
    }

    fun clearState() {
        _mediaState.value = MediaState.Idle
        _uploadProgress.value = 0f
    }
}
