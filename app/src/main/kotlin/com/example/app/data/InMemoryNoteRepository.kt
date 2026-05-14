package com.example.app.data

import com.example.app.domain.model.Note
import com.example.app.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementacion en memoria del NoteRepository.
 *
 * Vive en :app porque es la capa donde se conoce la decision de
 * "como persistir" - el feature ignora completamente este detalle.
 * Es facil de reemplazar por una implementacion Room/Retrofit sin
 * tocar el modulo de notes.
 *
 * Singleton: una sola instancia comparte la fuente de verdad entre
 * cualquier ViewModel que lo inyecte.
 */
@Singleton
class InMemoryNoteRepository @Inject constructor() : NoteRepository {

    private val notes = MutableStateFlow(initialNotes())

    override fun getNotes(): Flow<List<Note>> = notes.asStateFlow()

    override suspend fun addNote(note: Note) {
        notes.update { current -> current + note }
    }

    override suspend fun deleteNote(id: String) {
        notes.update { current -> current.filterNot { it.id == id } }
    }

    private fun initialNotes(): List<Note> = listOf(
        Note(
            id = UUID.randomUUID().toString(),
            title = "Bienvenido a Notes",
            content = "Esta nota se genera al iniciar la app para que la pantalla muestre el estado Success.",
        ),
        Note(
            id = UUID.randomUUID().toString(),
            title = "Arquitectura reactiva",
            content = "El feature lee estado desde StateFlow y reacciona a eventos desde SharedFlow.",
        ),
    )
}
