// Consultas de la tabla de supermercados.
package com.undef.superahorroturina.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SupermarketDao {

    // En orden alfabético, con "Otro" al final.
    @Query("SELECT * FROM supermarkets ORDER BY name = 'Otro', name")
    fun getAll(): Flow<List<SupermarketEntity>>

    @Insert
    suspend fun insertAll(supermarkets: List<SupermarketEntity>)

    @Query("DELETE FROM supermarkets")
    suspend fun deleteAll()

    // Cambia la lista guardada por la del servidor.
    @Transaction
    suspend fun replaceAll(supermarkets: List<SupermarketEntity>) {
        deleteAll()
        insertAll(supermarkets)
    }
}
