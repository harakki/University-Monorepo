package com.example.uni_mdp

import androidx.compose.runtime.mutableStateOf

object SessionManager {
    var currentUserId = mutableStateOf<Int?>(null)

    var currentDifficulty = mutableStateOf(1)
}