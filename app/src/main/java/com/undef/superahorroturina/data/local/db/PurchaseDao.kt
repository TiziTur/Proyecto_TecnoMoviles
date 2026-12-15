// Consultas de la tabla de compras.
package com.undef.superahorroturina.data.local.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseDao {

    // Devuelve un Flow: cada vez que cambia la tabla, la pantalla recibe la lista nueva.
    @Query("SELECT * FROM purchases ORDER BY purchaseDate DESC, purchaseTime DESC")
    fun getAll(): Flow<List<PurchaseEntity>>

    // Upsert = si la compra ya existe la actualiza, si no la agrega.
    // No usamos REPLACE porque borra y vuelve a crear la fila, y eso borraría las fotos del ticket.
    @Upsert
    suspend fun upsertAll(purchases: List<PurchaseEntity>)

    @Upsert
    suspend fun upsert(purchase: PurchaseEntity)

    // Saca de Room las compras que ya no existen en el servidor.
    @Query("DELETE FROM purchases WHERE id NOT IN (:ids)")
    suspend fun deleteNotIn(ids: List<Int>)

    @Query("DELETE FROM purchases WHERE id = :id")
    suspend fun delete(id: Int)
}
