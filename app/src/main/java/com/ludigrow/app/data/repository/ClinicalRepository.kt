package com.ludigrow.app.data.repository

import com.ludigrow.app.data.local.dao.*
import com.ludigrow.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

data class SessaoDetalhada(
    val sessao: SessaoAbaEntity,
    val atividades: List<AtividadeComAlvo>
) {
    val taxaAcertoGeral: Int
        get() {
            val totalTentativas = atividades.sumOf { it.atividade.tentativas }
            val totalAcertos = atividades.sumOf { it.atividade.acertos }
            return if (totalTentativas > 0) ((totalAcertos * 100.0) / totalTentativas).toInt() else 0
        }
}

data class AtividadeComAlvo(
    val atividade: AtividadeSessaoEntity,
    val tituloAlvo: String
)

data class PontoEvolucao(
    val data: String,
    val percentual: Int
)

data class AlvoEvolucao(
    val alvo: AlvoAbaEntity,
    val pontos: List<PontoEvolucao>,
    val criterioDominioAtingido: Boolean
) {
    val ultimoPercentual: Int
        get() = pontos.lastOrNull()?.percentual ?: 0
}

class ClinicalRepository(
    private val criancaDao: CriancaDao,
    private val alvoAbaDao: AlvoAbaDao,
    private val sessaoAbaDao: SessaoAbaDao,
    private val rotinaDao: RotinaDao,
    private val mapaSensorialDao: MapaSensorialDao
) {
    // --- CRUD 1: CRIANÇAS ---
    fun observeCriancasByAt(atId: Long): Flow<List<CriancaEntity>> =
        criancaDao.observeByAt(atId)

    fun observeCriancasByPaiEmail(email: String): Flow<List<CriancaEntity>> =
        criancaDao.observeByResponsavelEmail(email)

    suspend fun saveCrianca(crianca: CriancaEntity) {
        if (crianca.id == 0L) criancaDao.insert(crianca) else criancaDao.update(crianca)
    }

    suspend fun deleteCrianca(crianca: CriancaEntity) = criancaDao.delete(crianca)

    // --- CRUD 2: ALVOS / ATIVIDADES ABA ---
    fun observeAlvosByCrianca(criancaId: Long): Flow<List<AlvoAbaEntity>> =
        alvoAbaDao.observeByCrianca(criancaId)

    suspend fun saveAlvo(alvo: AlvoAbaEntity) {
        if (alvo.id == 0L) alvoAbaDao.insert(alvo) else alvoAbaDao.update(alvo)
    }

    suspend fun deleteAlvo(alvo: AlvoAbaEntity) = alvoAbaDao.delete(alvo)

    // --- CRUD 3: SESSÕES ABA ---
    fun observeSessoesByCrianca(criancaId: Long): Flow<List<SessaoAbaEntity>> =
        sessaoAbaDao.observeSessoesByCrianca(criancaId)

    suspend fun getSessaoDetalhada(sessao: SessaoAbaEntity): SessaoDetalhada {
        val atividades = sessaoAbaDao.getAtividadesBySessao(sessao.id)
        val alvosMap = alvoAbaDao.getByCriancaOnce(sessao.criancaId).associateBy { it.id }
        val detalhadas = atividades.map { atv ->
            AtividadeComAlvo(
                atividade = atv,
                tituloAlvo = alvosMap[atv.alvoId]?.titulo ?: "Atividade removida"
            )
        }
        return SessaoDetalhada(sessao = sessao, atividades = detalhadas)
    }

    suspend fun saveSessaoCompleta(
        sessao: SessaoAbaEntity,
        atividades: List<AtividadeSessaoEntity>
    ): Long {
        val sessaoId = if (sessao.id == 0L) {
            sessaoAbaDao.insertSessao(sessao)
        } else {
            sessaoAbaDao.updateSessao(sessao)
            sessaoAbaDao.deleteAtividadesBySessao(sessao.id)
            sessao.id
        }
        if (atividades.isNotEmpty()) {
            sessaoAbaDao.insertAtividades(atividades.map { it.copy(sessaoId = sessaoId) })
        }
        return sessaoId
    }

    suspend fun deleteSessao(sessao: SessaoAbaEntity) = sessaoAbaDao.deleteSessao(sessao)

    // --- CRUD 4: ROTINAS DA CASA (PAIS) ---
    fun observeRotinasByCrianca(criancaId: Long): Flow<List<RotinaEntity>> =
        rotinaDao.observeByCrianca(criancaId)

    suspend fun saveRotina(rotina: RotinaEntity) {
        if (rotina.id == 0L) rotinaDao.insert(rotina) else rotinaDao.update(rotina)
    }

    suspend fun deleteRotina(rotina: RotinaEntity) = rotinaDao.delete(rotina)

    // --- CRUD 5: MAPA DE REFORÇADORES E GATILHOS ---
    fun observeMapaSensorialByCrianca(criancaId: Long): Flow<List<MapaSensorialEntity>> =
        mapaSensorialDao.observeByCrianca(criancaId)

    suspend fun saveItemMapaSensorial(item: MapaSensorialEntity) =
        mapaSensorialDao.insert(item)

    suspend fun deleteItemMapaSensorial(item: MapaSensorialEntity) =
        mapaSensorialDao.delete(item)
}