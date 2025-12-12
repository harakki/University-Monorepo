package com.example.uni_mdp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "records")
data class Record(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val score: Int,
    val difficulty: Int,
    val timestamp: Long = System.currentTimeMillis()
)