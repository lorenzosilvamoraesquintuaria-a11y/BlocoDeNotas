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
        dao.insert(Note(title = "Normal", content = ""))
        dao.insert(Note(title = "Favorita", content = "", isFavorite = true))
        val notes = dao.observeAll().first()
        assertEquals("Favorita", notes.first().title)
        assertTrue(notes.first().isFavorite)
    }
}
