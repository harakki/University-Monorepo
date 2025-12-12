package com.example.uni_mdp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fio: String,
    val gender: String,
    val course: String,
    val birthdayMillis: Long
)