// Tarjeta del ticket en el detalle de la compra: fotos guardadas y botón para leerlas con IA.
package com.undef.superahorroturina.ui.screens.ticket

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.undef.superahorroturina.R
import com.undef.superahorroturina.data.local.db.TicketPhotoEntity
import com.undef.superahorroturina.ui.components.IconBox
import com.undef.superahorroturina.ui.components.KlarityCard

@Composable
fun TicketCard(viewModel: TicketViewModel) {
    val photos by viewModel.photos.collectAsStateWithLifecycle(initialValue = emptyList())
    var showSourceDialog by remember { mutableStateOf(false) }
    var openPhoto by remember { mutableStateOf<TicketPhotoEntity?>(null) }

    KlarityCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBox(Icons.Default.Receipt)
            Column {
                Text(stringResource(R.string.purchase_ticket), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(if (photos.isEmpty()) R.string.ticket_hint_empty else R.string.ticket_hint_photos),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (photos.isEmpty()) {
            Button(onClick = { showSourceDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.ticket_add_photo))
            }
        } else {
            PhotoStrip(photos, onPhotoClick = { openPhoto = it }, onAddClick = { showSourceDialog = true })
            Button(onClick = { viewModel.scanTicket() }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.ticket_read_with_ai))
            }
        }
    }

    if (showSourceDialog) {
        PhotoSourceDialog(
            onPhotos = { viewModel.savePhotos(it) },
            onDismiss = { showSourceDialog = false }
        )
    }

    openPhoto?.let { photo ->
        PhotoDialog(
            photo = photo,
            onDelete = {
                viewModel.deletePhoto(photo)
                openPhoto = null
            },
            onDismiss = { openPhoto = null }
        )
    }
}

// Fila con las fotos en chiquito y un cuadro "+" para agregar otra.
@Composable
private fun PhotoStrip(
    photos: List<TicketPhotoEntity>,
    onPhotoClick: (TicketPhotoEntity) -> Unit,
    onAddClick: () -> Unit
) {
    val size = Modifier.size(width = 72.dp, height = 96.dp).clip(MaterialTheme.shapes.small)

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(photos) { photo ->
            AsyncImage(
                model = photo.filePath,
                contentDescription = stringResource(R.string.ticket_photo),
                contentScale = ContentScale.Crop,
                modifier = size.clickable { onPhotoClick(photo) }
            )
        }
        item {
            OutlinedCard(onClick = onAddClick, modifier = size) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, stringResource(R.string.ticket_add_photo))
                }
            }
        }
    }
}

// Muestra una foto en grande, con la opción de eliminarla.
@Composable
private fun PhotoDialog(photo: TicketPhotoEntity, onDelete: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card {
            AsyncImage(
                model = photo.filePath,
                contentDescription = stringResource(R.string.ticket_photo),
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp)
            )
            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDelete) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
            }
        }
    }
}
