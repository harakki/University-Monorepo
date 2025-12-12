package com.example.uni_mdp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface GoldRateDao {
    @Insert
    suspend fun insert(goldRate: GoldRate)
    
    @Query("SELECT * FROM gold_rates ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(): GoldRate?
    
    @Query("SELECT * FROM gold_rates ORDER BY timestamp DESC")
    suspend fun getAll(): List<GoldRate>
}
