package com.example.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada de Hilt. Sin esta anotacion no se genera el grafo de
 * dependencias para la app.
 */
@HiltAndroidApp
class NotesApplication : Application()
