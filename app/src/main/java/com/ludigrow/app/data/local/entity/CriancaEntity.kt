package com.ludigrow.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "criancas",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["atId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["atId"])]
)
data class CriancaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nome: String,
    val dataNascimento: String,
    val nivelSuporte: String, // Ex: "Nível 1", "Nível 2", "Nível 3"
    val atId: Long,
    val responsavelEmail: String
)