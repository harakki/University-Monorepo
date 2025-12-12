package com.example.uni_mdp

object GameRepository {
    private val db get() = DatabaseProvider.db

    suspend fun createUser(user: User): Long {
        return db.userDao().insert(user)
    }

    suspend fun getUsers(): List<User> {
        return db.userDao().getAll()
    }

    suspend fun findUserById(id: Int): User? {
        return db.userDao().findById(id)
    }

    suspend fun insertRecord(record: Record): Long {
        return db.recordDao().insert(record)
    }

    suspend fun getRecordsWithUsers(): List<RecordWithUser> {
        return db.recordDao().getAllWithUsers()
    }

    suspend fun getUserRecords(userId: Int): List<Record> {
        return db.recordDao().getByUser(userId)
    }

    suspend fun getTopRecordForDifficulty(difficulty: Int): RecordWithUser? {
        return db.recordDao().getTopWithUsersByDifficulty(difficulty)
    }
}