package com.lessons.androidpractice.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert
    suspend fun insert(note: Note): Long

    @Insert
    suspend fun insertAll(notes: List<Note>): List<Long>

    @Update
    suspend fun update(note: Note): Int

    @Delete
    suspend fun delete(note: Note): Int

    @Query("DELETE FROM note WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM note ORDER BY created_at DESC")
    fun observeAll(): Flow<List<Note>>

    @Query("SELECT * FROM note WHERE id = :id")
    suspend fun getById(id: Long): Note?

    @Query("SELECT * FROM note WHERE title LIKE '%' || :query || '%' ORDER BY created_at DESC")
    fun search(query: String): Flow<List<Note>>

    @Query("SELECT COUNT(*) FROM note")
    suspend fun count(): Int

    @Query("SELECT * FROM note WHERE created_at > :timestamp ORDER BY created_at DESC")
    suspend fun createdAfter(timestamp: Long): List<Note>
}
