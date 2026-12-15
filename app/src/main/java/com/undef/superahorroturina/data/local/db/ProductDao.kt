// Consultas de la tabla de productos.
package com.undef.superahorroturina.data.local.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Query("SELECT * FROM products ORDER BY id")
    fun getAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Int): ProductEntity?

    @Upsert
    suspend fun upsertAll(products: List<ProductEntity>)

    @Upsert
    suspend fun upsert(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun delete(id: Int)

    @Query("DELETE FROM products WHERE purchaseId = :purchaseId")
    suspend fun deleteByPurchaseId(purchaseId: Int)

    @Query("DELETE FROM products")
    suspend fun deleteAll()

    // Cambia todos los productos por los del servidor.
    // Transaction = se hacen los dos pasos juntos, o ninguno.
    @Transaction
    suspend fun replaceAll(products: List<ProductEntity>) {
        deleteAll()
        upsertAll(products)
    }

    // Igual que el anterior, pero solo para una compra.
    @Transaction
    suspend fun replaceForPurchase(purchaseId: Int, products: List<ProductEntity>) {
        deleteByPurchaseId(purchaseId)
        upsertAll(products)
    }
}
