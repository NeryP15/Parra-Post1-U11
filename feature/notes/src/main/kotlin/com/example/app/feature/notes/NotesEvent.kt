package com.example.app.feature.notes

/**
 * Eventos one-shot que la pantalla debe procesar exactamente UNA vez por
 * emision (navegacion, snackbars, toasts). Se emiten via SharedFlow para
 * que NO sobrevivan a rotaciones: si ya fueron procesados, no se repiten.
 *
 * Diferencia clave con NotesUiState:
 *   - State: descripcion declarativa de lo que se debe renderizar (reentrante).
 *   - Event: orden imperativa que se ejecuta una sola vez (no reentrante).
 */
sealed class NotesEvent {
    data class NavigateToDetail(val noteId: String) : NotesEvent()
    data object NoteDeleted : NotesEvent()
}
