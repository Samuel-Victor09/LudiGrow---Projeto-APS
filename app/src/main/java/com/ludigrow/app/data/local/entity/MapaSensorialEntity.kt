package com.ludigrow.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mapa_sensorial",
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
data class MapaSensorialEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val criancaId: Long,
    val tipo: String,          // "REFORCADOR" ou "GATILHO"
    val descricao: String,     // Ex: "Bolha de sabão", "Barulho de liquidificador"
    val adicionadoPor: String  // Ex: "AT Carolina" ou "Pai João"
)