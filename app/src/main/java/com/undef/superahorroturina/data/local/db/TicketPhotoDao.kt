// Consultas de la tabla de fotos de tickets.
package com.undef.superahorroturina.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TicketPhotoDao {

    @Query("SELECT * FROM ticket_photos WHERE purchaseId = :purchaseId ORDER BY id")
    fun getByPurchaseId(purchaseId: Int): Flow<List<TicketPhotoEntity>>

    @Insert
    suspend fun insertAll(photos: List<TicketPhotoEntity>)

    @Query("DELETE FROM ticket_photos WHERE id = :id")
    suspend fun delete(id: Long)
}
