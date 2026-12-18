package com.ludigrow.app.data.local.dao

import androidx.room.*
import com.ludigrow.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CriancaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(crianca: CriancaEntity): Long

    @Update
    suspend fun update(crianca: CriancaEntity)

    @Delete
    suspend fun delete(crianca: CriancaEntity)

    @Query("SELECT * FROM criancas WHERE atId = :atId ORDER BY nome ASC")
    fun observeByAt(atId: Long): Flow<List<CriancaEntity>>

    @Query("SELECT * FROM criancas WHERE LOWER(responsavelEmail) = LOWER(:email) ORDER BY nome ASC")
    fun observeByResponsavelEmail(email: String): Flow<List<CriancaEntity>>

    @Query("SELECT * FROM criancas WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CriancaEntity?
}

@Dao
interface AlvoAbaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alvo: AlvoAbaEntity): Long

    @Update
    suspend fun update(alvo: AlvoAbaEntity)

    @Delete
    suspend fun delete(alvo: AlvoAbaEntity)

    @Query("SELECT * FROM alvos_aba WHERE criancaId = :criancaId ORDER BY id DESC")
    fun observeByCrianca(criancaId: Long): Flow<List<AlvoAbaEntity>>

    @Query("SELECT * FROM alvos_aba WHERE criancaId = :criancaId")
    suspend fun getByCriancaOnce(criancaId: Long): List<AlvoAbaEntity>
}

@Dao
interface SessaoAbaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessao(sessao: SessaoAbaEntity): Long

    @Update
    suspend fun updateSessao(sessao: SessaoAbaEntity)

    @Delete
    suspend fun deleteSessao(sessao: SessaoAbaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAtividades(atividades: List<AtividadeSessaoEntity>)

    @Query("DELETE FROM atividades_sessao WHERE sessaoId = :sessaoId")
    suspend fun deleteAtividadesBySessao(sessaoId: Long)

    @Query("SELECT * FROM sessoes_aba WHERE criancaId = :criancaId ORDER BY id DESC")
    fun observeSessoesByCrianca(criancaId: Long): Flow<List<SessaoAbaEntity>>

    @Query("SELECT * FROM atividades_sessao WHERE sessaoId = :sessaoId")
    suspend fun getAtividadesBySessao(sessaoId: Long): List<AtividadeSessaoEntity>
}

@Dao
interface RotinaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rotina: RotinaEntity): Long

    @Update
    suspend fun update(rotina: RotinaEntity)

    @Delete
    suspend fun delete(rotina: RotinaEntity)

    @Query("SELECT * FROM rotinas_casa WHERE criancaId = :criancaId ORDER BY concluida ASC, horario ASC")
    fun observeByCrianca(criancaId: Long): Flow<List<RotinaEntity>>
}

@Dao
interface MapaSensorialDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MapaSensorialEntity): Long

    @Delete
    suspend fun delete(item: MapaSensorialEntity)

    @Query("SELECT * FROM mapa_sensorial WHERE criancaId = :criancaId ORDER BY id DESC")
    fun observeByCrianca(criancaId: Long): Flow<List<MapaSensorialEntity>>
}