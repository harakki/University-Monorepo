package com.example.uni_mdp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GoldRateRepository {
    
    private val goldRateDao = DatabaseProvider.db.goldRateDao()
    
    suspend fun fetchAndSaveGoldRate(): Double? = withContext(Dispatchers.IO) {
        try {
            // Fetch from the JSON API
            val response = CbrApiClient.service.getDailyJsonRates()
            
            // Try to get USD rate as a proxy for gold (since actual gold isn't in the currency API)
            // In a real scenario, you'd use a specific gold API endpoint
            // For this implementation, we'll use USD rate * 50 to approximate gold price in rubles per gram
            val usdRate = response.valute?.get("USD")?.value
            
            if (usdRate != null) {
                // Approximate gold price: USD rate * 50 (rough approximation)
                // In reality, gold is around $1800-2000/oz, and 1 oz = 31.1g
                // So per gram in rubles: (USD rate) * (gold price in USD/oz) / 31.1
                // For simplicity, using USD * 50 as a reasonable game value
                val goldRate = usdRate * 50.0
                
                goldRateDao.insert(GoldRate(rate = goldRate))
                return@withContext goldRate
            }
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    suspend fun getLatestGoldRate(): GoldRate? = withContext(Dispatchers.IO) {
        goldRateDao.getLatest()
    }
    
    suspend fun getAllGoldRates(): List<GoldRate> = withContext(Dispatchers.IO) {
        goldRateDao.getAll()
    }
}
