package com.example.mobile_apps_s00273433.ui.theme.components

import android.graphics.Bitmap
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.mobile_apps_s00273433.util.loadPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

//shows a placeholder picture. Two buttons for taking/retaking photos
@Composable
fun ProjectPhoto(path: String?, onTakePhoto: () -> Unit) {
    val bitmap by produceState<Bitmap?>(initialValue = null, path) {
        value = path?.let { withContext(Dispatchers.IO) { loadPhoto(it) } }
    }


    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(12.dp), verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {
            Text("Photo", style = MaterialTheme.typography.titleMedium)
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                val image = bitmap
                if (image != null) {
                    Image(
                        bitmap = image.asImageBitmap(),
                        contentDescription = "Project photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(
                        if (path == null) "No photo yet" else "Loading…",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            OutlinedButton(onClick = onTakePhoto) {
                Text(if (path == null) "Take photo" else "Retake photo")
            }
        }
    }

}
