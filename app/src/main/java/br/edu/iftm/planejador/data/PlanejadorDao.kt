package br.edu.iftm.planejador.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanejadorDao {
    @Query("SELECT * FROM compromissos WHERE usuarioId = :uid ORDER BY inicioMin")
    fun observarCompromissos(uid: String): Flow<List<Compromisso>>

    @Insert
    suspend fun inserir(compromisso: Compromisso)

    @Update
    suspend fun atualizar(compromisso: Compromisso)

    @Delete
    suspend fun excluir(compromisso: Compromisso)

    @Query("SELECT * FROM limites_dia WHERE usuarioId = :uid")
    fun observarLimites(uid: String): Flow<List<LimiteDia>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvarLimite(limite: LimiteDia)
}
