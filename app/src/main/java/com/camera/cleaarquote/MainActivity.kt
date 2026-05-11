package com.camera.cleaarquote

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.camera.cleaarquote.ui.DetectionViewModel
import com.camera.cleaarquote.ui.ObjectDetectionApp
import com.camera.cleaarquote.ui.theme.CleaarQuoteTheme
import java.io.File

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CleaarQuoteTheme(dynamicColor = false) {
                val viewModel: DetectionViewModel = viewModel()
                var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }

                val pickFromLibrary = rememberLauncherForActivityResult(
                    ActivityResultContracts.PickVisualMedia(),
                ) { uri ->
                    uri?.let(viewModel::onImagePicked)
                }

                val takePicture = rememberLauncherForActivityResult(
                    ActivityResultContracts.TakePicture(),
                ) { success ->
                    if (success) {
                        pendingCaptureUri?.let(viewModel::onImagePicked)
                    }
                }

                val requestCameraPermission = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission(),
                ) { granted ->
                    if (granted) {
                        val target = createCaptureUri()
                        pendingCaptureUri = target
                        takePicture.launch(target)
                    }
                }

                ObjectDetectionApp(
                    onChooseFromLibrary = {
                        pickFromLibrary.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    onTakePhoto = {
                        when {
                            ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.CAMERA,
                            ) == PackageManager.PERMISSION_GRANTED -> {
                                val target = createCaptureUri()
                                pendingCaptureUri = target
                                takePicture.launch(target)
                            }

                            else -> requestCameraPermission.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    viewModel = viewModel,
                )
            }
        }
    }

    private fun createCaptureUri(): Uri {
        val dir = File(cacheDir, "camera_captures").apply { mkdirs() }
        val file = File.createTempFile("capture_", ".jpg", dir)
        return FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            file,
        )
    }
}
