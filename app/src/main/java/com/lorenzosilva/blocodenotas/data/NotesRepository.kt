package com.lorenzosilva.blocodenotas.data

import kotlinx.coroutines.flow.Flow

class NotesRepository(private val dao: NoteDao) {
    fun observeNotes(): Flow<List<Note>> = dao.observeAll()

    suspend fun save(note: Note): Long {
        val updated = note.copy(updatedAt = System.currentTimeMillis())
        return if (updated.id == 0L) dao.insert(updated) else {
            dao.update(updated)
            updated.id
        }
    }

    suspend fun delete(note: Note) = dao.delete(note)
}
