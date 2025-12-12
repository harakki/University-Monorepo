package com.example.uni_mdp

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uni_mdp.GameSettings.bonusInterval
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

data class GameState(
    val cockroaches: List<Cockroach> = emptyList(),
    val score: Int = 0,
    val remainingTime: Int = GameSettings.roundDuration,
    val gameOver: Boolean = false,
    val bonusVisible: Boolean = false,
    val bonusX: Float = 0f,
    val bonusY: Float = 0f,
    val bonusActive: Boolean = false,
    val bonusRemainingTime: Int = 0,
    val goldenCockroachVisible: Boolean = false,
    val goldenCockroachX: Float = 0f,
    val goldenCockroachY: Float = 0f
)

data class Cockroach(
    val id: String,
    val x: Float,
    val y: Float,
    val speedX: Float,
    val speedY: Float,
    val imageRes: Int,
    val originalSpeedX: Float = speedX,
    val originalSpeedY: Float = speedY
)

class GameViewModel : ViewModel() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState = _gameState.asStateFlow()

    private val insectImages = listOf(
        R.drawable.homyak,
        R.drawable.homyachka,
        R.drawable.svinka
    )

    private var screenWidthDp = 0f
    private var screenHeightDp = 0f

    private val gameLoopStarted = mutableStateOf(false)

    private var spawnAccumulatorMs: Long = 0L
    private var secondAccumulatorMs: Long = 0L
    private var bonusSpawnAccumulatorMs: Long = 0L
    private var bonusActiveAccumulatorMs: Long = 0L
    private var goldenCockroachAccumulatorMs: Long = 0L

    // Accelerometer data
    private var tiltX: Float = 0f
    private var tiltY: Float = 0f

    fun updateTilt(x: Float, y: Float) {
        tiltX = x
        tiltY = y
    }

    fun setScreenSizeAndStart(width: Float, height: Float) {
        screenWidthDp = width
        screenHeightDp = height
        if (!gameLoopStarted.value) {
            gameLoopStarted.value = true
            startGameLoop()
        }
    }

    private fun hitPointsForDifficulty(difficulty: Int): Int = when (difficulty) {
        1 -> 10
        2 -> 12
        3 -> 15
        else -> 10
    }

    private fun missPenaltyForDifficulty(difficulty: Int): Int = when (difficulty) {
        1 -> 0
        2 -> 5
        3 -> 10
        else -> 0
    }

    private fun baseSpawnIntervalMsForDifficulty(difficulty: Int): Long = when (difficulty) {
        1 -> 1000L
        2 -> 600L
        3 -> 350L
        else -> 1000L
    }

    fun onCockroachClicked(id: String) {
        val currentState = _gameState.value
        if (currentState.gameOver) return

        val updatedCockroaches = currentState.cockroaches.filter { it.id != id }

        val difficulty = SessionManager.currentDifficulty.value
        val delta = hitPointsForDifficulty(difficulty)

        _gameState.value = currentState.copy(
            cockroaches = updatedCockroaches,
            score = currentState.score + delta
        )
    }

    fun onBackgroundClicked() {
        val currentState = _gameState.value
        if (currentState.gameOver) return

        val difficulty = SessionManager.currentDifficulty.value
        val penalty = missPenaltyForDifficulty(difficulty)

        _gameState.value = currentState.copy(
            score = currentState.score - penalty
        )
    }

    fun onBonusClicked() {
        val currentState = _gameState.value
        if (currentState.gameOver || !currentState.bonusVisible) return

        // Save original velocities and reset to 0 for bonus mode
        val cockroachesWithSavedVelocities = currentState.cockroaches.map { cockroach ->
            cockroach.copy(
                originalSpeedX = cockroach.speedX,
                originalSpeedY = cockroach.speedY,
                speedX = 0f,
                speedY = 0f
            )
        }

        // Activate bonus for 10 seconds
        _gameState.value = currentState.copy(
            cockroaches = cockroachesWithSavedVelocities,
            bonusVisible = false,
            bonusActive = true,
            bonusRemainingTime = 10
        )
    }

    fun onGoldenCockroachClicked() {
        val currentState = _gameState.value
        if (currentState.gameOver || !currentState.goldenCockroachVisible) return

        viewModelScope.launch {
            // Get the latest gold rate from database
            val goldRate = GoldRateRepository.getLatestGoldRate()
            val goldValue = goldRate?.rate ?: 5000.0 // Default value if not available
            
            // Calculate points based on gold rate (divide by 100 to make it reasonable)
            val points = (goldValue / 100).toInt()
            
            _gameState.value = currentState.copy(
                goldenCockroachVisible = false,
                score = currentState.score + points
            )
        }
    }

    private fun startGameLoop() {
        viewModelScope.launch {
            var lastTick = System.currentTimeMillis()

            spawnAccumulatorMs = 0L
            secondAccumulatorMs = 0L
            bonusSpawnAccumulatorMs = 0L
            bonusActiveAccumulatorMs = 0L
            goldenCockroachAccumulatorMs = 0L

            while (_gameState.value.remainingTime > 0) {
                val now = System.currentTimeMillis()
                val elapsed = now - lastTick
                lastTick = now

                secondAccumulatorMs += elapsed
                if (secondAccumulatorMs >= 1000L) {
                    val secondsPassed = (secondAccumulatorMs / 1000L).toInt()
                    val newTime = (_gameState.value.remainingTime - secondsPassed).coerceAtLeast(0)
                    _gameState.value = _gameState.value.copy(remainingTime = newTime)
                    secondAccumulatorMs -= secondsPassed * 1000L
                }

                // Handle bonus spawning (every bonusInterval seconds)
                bonusSpawnAccumulatorMs += elapsed
                if (bonusSpawnAccumulatorMs >= bonusInterval * 1000L && !_gameState.value.bonusVisible && !_gameState.value.bonusActive) {
                    val bonusSizeDp = 60f
                    val bonusX = Random.nextFloat() * (screenWidthDp - bonusSizeDp)
                    val bonusY = Random.nextFloat() * (screenHeightDp - bonusSizeDp)
                    _gameState.value = _gameState.value.copy(
                        bonusVisible = true,
                        bonusX = bonusX,
                        bonusY = bonusY
                    )
                    bonusSpawnAccumulatorMs = 0L
                }

                // Handle bonus active timer
                if (_gameState.value.bonusActive) {
                    bonusActiveAccumulatorMs += elapsed
                    if (bonusActiveAccumulatorMs >= 1000L) {
                        val secondsPassed = (bonusActiveAccumulatorMs / 1000L).toInt()
                        val newBonusTime = (_gameState.value.bonusRemainingTime - secondsPassed).coerceAtLeast(0)
                        _gameState.value = _gameState.value.copy(bonusRemainingTime = newBonusTime)
                        bonusActiveAccumulatorMs -= secondsPassed * 1000L

                        if (newBonusTime <= 0) {
                            // Restore original velocities when bonus expires
                            val cockroachesWithRestoredVelocities = _gameState.value.cockroaches.map { cockroach ->
                                cockroach.copy(
                                    speedX = cockroach.originalSpeedX,
                                    speedY = cockroach.originalSpeedY
                                )
                            }
                            _gameState.value = _gameState.value.copy(
                                bonusActive = false,
                                cockroaches = cockroachesWithRestoredVelocities
                            )
                        }
                    }
                    bonusSpawnAccumulatorMs = 0L
                }

                // Handle golden cockroach spawning (every 20 seconds)
                goldenCockroachAccumulatorMs += elapsed
                if (goldenCockroachAccumulatorMs >= 20000L && !_gameState.value.goldenCockroachVisible) {
                    val cockroachSizeDp = 60f
                    val goldenX = Random.nextFloat() * (screenWidthDp - cockroachSizeDp)
                    val goldenY = Random.nextFloat() * (screenHeightDp - cockroachSizeDp)
                    _gameState.value = _gameState.value.copy(
                        goldenCockroachVisible = true,
                        goldenCockroachX = goldenX,
                        goldenCockroachY = goldenY
                    )
                    goldenCockroachAccumulatorMs = 0L
                }

                val difficulty = SessionManager.currentDifficulty.value
                spawnAccumulatorMs += elapsed

                val baseInterval = baseSpawnIntervalMsForDifficulty(difficulty)
                val jitterFraction = (Random.nextFloat() * 0.6f) - 0.3f
                val spawnIntervalMs = (baseInterval * (1f + jitterFraction)).toLong().coerceAtLeast(50L)

                if (spawnAccumulatorMs >= spawnIntervalMs) {
                    if (_gameState.value.cockroaches.size < GameSettings.maxCockroaches) {
                        val cockroachSizeDp = 50f
                        val newCockroach = Cockroach(
                            id = UUID.randomUUID().toString(),
                            x = Random.nextFloat() * (screenWidthDp - cockroachSizeDp),
                            y = Random.nextFloat() * (screenHeightDp - cockroachSizeDp),
                            speedX = (Random.nextFloat() * 2 - 1) * 50 * GameSettings.speed,
                            speedY = (Random.nextFloat() * 2 - 1) * 50 * GameSettings.speed,
                            imageRes = insectImages.random()
                        )
                        _gameState.value = _gameState.value.copy(
                            cockroaches = _gameState.value.cockroaches + newCockroach
                        )
                    }
                    spawnAccumulatorMs = (spawnAccumulatorMs - spawnIntervalMs).coerceAtLeast(0L)
                }

                val cockroachSizeDp = 50f
                val movedCockroaches = _gameState.value.cockroaches.map { cockroach ->
                    var newSpeedX: Float
                    var newSpeedY: Float

                    // Apply tilt-based gravity when bonus is active
                    if (_gameState.value.bonusActive) {
                        val gravityFactor = 200f // Gravity strength
                        // During bonus: insects fall like balls, only gravity affects them
                        newSpeedX = cockroach.speedX + tiltX * gravityFactor * (elapsed / 1000f)
                        newSpeedY = cockroach.speedY + tiltY * gravityFactor * (elapsed / 1000f)
                    } else {
                        // Normal mode: use their own velocities
                        newSpeedX = cockroach.speedX
                        newSpeedY = cockroach.speedY
                    }

                    var newX = cockroach.x + (newSpeedX * (elapsed / 1000f))
                    var newY = cockroach.y + (newSpeedY * (elapsed / 1000f))

                    // Bounce off walls
                    if (newX <= 0f || newX >= screenWidthDp - cockroachSizeDp) {
                        newSpeedX *= -1
                        newX = newX.coerceIn(0f, screenWidthDp - cockroachSizeDp)
                    }
                    if (newY <= 0f || newY >= screenHeightDp - cockroachSizeDp) {
                        newSpeedY *= -1
                        newY = newY.coerceIn(0f, screenHeightDp - cockroachSizeDp)
                    }

                    cockroach.copy(x = newX, y = newY, speedX = newSpeedX, speedY = newSpeedY)
                }
                _gameState.value = _gameState.value.copy(cockroaches = movedCockroaches)

                delay(16L)
            }

            _gameState.value = _gameState.value.copy(gameOver = true)

            val userId = SessionManager.currentUserId.value
            val difficulty = SessionManager.currentDifficulty.value
            if (userId != null) {
                viewModelScope.launch {
                    try {
                        GameRepository.insertRecord(
                            Record(
                                userId = userId,
                                score = _gameState.value.score,
                                difficulty = difficulty
                            )
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }
}