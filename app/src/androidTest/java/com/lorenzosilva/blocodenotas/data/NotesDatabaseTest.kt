package com.lorenzosilva.blocodenotas.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotesDatabaseTest {
    private lateinit var database: NotesDatabase
    private lateinit var dao: NoteDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, NotesDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.noteDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertedNoteCanBeRead() = runBlocking {
        dao.insert(Note(title = "Compras", content = "Leite e pão"))
        val notes = dao.observeAll().first()
        assertEquals(1, notes.size)
        assertEquals("Compras", notes.first().title)
        assertEquals("Leite e pão", notes.first().content)
    }

    @Test
    fun favoriteNotesAppearFirst() = runBlocking {
        dao.insert(Note(title = "Normal", content = "", updatedAt = 100L))
        dao.insert(Note(title = "Favorita", content = "", isFavorite = true, updatedAt = 200L))
        val notes = dao.observeAll().first()
        assertEquals("Favorita", notes.first().title)
        assertTrue(notes.first().isFavorite)
    }

    @Test
    fun updatedNoteKeepsItsIdAndChangesContent() = runBlocking {
        val id = dao.insert(Note(title = "Rascunho", content = "Antigo"))
        val original = dao.observeAll().first().first()
        dao.update(original.copy(title = "Final", content = "Atualizado"))

        val updated = dao.observeAll().first().single()
        assertEquals(id, updated.id)
        assertEquals("Final", updated.title)
        assertEquals("Atualizado", updated.content)
    }

    @Test
    fun deletedNoteDisappearsFromDatabase() = runBlocking {
        val id = dao.insert(Note(title = "Temporária", content = ""))
        val inserted = dao.observeAll().first().single()
        assertEquals(id, inserted.id)

        dao.delete(inserted)

        assertTrue(dao.observeAll().first().isEmpty())
    }
}
