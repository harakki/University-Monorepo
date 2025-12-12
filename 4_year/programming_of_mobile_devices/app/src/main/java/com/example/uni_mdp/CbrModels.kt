package com.example.uni_mdp

import com.google.gson.annotations.SerializedName

// Response from https://www.cbr-xml-daily.ru/daily_json.js
data class CbrDailyJsonResponse(
    @SerializedName("Date")
    val date: String?,
    
    @SerializedName("PreviousDate")
    val previousDate: String?,
    
    @SerializedName("PreviousURL")
    val previousURL: String?,
    
    @SerializedName("Timestamp")
    val timestamp: String?,
    
    @SerializedName("Valute")
    val valute: Map<String, ValuteInfo>?
)

data class ValuteInfo(
    @SerializedName("ID")
    val id: String?,
    
    @SerializedName("NumCode")
    val numCode: String?,
    
    @SerializedName("CharCode")
    val charCode: String?,
    
    @SerializedName("Nominal")
    val nominal: Int?,
    
    @SerializedName("Name")
    val name: String?,
    
    @SerializedName("Value")
    val value: Double?,
    
    @SerializedName("Previous")
    val previous: Double?
)
