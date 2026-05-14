package com.example.app.domain.model

/**
 * Entidad de dominio que representa una nota. Es un POJO inmutable,
 * sin dependencias de Android ni de frameworks de persistencia, lo
 * que permite reusarla desde cualquier capa (ui, data, tests).
 */
data class Note(
    val id: String,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
)
