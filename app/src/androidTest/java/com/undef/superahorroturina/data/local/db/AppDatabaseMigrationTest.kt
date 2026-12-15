// Test de la migración de la base de datos de la versión 5 a la 6 (agrega la tabla de fotos).
// Crea una base "vieja", corre la migración y revisa que la tabla nueva quede bien.
package com.undef.superahorroturina.data.local.db

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {

    private lateinit var openHelper: SupportSQLiteOpenHelper

    // Base en la versión 5, solo con la tabla de compras que necesita la migración.
    private val version5 = object : SupportSQLiteOpenHelper.Callback(5) {
        override fun onCreate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE purchases (id INTEGER PRIMARY KEY NOT NULL)")
        }

        override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val configuration = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null) // sin nombre = en memoria
            .callback(version5)
            .build()
        openHelper = FrameworkSQLiteOpenHelperFactory().create(configuration)
    }

    @After
    fun tearDown() {
        openHelper.close()
    }

    @Test
    fun la_migracion_5_a_6_crea_la_tabla_de_fotos_unida_a_compras() {
        val db = openHelper.writableDatabase

        AppDatabase.MIGRATION_5_6.migrate(db)

        // PRAGMA foreign_key_list devuelve las claves foráneas de la tabla.
        db.query("PRAGMA foreign_key_list(ticket_photos)").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("purchases", cursor.getString(cursor.getColumnIndexOrThrow("table")))
            assertEquals("purchaseId", cursor.getString(cursor.getColumnIndexOrThrow("from")))
            assertEquals("CASCADE", cursor.getString(cursor.getColumnIndexOrThrow("on_delete")))
        }
    }
}
