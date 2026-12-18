package com.ludigrow.app.data.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class AiSummaryResult(
    val resumoEmpatico: String,
    val dicaPratica: String,
    val origemIaLocal: Boolean
)

class OllamaAiSummarizer(
    // 10.0.2.2 aponta para o localhost do seu PC quando rodando no Android Emulator.
    // Se testar em celular físico no mesmo Wi-Fi, troque pelo IPv4 do seu PC (ex: http://192.168.0.15:11434/api/generate).
    private val endpointUrl: String = "http://10.0.2.2:11434/api/generate",
    private val modelName: String = "ludigrow-aba"
) {

    suspend fun gerarResumoSessao(
        nomeCrianca: String,
        atividadesResumo: List<String>,
        taxaAcertoGeral: Int,
        observacoes: String
    ): AiSummaryResult = withContext(Dispatchers.IO) {
        val prompt = buildPrompt(nomeCrianca, atividadesResumo, observacoes)

        try {
            val rawResponse = callOllama(prompt)
            val parsed = parseResponse(rawResponse)
            if (parsed != null) {
                return@withContext parsed
            }
        } catch (_: Exception) {
            // Se o Ollama estiver desligado ou der timeout, cai automaticamente no fallback abaixo
        }

        gerarFallbackOffline(nomeCrianca, atividadesResumo, taxaAcertoGeral, observacoes)
    }

    private fun buildPrompt(
        nomeCrianca: String,
        atividadesResumo: List<String>,
        observacoes: String
    ): String {
        val atividadesTexto = if (atividadesResumo.isEmpty()) {
            "Atividades livres de interação"
        } else {
            atividadesResumo.joinToString("; ")
        }
        val obsTexto = observacoes.ifBlank { "Sem observações adicionais." }
        return "Criança: $nomeCrianca. Atividades: $atividadesTexto. Observações: $obsTexto"
    }

    private fun callOllama(prompt: String): String {
        val connection = (URL(endpointUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            connectTimeout = 5000
            readTimeout = 25000
            doOutput = true
        }

        val payload = JSONObject().apply {
            put("model", modelName)
            put("prompt", prompt)
            put("stream", false)
        }

        try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IllegalStateException("Ollama HTTP ${connection.responseCode}")
            }

            val body = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use {
                it.readText()
            }
            return JSONObject(body).optString("response", "").trim()
        } finally {
            connection.disconnect()
        }
    }

    private fun parseResponse(text: String): AiSummaryResult? {
        if (text.isBlank()) return null

        val resumoRegex = Regex("(?is)RESUMO:\\s*(.+?)(?=\\n\\s*DICA:|$)")
        val dicaRegex = Regex("(?is)DICA:\\s*(.+)")

        val resumo = resumoRegex.find(text)?.groupValues?.get(1)?.trim()
        val dica = dicaRegex.find(text)?.groupValues?.get(1)?.trim()

        if (resumo.isNullOrBlank()) return null

        return AiSummaryResult(
            resumoEmpatico = resumo,
            dicaPratica = dica.orEmpty().ifBlank {
                "Reserve alguns minutos hoje para brincar junto e elogiar cada pequena conquista."
            },
            origemIaLocal = true
        )
    }

    private fun gerarFallbackOffline(
        nomeCrianca: String,
        atividadesResumo: List<String>,
        taxaAcertoGeral: Int,
        observacoes: String
    ): AiSummaryResult {
        val resumo = buildString {
            append("Hoje $nomeCrianca participou das atividades propostas na sessão")
            if (atividadesResumo.isNotEmpty()) {
                append(" com cerca de $taxaAcertoGeral% de respostas independentes")
            }
            append(". ")
            if (taxaAcertoGeral >= 80) {
                append("Foi um excelente desempenho, mostrando bastante autonomia e engajamento!")
            } else if (taxaAcertoGeral >= 50) {
                append("Está evoluindo de forma constante, respondendo muito bem aos incentivos da sessão.")
            } else {
                append("Ainda precisou de apoio em algumas etapas, o que faz parte natural do processo de aprendizagem.")
            }
            if (observacoes.isNotBlank()) {
                append(" Nota da sessão: $observacoes")
            }
        }

        val dica = "Em casa, celebre cada tentativa de $nomeCrianca com elogios imediatos e usando seus brinquedos favoritos."

        return AiSummaryResult(
            resumoEmpatico = resumo,
            dicaPratica = dica,
            origemIaLocal = false
        )
    }
}