package com.example.corpaliv.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.corpaliv.data.model.Nota

// Base de datos local de la app (Room). Si se agregan tablas nuevas,
// se suman en "entities", se sube "version" y se agrega una migracion.
// Desde la version 4 las donaciones viven en el backend (donacion-service), no aqui.
@Database(entities = [Nota::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun notaDao(): NotaDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        // Version 1 -> 2: se agrega la tabla de notas. Las donaciones ya guardadas se conservan.
        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `notas` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`titulo` TEXT NOT NULL, " +
                            "`contenido` TEXT NOT NULL, " +
                            "`creadaEn` INTEGER NOT NULL)"
                )
            }
        }

        // Version 2 -> 3: la donacion ya no tiene "destino" ni "mensual"; ahora guarda la "ubicacion".
        // SQLite no puede quitar columnas facilmente, asi que se crea la tabla nueva,
        // se copian las donaciones existentes y se reemplaza la vieja.
        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `donaciones_nueva` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`nombre` TEXT NOT NULL, " +
                            "`correo` TEXT NOT NULL, " +
                            "`monto` INTEGER NOT NULL, " +
                            "`ubicacion` TEXT NOT NULL, " +
                            "`fechaCargo` INTEGER NOT NULL, " +
                            "`creadaEn` INTEGER NOT NULL)"
                )
                // Las donaciones antiguas no tenian ubicacion: quedan como "Sin especificar"
                db.execSQL(
                    "INSERT INTO `donaciones_nueva` " +
                            "(`id`, `nombre`, `correo`, `monto`, `ubicacion`, `fechaCargo`, `creadaEn`) " +
                            "SELECT `id`, `nombre`, `correo`, `monto`, 'Sin especificar', `fechaCargo`, `creadaEn` " +
                            "FROM `donaciones`"
                )
                db.execSQL("DROP TABLE `donaciones`")
                db.execSQL("ALTER TABLE `donaciones_nueva` RENAME TO `donaciones`")
            }
        }

        // Version 3 -> 4: las donaciones pasan al backend. Se borra la tabla local.
        private val MIGRACION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `donaciones`")
            }
        }

        // Una sola base de datos para toda la app
        fun getInstance(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "corpaliv.db"
                )
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4)
                    .build()
                    .also { instancia = it }
            }
    }
}
