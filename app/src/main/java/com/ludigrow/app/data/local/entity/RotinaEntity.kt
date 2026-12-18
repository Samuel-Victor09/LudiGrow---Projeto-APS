package com.ludigrow.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "rotinas_casa",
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
data class RotinaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val criancaId: Long,
    val titulo: String,
    val descricao: String,
    val horario: String, // Ex: "13:00", "20:00"
    val concluida: Boolean = false,
    val fotoEvidenciaUri: String? = null
)