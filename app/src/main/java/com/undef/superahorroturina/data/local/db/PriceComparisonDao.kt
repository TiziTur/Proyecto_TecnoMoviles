// Consultas de la tabla donde se guarda la última comparativa de precios.
package com.undef.superahorroturina.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface PriceComparisonDao {

    @Query("SELECT * FROM price_comparisons")
    suspend fun getAll(): List<PriceComparisonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PriceComparisonEntity>)

    @Query("DELETE FROM price_comparisons")
    suspend fun deleteAll()

    // Cambia la comparativa guardada por una más nueva.
    @Transaction
    suspend fun replaceAll(items: List<PriceComparisonEntity>) {
        deleteAll()
        insertAll(items)
    }
}
