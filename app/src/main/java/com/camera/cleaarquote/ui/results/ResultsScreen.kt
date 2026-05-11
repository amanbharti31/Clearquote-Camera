package com.camera.cleaarquote.ui.results

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.camera.cleaarquote.R

@Composable
fun ResultsScreen(
    originalThumbnail: Bitmap,
    annotatedImage: Bitmap,
    onGoToMain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val originalImage = remember(originalThumbnail) { originalThumbnail.asImageBitmap() }
    val annotated = remember(annotatedImage) { annotatedImage.asImageBitmap() }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.label_original_image),
                style = MaterialTheme.typography.titleMedium,
            )
            Image(
                bitmap = originalImage,
                contentDescription = stringResource(R.string.cd_original_thumbnail),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                contentScale = ContentScale.FillWidth,
            )
            Text(
                text = stringResource(R.string.label_detection_image),
                style = MaterialTheme.typography.titleMedium,
            )
            Image(
                bitmap = annotated,
                contentDescription = stringResource(R.string.cd_detection_result),
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.FillWidth,
            )
            Button(
                onClick = onGoToMain,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 24.dp),
            ) {
                Text(stringResource(R.string.action_go_to_main))
            }
        }
    }
}
