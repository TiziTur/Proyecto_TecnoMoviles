// Consultas de la tabla de supermercados.
package com.undef.superahorroturina.data.local.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SupermarketDao {

    @Query("SELECT * FROM supermarkets ORDER BY name")
    fun getAll(): Flow<List<SupermarketEntity>>

    @Upsert
    suspend fun upsertAll(supermarkets: List<SupermarketEntity>)
}
