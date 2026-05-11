package com.camera.cleaarquote.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.camera.cleaarquote.detection.DetectionOverlayRenderer
import com.camera.cleaarquote.detection.MediaPipeObjectDetector
import com.camera.cleaarquote.imaging.BitmapLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface DetectionUiState {
    data object Home : DetectionUiState
    data object Loading : DetectionUiState
    data class Results(
        val originalThumbnail: Bitmap,
        val annotatedImage: Bitmap,
    ) : DetectionUiState

    data class Error(val message: String) : DetectionUiState
}

class DetectionViewModel(application: Application) : AndroidViewModel(application) {

    private val detector = MediaPipeObjectDetector(application.applicationContext)

    private val _uiState = MutableStateFlow<DetectionUiState>(DetectionUiState.Home)
    val uiState: StateFlow<DetectionUiState> = _uiState.asStateFlow()

    fun onImagePicked(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = DetectionUiState.Loading
            var bitmap: Bitmap? = null
            try {
                bitmap = withContext(Dispatchers.IO) {
                    BitmapLoader.loadAndPrepare(getApplication(), uri)
                }
                val decoded = bitmap ?: error("Decoded image missing")
                val detection = withContext(Dispatchers.Default) {
                    detector.detect(decoded)
                }
                val annotated = withContext(Dispatchers.Default) {
                    DetectionOverlayRenderer.renderAnnotatedCopy(decoded, detection)
                }
                val thumbnail = withContext(Dispatchers.Default) {
                    BitmapLoader.downscaleForThumbnail(decoded)
                }
                decoded.recycle()
                bitmap = null
                _uiState.value = DetectionUiState.Results(
                    originalThumbnail = thumbnail,
                    annotatedImage = annotated,
                )
            } catch (e: Exception) {
                bitmap?.recycle()
                _uiState.value = DetectionUiState.Error(
                    e.message?.takeIf { it.isNotBlank() } ?: "Something went wrong processing the image.",
                )
            }
        }
    }

    fun acknowledgeError() {
        if (_uiState.value is DetectionUiState.Error) {
            _uiState.value = DetectionUiState.Home
        }
    }

    fun goToMain() {
        val current = _uiState.value as? DetectionUiState.Results ?: run {
            _uiState.value = DetectionUiState.Home
            return
        }
        _uiState.value = DetectionUiState.Home
        viewModelScope.launch {
            delay(FRAME_DELAY_MS)
            current.originalThumbnail.recycle()
            current.annotatedImage.recycle()
        }
    }

    override fun onCleared() {
        super.onCleared()
        val current = _uiState.value
        if (current is DetectionUiState.Results) {
            current.originalThumbnail.recycle()
            current.annotatedImage.recycle()
        }
        detector.close()
    }

    companion object {
        private const val FRAME_DELAY_MS = 32L
    }
}
