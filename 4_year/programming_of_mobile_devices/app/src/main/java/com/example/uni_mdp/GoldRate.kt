package com.example.uni_mdp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gold_rates")
data class GoldRate(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val rate: Double,
    val timestamp: Long = System.currentTimeMillis()
)
