package com.ludigrow.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "atividades_sessao",
    foreignKeys = [
        ForeignKey(
            entity = SessaoAbaEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessaoId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AlvoAbaEntity::class,
            parentColumns = ["id"],
            childColumns = ["alvoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sessaoId"]), Index(value = ["alvoId"])]
)
data class AtividadeSessaoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sessaoId: Long,
    val alvoId: Long,
    val tentativas: Int, // Soma de todos os parâmetros
    val acertos: Int,    // Contagem do 1º parâmetro (ex: Independente / Acerto)
    val contagensSerialized: String = "" // Ex: "Independente=6|Com Ajuda=2|Não Fez=2"
) {
    fun getContagensMap(): Map<String, Int> {
        if (contagensSerialized.isBlank()) return emptyMap()
        return contagensSerialized.split("|")
            .mapNotNull { entry ->
                val parts = entry.split("=")
                if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
            }
            .toMap()
    }

    companion object {
        fun serializeContagens(map: Map<String, Int>): String =
            map.entries.joinToString("|") { "${it.key}=${it.value}" }
    }
}