package com.ludigrow.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "alvos_aba",
    foreignKeys = [
        ForeignKey(
            entity = CriancaEntity::class,
            parentColumns = ["id"],
            childColumns = ["criancaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["criancaId"])]
)
data class AlvoAbaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val criancaId: Long,
    val titulo: String,
    val categoria: String,
    val status: String = "Em andamento",
    val parametrosCsv: String = "Independente,Com Ajuda,Não Fez"
) {
    fun getParametrosList(): List<String> =
        parametrosCsv.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("Independente", "Com Ajuda", "Não Fez") }
}