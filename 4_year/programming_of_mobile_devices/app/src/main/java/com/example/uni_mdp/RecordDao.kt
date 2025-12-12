package com.example.uni_mdp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

data class RecordWithUser(
    val recordId: Int,
    val userId: Int,
    val fio: String,
    val score: Int,
    val difficulty: Int,
    val timestamp: Long
)

@Dao
interface RecordDao {
    @Insert
    suspend fun insert(record: Record): Long

    @Query("""
        SELECT r.id as recordId, u.id as userId, u.fio as fio, r.score as score, r.difficulty as difficulty, r.timestamp as timestamp
        FROM records r
        JOIN users u ON r.userId = u.id
        ORDER BY r.score DESC, r.timestamp ASC
    """)
    suspend fun getAllWithUsers(): List<RecordWithUser>

    @Query("SELECT * FROM records WHERE userId = :userId ORDER BY score DESC")
    suspend fun getByUser(userId: Int): List<Record>

    @Query("""
        SELECT r.id as recordId, u.id as userId, u.fio as fio, r.score as score, r.difficulty as difficulty, r.timestamp as timestamp
        FROM records r
        JOIN users u ON r.userId = u.id
        WHERE r.difficulty = :difficulty
        ORDER BY r.score DESC, r.timestamp ASC
        LIMIT 1
    """)
    suspend fun getTopWithUsersByDifficulty(difficulty: Int): RecordWithUser?
}