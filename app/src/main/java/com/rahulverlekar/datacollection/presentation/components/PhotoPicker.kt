package com.rahulverlekar.datacollection.presentation.components

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import com.rahulverlekar.datacollection.R
import java.io.File
import java.io.IOException

@Composable
fun PhotoPicker(photo: String?, enabled: Boolean, onChange: (String?) -> Unit) {
    val context = LocalContext.current
    var pending by rememberSaveable { mutableStateOf<Uri?>(null) }
    var error by rememberSaveable { mutableStateOf(false) }

    fun discard(uri: Uri?) {
        uri?.let { context.contentResolver.delete(it, null, null) }
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = pending ?: return@rememberLauncherForActivityResult
        pending = null
        if (success) {
            photo?.let { discard(Uri.parse(it)) }
            onChange(uri.toString())
        } else {
            discard(uri)
        }
    }

    fun capture() {
        error = false
        try {
            val directory = File(context.cacheDir, "captures").apply { mkdirs() }
            val file = File.createTempFile("shop-", ".jpg", directory)
            val uri = FileProvider.getUriForFile(context, context.packageName + ".photos", file)
            pending = uri
            camera.launch(uri)
        } catch (failure: Exception) {
            if (failure !is IOException && failure !is ActivityNotFoundException && failure !is SecurityException) throw failure
            discard(pending)
            pending = null
            error = true
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.photo), style = MaterialTheme.typography.titleMedium)
        if (photo != null) {
            AsyncImage(photo, stringResource(R.string.photo),
                Modifier.fillMaxWidth().height(180.dp).clip(MaterialTheme.shapes.large),
                contentScale = ContentScale.Crop)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = ::capture, enabled = enabled && pending == null) {
                Text(stringResource(if (photo == null) R.string.take_photo else R.string.retake))
            }
            if (photo != null) {
                TextButton(enabled = enabled, onClick = {
                    discard(Uri.parse(photo))
                    onChange(null)
                }) { Text(stringResource(R.string.remove)) }
            }
        }
        if (error) Text(stringResource(R.string.camera_error), color = MaterialTheme.colorScheme.error)
    }
}

@Preview(showBackground = true)
@Composable
private fun PhotoPreview() {
    MaterialTheme { PhotoPicker(null, true) {} }
}
