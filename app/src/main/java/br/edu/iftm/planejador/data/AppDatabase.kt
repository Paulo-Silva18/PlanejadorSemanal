package br.edu.iftm.planejador.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Compromisso::class, LimiteDia::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): PlanejadorDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        fun obter(contexto: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    contexto.applicationContext,
                    AppDatabase::class.java,
                    "planejador.db"
                ).build().also { instancia = it }
            }
    }
}
