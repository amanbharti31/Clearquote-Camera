package com.camera.cleaarquote.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.camera.cleaarquote.R
import com.camera.cleaarquote.ui.home.HomeScreen
import com.camera.cleaarquote.ui.results.ResultsScreen

@Composable
fun ObjectDetectionApp(
    onChooseFromLibrary: () -> Unit,
    onTakePhoto: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetectionViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is DetectionUiState.Results -> {
            ResultsScreen(
                originalThumbnail = state.originalThumbnail,
                annotatedImage = state.annotatedImage,
                onGoToMain = viewModel::goToMain,
                modifier = modifier,
            )
        }

        else -> {
            HomeScreen(
                isLoading = state is DetectionUiState.Loading,
                onChooseFromLibrary = onChooseFromLibrary,
                onTakePhoto = onTakePhoto,
                modifier = modifier,
            )
            if (state is DetectionUiState.Error) {
                AlertDialog(
                    onDismissRequest = viewModel::acknowledgeError,
                    confirmButton = {
                        TextButton(onClick = viewModel::acknowledgeError) {
                            Text(stringResource(R.string.action_ok))
                        }
                    },
                    title = { Text(stringResource(R.string.error_title)) },
                    text = { Text(state.message) },
                )
            }
        }
    }
}
