// Las tres formas de agregar una foto del ticket: escáner, cámara y galería.
package com.undef.superahorroturina.ui.screens.ticket

import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.StartIntentSenderForResult
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.FileProvider
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import com.undef.superahorroturina.R
import java.io.File

// Cartel para elegir cómo agregar la foto. onPhotos recibe las fotos elegidas.
@Composable
fun PhotoSourceDialog(onPhotos: (List<Uri>) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current

    // Entrega las fotos (si hay) y cierra el cartel.
    val finish: (List<Uri>) -> Unit = { uris ->
        if (uris.isNotEmpty()) onPhotos(uris)
        onDismiss()
    }

    // Galería: permite elegir varias fotos a la vez.
    val gallery = rememberLauncherForActivityResult(PickMultipleVisualMedia()) { uris -> finish(uris) }

    // Cámara: la app de cámara guarda la foto en el archivo que le damos.
    var cameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(TakePicture()) { wasTaken ->
        finish(if (wasTaken) listOfNotNull(cameraUri) else emptyList())
    }
    val openCamera = {
        val uri = createPhotoUri(context)
        cameraUri = uri
        camera.launch(uri)
    }

    // Escáner de documentos de Google: detecta el ticket, lo recorta y mejora la imagen.
    val scanner = rememberLauncherForActivityResult(StartIntentSenderForResult()) { result ->
        val pages = GmsDocumentScanningResult.fromActivityResultIntent(result.data)?.pages
        finish(pages?.map { it.imageUri } ?: emptyList())
    }
    val openScanner = {
        val options = GmsDocumentScannerOptions.Builder()
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
            .setGalleryImportAllowed(true)
            .build()
        GmsDocumentScanning.getClient(options)
            .getStartScanIntent(context as Activity)
            .addOnSuccessListener { scanner.launch(IntentSenderRequest.Builder(it).build()) }
            .addOnFailureListener { openCamera() } // el celular no lo soporta: usa la cámara común
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.ticket_attach_title)) },
        text = {
            Column {
                SourceOption(
                    Icons.Default.DocumentScanner,
                    stringResource(R.string.ticket_source_scanner),
                    stringResource(R.string.ticket_source_scanner_hint)
                ) { openScanner() }
                SourceOption(Icons.Default.CameraAlt, stringResource(R.string.ticket_source_camera)) { openCamera() }
                SourceOption(Icons.Default.PhotoLibrary, stringResource(R.string.ticket_source_gallery)) {
                    gallery.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun SourceOption(icon: ImageVector, title: String, hint: String = "", onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = if (hint.isNotEmpty()) { { Text(hint) } } else null,
        leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(onClick = onClick)
    )
}

// Crea un archivo vacío y devuelve su Uri para que la cámara guarde ahí la foto.
private fun createPhotoUri(context: Context): Uri {
    val folder = File(context.cacheDir, "ticket_photos")
    folder.mkdirs()
    val file = File(folder, "ticket_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
