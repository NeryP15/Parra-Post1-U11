package com.example.app.di

import com.example.app.data.InMemoryNoteRepository
import com.example.app.domain.repository.NoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Conecta el contrato del dominio (:core:domain) con la implementacion
 * concreta (:app/data). Asi el feature pide NoteRepository y Hilt le
 * entrega InMemoryNoteRepository sin que el feature sepa cual es.
 *
 * @Binds es preferible a @Provides cuando solo hay que mapear interface ->
 * implementation: genera menos codigo y es mas eficiente.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindNoteRepository(
        impl: InMemoryNoteRepository,
    ): NoteRepository
}
