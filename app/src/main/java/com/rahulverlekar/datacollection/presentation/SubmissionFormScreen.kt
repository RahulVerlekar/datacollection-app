package com.rahulverlekar.datacollection.presentation

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.rahulverlekar.datacollection.R
import java.io.File
import java.io.IOException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmissionFormScreen(onBack: () -> Unit, model: SubmissionFormViewModel = hiltViewModel()) {
    val shop by model.shop.collectAsStateWithLifecycle()
    val outcome by model.outcome.collectAsStateWithLifecycle()
    val note by model.note.collectAsStateWithLifecycle()
    val photo by model.photo.collectAsStateWithLifecycle()
    val close by rememberUpdatedState(onBack)
    LaunchedEffect(model) {
        model.effects.collect { if (it == FormEffect.Saved) close() }
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        TopAppBar(
            title = { Text(stringResource(R.string.new_submission)) },
            windowInsets = WindowInsets(0),
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                }
            }
        )
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            OutlinedTextField(shop, { model.onIntent(FormIntent.Shop(it)) }, Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.shop)) }, singleLine = true)
            OutcomeField(outcome) { model.onIntent(FormIntent.SelectOutcome(it)) }
            OutlinedTextField(note, { model.onIntent(FormIntent.Note(it)) }, Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.note)) }, minLines = 3, maxLines = 6)
            PhotoField(photo) { model.onIntent(FormIntent.Photo(it)) }
        }
        Button(
            onClick = { model.onIntent(FormIntent.Save) },
            modifier = Modifier.padding(20.dp).fillMaxWidth().heightIn(min = 52.dp),
            enabled = shop.isNotBlank() && outcome != null
        ) { Text(stringResource(R.string.save)) }
    }
}

@Composable
private fun PhotoField(photo: String?, onChange: (String?) -> Unit) {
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
            OutlinedButton(onClick = ::capture, enabled = pending == null) {
                Text(stringResource(if (photo == null) R.string.take_photo else R.string.retake))
            }
            if (photo != null) {
                TextButton(onClick = {
                    discard(Uri.parse(photo))
                    onChange(null)
                }) { Text(stringResource(R.string.remove)) }
            }
        }
        if (error) Text(stringResource(R.string.camera_error), color = MaterialTheme.colorScheme.error)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OutcomeField(selected: Outcome?, onSelect: (Outcome) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected?.let { stringResource(it.label) }.orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.outcome)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
        )
        ExposedDropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            Outcome.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.label)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
