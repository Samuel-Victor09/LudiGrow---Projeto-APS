package com.ludigrow.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sessoes_aba",
    foreignKeys = [
        ForeignKey(
            entity = CriancaEntity::class,
            parentColumns = ["id"],
            childColumns = ["criancaId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["atId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["criancaId"]), Index(value = ["atId"])]
)
data class SessaoAbaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val criancaId: Long,
    val atId: Long,
    val dataApenas: String,
    val dataHora: String,
    val observacoesGerais: String,
    val fotoUri: String? = null,
    val resumoEmpaticoIa: String = "",
    val dicaPraticaPais: String = ""
)