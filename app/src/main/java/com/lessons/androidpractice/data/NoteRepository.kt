package com.lessons.androidpractice.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface NoteRepository
{
    fun observeNotes(query: String): Flow<List<Note>>

    suspend fun getNote(id: Long): Note?

    suspend fun addNote(title: String, body: String = ""): Long

    suspend fun deleteNote(note: Note)
}

class RoomNoteRepository @Inject constructor(private val noteDao: NoteDao) : NoteRepository
{
    init
    {
        println("created RoomNoteRepository")
    }

    override fun observeNotes(query: String): Flow<List<Note>> =
        if (query.isBlank()) noteDao.observeAll() else noteDao.search(query.trim())

    override suspend fun getNote(id: Long): Note? = noteDao.getById(id)

    override suspend fun addNote(title: String, body: String): Long = noteDao.insert(Note(title = title, body = body))

    override suspend fun deleteNote(note: Note)
    {
        noteDao.delete(note)
    }
}

// In-memory notes with sample data: used by the -PfakeData=true build and by unit tests
class FakeNoteRepository @Inject constructor() : NoteRepository
{
    private val notes = MutableStateFlow(
        listOf(
            Note(id = 1, title = "Sample: buy milk", createdAt = 1_000),
            Note(id = 2, title = "Sample: read lecture 22", createdAt = 2_000),
            Note(id = 3, title = "Sample: practice Hilt", createdAt = 3_000)
        )
    )

    override fun observeNotes(query: String): Flow<List<Note>> = notes.map { list ->
        list.filter { it.title.contains(query.trim(), ignoreCase = true) }.sortedByDescending { it.createdAt }
    }

    override suspend fun getNote(id: Long): Note? = notes.value.find { it.id == id }

    override suspend fun addNote(title: String, body: String): Long
    {
        val id = (notes.value.maxOfOrNull { it.id } ?: 0) + 1
        notes.value = notes.value + Note(id = id, title = title, body = body, createdAt = System.currentTimeMillis())
        return id
    }

    override suspend fun deleteNote(note: Note)
    {
        notes.value = notes.value.filter { it.id != note.id }
    }
}
