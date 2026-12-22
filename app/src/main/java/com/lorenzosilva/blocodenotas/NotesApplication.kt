package com.lorenzosilva.blocodenotas

import android.app.Application
import com.lorenzosilva.blocodenotas.data.NotesDatabase
import com.lorenzosilva.blocodenotas.data.NotesRepository

class NotesApplication : Application() {
    val database by lazy { NotesDatabase.getDatabase(this) }
    val repository by lazy { NotesRepository(database.noteDao()) }
}
