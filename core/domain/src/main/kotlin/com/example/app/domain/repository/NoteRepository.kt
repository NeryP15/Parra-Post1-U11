package com.example.app.domain.repository

import com.example.app.domain.model.Note
import kotlinx.coroutines.flow.Flow

/**
 * Contrato del repositorio de notas. El feature module depende EXCLUSIVAMENTE
 * de esta abstraccion (no de su implementacion), siguiendo el principio de
 * inversion de dependencias: la capa de dominio define la interfaz y la capa
 * de datos (en :app por simplicidad) la implementa.
 *
 * - getNotes() expone un Flow para que el feature pueda observar cambios.
 * - Las mutaciones son suspend para soportar I/O en background.
 */
interface NoteRepository {
    fun getNotes(): Flow<List<Note>>
    suspend fun addNote(note: Note)
    suspend fun deleteNote(id: String)
}
