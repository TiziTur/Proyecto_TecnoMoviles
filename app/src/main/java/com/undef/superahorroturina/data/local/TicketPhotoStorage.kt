// Guarda y borra los archivos de las fotos de tickets en la memoria interna de la app.
// Cada compra tiene su carpeta: ticket_photos/<id de la compra>/
package com.undef.superahorroturina.data.local

import java.io.File
import java.util.UUID

object TicketPhotoStorage {

    // Guarda una foto y devuelve la ruta del archivo.
    fun savePhoto(baseDir: File, purchaseId: Int, bytes: ByteArray): String {
        val folder = purchaseFolder(baseDir, purchaseId)
        folder.mkdirs()
        val file = File(folder, "${UUID.randomUUID()}.jpg")
        file.writeBytes(bytes)
        return file.absolutePath
    }

    // Borra todas las fotos de una compra.
    fun deletePurchasePhotos(baseDir: File, purchaseId: Int) {
        purchaseFolder(baseDir, purchaseId).deleteRecursively()
    }

    private fun purchaseFolder(baseDir: File, purchaseId: Int) = File(baseDir, "ticket_photos/$purchaseId")
}
