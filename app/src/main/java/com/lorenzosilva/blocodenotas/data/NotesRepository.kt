package com.lorenzosilva.blocodenotas.data

import kotlinx.coroutines.flow.Flow

class NotesRepository(private val dao: NoteDao) {
    fun observeNotes(): Flow<List<Note>> = dao.observeAll()
    suspend fun save(note: Note) {
        val updated = note.copy(updatedAt = System.currentTimeMillis())
        if (updated.id == 0L) dao.insert(updated) else dao.update(updated)
    }
    suspend fun delete(note: Note) = dao.delete(note)
}
