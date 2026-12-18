package com.ludigrow.app.ui.clinical

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ludigrow.app.data.ai.OllamaAiSummarizer
import com.ludigrow.app.data.local.entity.*
import com.ludigrow.app.data.repository.AlvoEvolucao
import com.ludigrow.app.data.repository.ClinicalRepository
import com.ludigrow.app.data.repository.PontoEvolucao
import com.ludigrow.app.data.repository.SessaoDetalhada
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ClinicalViewModel(
    private val repository: ClinicalRepository,
    private val aiSummarizer: OllamaAiSummarizer = OllamaAiSummarizer()
) : ViewModel() {

    private val _criancas = MutableStateFlow<List<CriancaEntity>>(emptyList())
    val criancas: StateFlow<List<CriancaEntity>> = _criancas.asStateFlow()

    private val _selectedCrianca = MutableStateFlow<CriancaEntity?>(null)
    val selectedCrianca: StateFlow<CriancaEntity?> = _selectedCrianca.asStateFlow()

    private val _alvos = MutableStateFlow<List<AlvoAbaEntity>>(emptyList())
    val alvos: StateFlow<List<AlvoAbaEntity>> = _alvos.asStateFlow()

    private val _sessoesDetalhadas = MutableStateFlow<List<SessaoDetalhada>>(emptyList())
    val sessoesDetalhadas: StateFlow<List<SessaoDetalhada>> = _sessoesDetalhadas.asStateFlow()

    private val _evolucaoAlvos = MutableStateFlow<List<AlvoEvolucao>>(emptyList())
    val evolucaoAlvos: StateFlow<List<AlvoEvolucao>> = _evolucaoAlvos.asStateFlow()

    private val _rotinas = MutableStateFlow<List<RotinaEntity>>(emptyList())
    val rotinas: StateFlow<List<RotinaEntity>> = _rotinas.asStateFlow()

    private val _mapaSensorial = MutableStateFlow<List<MapaSensorialEntity>>(emptyList())
    val mapaSensorial: StateFlow<List<MapaSensorialEntity>> = _mapaSensorial.asStateFlow()

    private val _isGeneratingAi = MutableStateFlow(false)
    val isGeneratingAi: StateFlow<Boolean> = _isGeneratingAi.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private var criancasJob: Job? = null
    private var detalhesJobs: MutableList<Job> = mutableListOf()

    fun loadCriancasForAt(atId: Long) {
        criancasJob?.cancel()
        criancasJob = viewModelScope.launch(Dispatchers.IO) {
            repository.observeCriancasByAt(atId).collectLatest { list ->
                _criancas.value = list
            }
        }
    }

    fun loadCriancasForPai(email: String) {
        criancasJob?.cancel()
        criancasJob = viewModelScope.launch(Dispatchers.IO) {
            repository.observeCriancasByPaiEmail(email).collectLatest { list ->
                _criancas.value = list
                if (list.isNotEmpty() && (_selectedCrianca.value == null || list.none { it.id == _selectedCrianca.value?.id })) {
                    selectCrianca(list.first())
                }
            }
        }
    }

    fun selectCrianca(crianca: CriancaEntity) {
        _selectedCrianca.value = crianca
        detalhesJobs.forEach { it.cancel() }
        detalhesJobs.clear()

        detalhesJobs += viewModelScope.launch(Dispatchers.IO) {
            repository.observeAlvosByCrianca(crianca.id).collectLatest {
                _alvos.value = it
                recalcularEvolucao()
            }
        }
        detalhesJobs += viewModelScope.launch(Dispatchers.IO) {
            repository.observeSessoesByCrianca(crianca.id).collectLatest { sessoes ->
                _sessoesDetalhadas.value = sessoes.map { repository.getSessaoDetalhada(it) }
                recalcularEvolucao()
            }
        }
        detalhesJobs += viewModelScope.launch(Dispatchers.IO) {
            repository.observeRotinasByCrianca(crianca.id).collectLatest { _rotinas.value = it }
        }
        detalhesJobs += viewModelScope.launch(Dispatchers.IO) {
            repository.observeMapaSensorialByCrianca(crianca.id).collectLatest { _mapaSensorial.value = it }
        }
    }

    private fun recalcularEvolucao() {
        val sessoesCronologicas = _sessoesDetalhadas.value.reversed() // mais antigas -> mais recentes
        val calculadas = _alvos.value.map { alvo ->
            val pontos = sessoesCronologicas.mapNotNull { det ->
                val atv = det.atividades.firstOrNull { it.atividade.alvoId == alvo.id } ?: return@mapNotNull null
                val pct = if (atv.atividade.tentativas > 0) {
                    ((atv.atividade.acertos * 100.0) / atv.atividade.tentativas).toInt()
                } else 0
                PontoEvolucao(data = det.sessao.dataApenas.take(5), percentual = pct)
            }
            // Critério de Domínio ABA: >= 80% nas últimas 3 sessões consecutivas
            val dominioAtingido = pontos.size >= 3 && pontos.takeLast(3).all { it.percentual >= 80 }
            AlvoEvolucao(
                alvo = alvo,
                pontos = pontos,
                criterioDominioAtingido = dominioAtingido
            )
        }
        _evolucaoAlvos.value = calculadas
    }

    // --- CRUD 1: CRIANÇAS ---
    fun saveCrianca(
        id: Long = 0,
        nome: String,
        dataNascimento: String,
        nivelSuporte: String,
        atId: Long,
        responsavelEmail: String
    ) {
        if (nome.isBlank() || dataNascimento.isBlank() || responsavelEmail.isBlank()) {
            _feedbackMessage.value = "Preencha todos os campos da criança."
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveCrianca(
                CriancaEntity(
                    id = id,
                    nome = nome.trim(),
                    dataNascimento = dataNascimento.trim(),
                    nivelSuporte = nivelSuporte.trim().ifBlank { "Nível 1" },
                    atId = atId,
                    responsavelEmail = responsavelEmail.trim().lowercase()
                )
            )
            _feedbackMessage.value = if (id == 0L) "Criança cadastrada!" else "Criança atualizada!"
        }
    }

    fun deleteCrianca(crianca: CriancaEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteCrianca(crianca)
            if (_selectedCrianca.value?.id == crianca.id) _selectedCrianca.value = null
            _feedbackMessage.value = "Criança removida."
        }
    }

    // --- CRUD 2: ALVOS / ATIVIDADES ABA ---
    fun saveAlvo(
        id: Long = 0,
        criancaId: Long,
        titulo: String,
        categoria: String,
        status: String,
        parametrosCsv: String
    ) {
        if (titulo.isBlank() || categoria.isBlank()) {
            _feedbackMessage.value = "Informe título e categoria da atividade."
            return
        }
        val cleanParams = parametrosCsv.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(",")
            .ifBlank { "Independente,Com Ajuda,Não Fez" }

        viewModelScope.launch(Dispatchers.IO) {
            repository.saveAlvo(
                AlvoAbaEntity(
                    id = id,
                    criancaId = criancaId,
                    titulo = titulo.trim(),
                    categoria = categoria.trim(),
                    status = status.trim().ifBlank { "Em andamento" },
                    parametrosCsv = cleanParams
                )
            )
            _feedbackMessage.value = if (id == 0L) "Atividade criada!" else "Atividade atualizada!"
        }
    }

    fun deleteAlvo(alvo: AlvoAbaEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteAlvo(alvo)
            _feedbackMessage.value = "Atividade removida."
        }
    }

    // --- CRUD 3: SESSÕES ABA + RESUMO IA LOCAL (OLLAMA) ---
    fun saveSessao(
        criancaId: Long,
        atId: Long,
        observacoesGerais: String,
        dicaPraticaPais: String,
        fotoUri: String?,
        atividades: List<AtividadeSessaoEntity>,
        onComplete: () -> Unit = {}
    ) {
        val now = Date()
        val dataApenas = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(now)
        val dataHora = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(now)

        val nomeCrianca = _selectedCrianca.value?.nome ?: "a criança"
        val alvosMap = _alvos.value.associateBy { it.id }

        val atividadesTexto = atividades.map { atv ->
            val titulo = alvosMap[atv.alvoId]?.titulo ?: "Atividade"
            val params = atv.getContagensMap().entries.joinToString(", ") { "${it.key}:${it.value}" }
            "$titulo ($params, Total:${atv.tentativas})"
        }

        val totalTentativas = atividades.sumOf { it.tentativas }
        val totalAcertos = atividades.sumOf { it.acertos }
        val taxaGeral = if (totalTentativas > 0) ((totalAcertos * 100.0) / totalTentativas).toInt() else 0

        viewModelScope.launch(Dispatchers.IO) {
            _isGeneratingAi.value = true
            try {
                val aiResult = aiSummarizer.gerarResumoSessao(
                    nomeCrianca = nomeCrianca,
                    atividadesResumo = atividadesTexto,
                    taxaAcertoGeral = taxaGeral,
                    observacoes = observacoesGerais.trim()
                )

                val dicaFinal = dicaPraticaPais.trim().ifBlank { aiResult.dicaPratica }

                repository.saveSessaoCompleta(
                    sessao = SessaoAbaEntity(
                        criancaId = criancaId,
                        atId = atId,
                        dataApenas = dataApenas,
                        dataHora = dataHora,
                        observacoesGerais = observacoesGerais.trim(),
                        fotoUri = fotoUri,
                        resumoEmpaticoIa = aiResult.resumoEmpatico,
                        dicaPraticaPais = dicaFinal
                    ),
                    atividades = atividades
                )

                _feedbackMessage.value = if (aiResult.origemIaLocal) {
                    "Sessão salva com resumo gerado pela IA (Ollama)!"
                } else {
                    "Sessão salva (resumo gerado no modo offline)!"
                }
            } finally {
                _isGeneratingAi.value = false
                withContext(Dispatchers.Main) { onComplete() }
            }
        }
    }

    fun deleteSessao(sessao: SessaoAbaEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSessao(sessao)
            _feedbackMessage.value = "Sessão excluída."
        }
    }

    // --- CRUD 4: ROTINAS DA CASA + PONTE DICA -> ROTINA ---
    fun saveRotina(
        id: Long = 0,
        criancaId: Long,
        titulo: String,
        descricao: String,
        horario: String,
        concluida: Boolean = false,
        fotoEvidenciaUri: String? = null
    ) {
        if (titulo.isBlank()) {
            _feedbackMessage.value = "Informe o título da rotina."
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveRotina(
                RotinaEntity(
                    id = id,
                    criancaId = criancaId,
                    titulo = titulo.trim(),
                    descricao = descricao.trim(),
                    horario = horario.trim().ifBlank { "Livre" },
                    concluida = concluida,
                    fotoEvidenciaUri = fotoEvidenciaUri
                )
            )
            _feedbackMessage.value = if (id == 0L) "Rotina adicionada!" else "Rotina atualizada!"
        }
    }

    fun transformarDicaEmRotina(criancaId: Long, dica: String) {
        if (dica.isBlank()) return
        val resumoTitulo = if (dica.length > 36) dica.take(36).trimEnd() + "..." else dica.trim()
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveRotina(
                RotinaEntity(
                    criancaId = criancaId,
                    titulo = "Prática: $resumoTitulo",
                    descricao = dica.trim(),
                    horario = "Em casa",
                    concluida = false
                )
            )
            _feedbackMessage.value = "Dica adicionada às Rotinas da Casa!"
        }
    }

    fun toggleRotinaConcluida(rotina: RotinaEntity, fotoUri: String? = rotina.fotoEvidenciaUri) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveRotina(
                rotina.copy(
                    concluida = !rotina.concluida,
                    fotoEvidenciaUri = fotoUri
                )
            )
        }
    }

    fun deleteRotina(rotina: RotinaEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteRotina(rotina)
            _feedbackMessage.value = "Rotina removida."
        }
    }

    // --- CRUD 5: MAPA DE REFORÇADORES E GATILHOS ---
    fun addItemMapaSensorial(
        criancaId: Long,
        tipo: String,
        descricao: String,
        adicionadoPor: String
    ) {
        if (descricao.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveItemMapaSensorial(
                MapaSensorialEntity(
                    criancaId = criancaId,
                    tipo = tipo,
                    descricao = descricao.trim(),
                    adicionadoPor = adicionadoPor
                )
            )
            _feedbackMessage.value = if (tipo == "REFORCADOR") "Reforçador adicionado!" else "Gatilho sensorial registrado!"
        }
    }

    fun deleteItemMapaSensorial(item: MapaSensorialEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteItemMapaSensorial(item)
            _feedbackMessage.value = "Item removido do mapa."
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    class Factory(private val repository: ClinicalRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ClinicalViewModel(repository) as T
        }
    }
}