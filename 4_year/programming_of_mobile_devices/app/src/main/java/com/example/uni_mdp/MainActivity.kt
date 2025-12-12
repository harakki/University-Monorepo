package com.example.uni_mdp

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.BorderStroke
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.uni_mdp.ui.theme.UnimdpTheme
import kotlinx.coroutines.launch
import java.util.*

object GameSettings {
    var speed: Float = 1f
    var maxCockroaches: Int = 5
    var bonusInterval: Int = 10
    var roundDuration: Int = 60
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DatabaseProvider.init(applicationContext)

        setContent {
            UnimdpTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "main_tabs") {
                    composable("main_tabs") { MainTabsScreen(navController) }
                    composable("game_screen") { GameScreen(navController) }
                }
            }
        }
    }
}

object SoundManager {
    private var mediaPlayer: MediaPlayer? = null
    fun playSound(context: Context, resId: Int) {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (e: IllegalStateException) {
        }
        mediaPlayer = MediaPlayer.create(context, resId)
        mediaPlayer?.setOnCompletionListener { mp ->
            mp.release()
            mediaPlayer = null
        }
        mediaPlayer?.start()
    }
}

@Composable
fun MainTabsScreen(navController: NavController) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Регистрация", "Правила", "Авторы", "Настройки", "Рекорды")

    val stateHolder = rememberSaveableStateHolder()

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        stateHolder.SaveableStateProvider(key = selectedTab) {
            when (selectedTab) {
                0 -> RegistrationForm(navController)
                1 -> RulesScreen()
                2 -> AuthorsScreen()
                3 -> SettingsScreenWrapper()
                4 -> RecordsScreen()
            }
        }
    }
}

@Composable
fun GameScreen(navController: NavController? = null) {
    val viewModel: GameViewModel = viewModel()
    val context = LocalContext.current
    
    // Set up accelerometer
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    // x: tilt left/right, y: tilt forward/backward
                    // Normalize values (typical range is -10 to 10 m/s²)
                    val x = it.values[0] / 10f
                    val y = it.values[1] / 10f
                    viewModel.updateTilt(-x, y)
                }
            }
            
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        
        accelerometer?.let {
            sensorManager.registerListener(
                listener,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
        
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }
    
    GameContent(navController = navController, viewModel = viewModel)
}

@Composable
private fun GameContent(navController: NavController?, viewModel: GameViewModel) {
    val density = LocalDensity.current.density
    val gameState by viewModel.gameState.collectAsState()
    val context = LocalContext.current

    // Play sound when bonus becomes active
    LaunchedEffect(gameState.bonusActive) {
        if (gameState.bonusActive) {
            SoundManager.playSound(context, R.raw.bug_scream)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                val widthDp = coordinates.size.width / density
                val heightDp = coordinates.size.height / density
                viewModel.setScreenSizeAndStart(widthDp, heightDp)
            }
    ) {
        Image(
            painter = painterResource(id = R.drawable.game_background2),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .clickable { viewModel.onBackgroundClicked() },
            contentScale = ContentScale.Crop
        )

        gameState.cockroaches.forEach { cockroach ->
            Image(
                painter = painterResource(id = cockroach.imageRes),
                contentDescription = "Таракан",
                modifier = Modifier
                    .size(50.dp)
                    .offset(x = cockroach.x.dp, y = cockroach.y.dp)
                    .clickable {
                        viewModel.onCockroachClicked(cockroach.id)
                    }
            )
        }

        // Display bonus when visible
        if (gameState.bonusVisible) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .offset(x = gameState.bonusX.dp, y = gameState.bonusY.dp)
                    .background(Color.Yellow, shape = CircleShape)
                    .clickable {
                        viewModel.onBonusClicked()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⭐",
                    fontSize = 40.sp
                )
            }
        }

        // Display golden cockroach when visible
        if (gameState.goldenCockroachVisible) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .offset(x = gameState.goldenCockroachX.dp, y = gameState.goldenCockroachY.dp)
                    .background(Color(0xFFFFD700), shape = CircleShape)
                    .clickable {
                        viewModel.onGoldenCockroachClicked()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "💰",
                    fontSize = 40.sp
                )
            }
        }

        Column(
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "Счёт: ${gameState.score}",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 20.sp
            )
            Text(
                text = "Время: ${gameState.remainingTime}",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 20.sp
            )
            if (gameState.bonusActive) {
                Text(
                    text = "🎯 БОНУС: ${gameState.bonusRemainingTime}с",
                    color = Color.Green,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (gameState.gameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Игра окончена!",
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Ваш счёт: ${gameState.score}",
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = {
                        navController?.navigate("main_tabs") {
                            popUpTo("game_screen") { inclusive = true }
                        }
                    }) {
                        Text("Вернуться в меню")
                    }
                }
            }
        }
    }
}

@Composable
fun RulesScreen() {
    val context = LocalContext.current
    val webView = remember {
        android.webkit.WebView(context).apply {
            val inputStream = context.resources.openRawResource(R.raw.rules)
            val html = inputStream.bufferedReader().use { it.readText() }
            loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        }
    }

    AndroidView(
        factory = { webView },
        modifier = Modifier.fillMaxSize()
    )
}

data class Author(val name: String, val imageRes: Int)

@Composable
fun AuthorsScreen() {
    val authors = listOf(
        Author("Задорин Святослав", R.drawable.ochen_krasiviy_i_miliy),
        Author("Шипилов Дементий", R.drawable.dementiy)
    )
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(authors) { author ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Image(
                    painter = painterResource(id = author.imageRes),
                    contentDescription = author.name,
                    modifier = Modifier.size(44.dp).clip(CircleShape)
                )
                Spacer(Modifier.width(16.dp))
                Text(author.name, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
            }
            Divider()
        }
    }
}

@Composable
fun SettingsScreen(
    speed: Float,
    onSpeedChange: (Float) -> Unit,
    maxCockroaches: Float,
    onMaxCockroachesChange: (Float) -> Unit,
    bonusInterval: Float,
    onBonusIntervalChange: (Float) -> Unit,
    roundDuration: Float,
    onRoundDurationChange: (Float) -> Unit
) {
    Column(Modifier.padding(16.dp)) {
        Text("Скорость игры: ${speed.toInt()}", color = MaterialTheme.colorScheme.onBackground)
        Slider(value = speed, onValueChange = onSpeedChange, valueRange = 1f..10f, steps = 8)

        Spacer(Modifier.height(16.dp))
        Text("Максимум тараканов: ${maxCockroaches.toInt()}", color = MaterialTheme.colorScheme.onBackground)
        Slider(value = maxCockroaches, onValueChange = onMaxCockroachesChange, valueRange = 1f..20f, steps = 18)

        Spacer(Modifier.height(16.dp))
        Text("Интервал бонусов: ${bonusInterval.toInt()} сек", color = MaterialTheme.colorScheme.onBackground)
        Slider(value = bonusInterval, onValueChange = onBonusIntervalChange, valueRange = 5f..60f, steps = 60)

        Spacer(Modifier.height(16.dp))
        Text("Длительность раунда: ${roundDuration.toInt()} сек", color = MaterialTheme.colorScheme.onBackground)
        Slider(value = roundDuration, onValueChange = onRoundDurationChange, valueRange = 30f..300f, steps = 20)
        
    }
}

@Composable
fun SettingsScreenWrapper() {
    var speed by rememberSaveable { mutableStateOf(GameSettings.speed) }
    var maxCockroaches by rememberSaveable { mutableStateOf(GameSettings.maxCockroaches.toFloat()) }
    var bonusInterval by rememberSaveable { mutableStateOf(GameSettings.bonusInterval.toFloat()) }
    var roundDuration by rememberSaveable { mutableStateOf(GameSettings.roundDuration.toFloat()) }

    Column {
        SettingsScreen(
            speed = speed,
            onSpeedChange = { speed = it },
            maxCockroaches = maxCockroaches,
            onMaxCockroachesChange = { maxCockroaches = it },
            bonusInterval = bonusInterval,
            onBonusIntervalChange = { bonusInterval = it },
            roundDuration = roundDuration,
            onRoundDurationChange = { roundDuration = it }
        )
        Button(
            onClick = {
                GameSettings.speed = speed
                GameSettings.maxCockroaches = maxCockroaches.toInt()
                GameSettings.bonusInterval = bonusInterval.toInt()
                GameSettings.roundDuration = roundDuration.toInt()
            },
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Сохранить настройки")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationForm(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var fio by rememberSaveable { mutableStateOf("") }
    var gender by rememberSaveable { mutableStateOf("Мужской") }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var course by rememberSaveable { mutableStateOf("1 курс") }
    val courses = listOf("1 курс", "2 курс", "3 курс", "4 курс")

    var difficulty by rememberSaveable { mutableStateOf(1f) }

    var birthdayMillis by rememberSaveable { mutableStateOf(Calendar.getInstance().timeInMillis) }

    var result by rememberSaveable { mutableStateOf("") }
    var zodiac by rememberSaveable { mutableStateOf<Int?>(null) }

    var showPopup by remember { mutableStateOf(false) }

    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var selectedExistingUserId by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        try {
            users = GameRepository.getUsers()
        } catch (e: Exception) { e.printStackTrace() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Выбрать ранее зарегистрированного игрока", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        if (users.isEmpty()) {
            Text("Пользователей нет", color = MaterialTheme.colorScheme.onBackground)
        } else {
            users.forEach { u ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedExistingUserId = u.id
                            SessionManager.currentUserId.value = u.id
                        }
                        .padding(vertical = 8.dp)
                ) {
                    Text(u.fio, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground)
                    if (selectedExistingUserId == u.id) {
                        Text("Выбран", color = Color.Green)
                    }
                }
                Divider()
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Или зарегистрировать нового игрока", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = fio,
            onValueChange = { fio = it },
            label = { Text("ФИО") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Text(text = "Пол:", color = MaterialTheme.colorScheme.onBackground)
        Row {
            RadioButton(
                selected = gender == "Мужской",
                onClick = { gender = "Мужской" }
            )
            Text("Мужской", modifier = Modifier.align(Alignment.CenterVertically), color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.width(16.dp))
            RadioButton(
                selected = gender == "Женский",
                onClick = { gender = "Женский" }
            )
            Text("Женский", modifier = Modifier.align(Alignment.CenterVertically), color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(Modifier.height(16.dp))

        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = course,
                onValueChange = {},
                readOnly = true,
                label = { Text("Курс") },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                courses.forEach { c ->
                    DropdownMenuItem(
                        text = { Text(c) },
                        onClick = {
                            course = c
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Уровень сложности: ${difficulty.toInt()}", color = MaterialTheme.colorScheme.onBackground)
        Slider(
            value = difficulty,
            onValueChange = { difficulty = it },
            valueRange = 1f..3f,
            steps = 1
        )

        Spacer(Modifier.height(16.dp))

        AndroidView(
            factory = { ctx ->
                android.widget.CalendarView(ctx).apply {
                    date = birthdayMillis
                    setOnDateChangeListener { _, year, month, day ->
                        val cal = Calendar.getInstance().apply {
                            set(year, month, day)
                        }
                        birthdayMillis = cal.timeInMillis
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                val birthday = Calendar.getInstance().apply { timeInMillis = birthdayMillis }
                val day = birthday.get(Calendar.DAY_OF_MONTH)
                val month = birthday.get(Calendar.MONTH) + 1

                val sign = getZodiac(day, month)
                zodiac = sign.second
                result = """
            ФИО: $fio
            Пол: $gender
            Курс: $course
            Сложность: ${difficulty.toInt()}
            Дата рождения: $day.$month.${birthday.get(Calendar.YEAR)}
            Знак зодиака: ${sign.first}
        """.trimIndent()

                scope.launch {
                    try {
                        val newId = GameRepository.createUser(
                            User(
                                fio = fio,
                                gender = gender,
                                course = course,
                                birthdayMillis = birthdayMillis
                            )
                        )
                        SessionManager.currentUserId.value = newId.toInt()
                        SessionManager.currentDifficulty.value = difficulty.toInt()
                        users = GameRepository.getUsers()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Зарегистрироваться")
        }

        Spacer(Modifier.height(16.dp))

        if (result.isNotEmpty()) {
            Text(result, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
        }

        zodiac?.let {
            Image(
                painter = painterResource(id = it),
                contentDescription = "Знак зодиака",
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                selectedExistingUserId?.let {
                    SessionManager.currentUserId.value = it
                }
                if (SessionManager.currentUserId.value != null) {
                    showPopup = true
                } else {
                    SoundManager.playSound(context, R.raw.accept_game)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Поиск игры")
        }
    }

    LaunchedEffect(showPopup) {
        if (showPopup) {
            SoundManager.playSound(context, R.raw.game_found)
        }
    }

    if (showPopup) {
        Dialog(onDismissRequest = { showPopup = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .aspectRatio(1.0f)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.game_ready),
                    contentDescription = "Фон игры",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.matchParentSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(29.dp))
                    Button(
                        onClick = {
                            SoundManager.playSound(context, R.raw.accept_game)
                            showPopup = false
                            SessionManager.currentDifficulty.value = difficulty.toInt()
                            navController.navigate("game_screen")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.Transparent
                        ),
                        border = BorderStroke(2.dp, Color.Green),
                        shape = RectangleShape,
                        modifier = Modifier
                            .width(83.dp)
                            .height(35.dp)
                    ) {}
                }
            }
        }
    }
}

@Composable
fun RecordsScreen() {
    val scope = rememberCoroutineScope()
    var topPerDifficulty by remember { mutableStateOf<Map<Int, RecordWithUser?>>(emptyMap()) }
    var history by remember { mutableStateOf<List<RecordWithUser>>(emptyList()) }

    LaunchedEffect(Unit) {
        try {
            val map = mutableMapOf<Int, RecordWithUser?>()
            for (d in 1..3) {
                map[d] = GameRepository.getTopRecordForDifficulty(d)
            }
            topPerDifficulty = map
            history = GameRepository.getRecordsWithUsers()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Рекорды", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))

        for (d in 1..3) {
            val rec = topPerDifficulty[d]
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Сложность $d", fontWeight = FontWeight.Bold)
                    if (rec == null) {
                        Text("Пока нет рекордов")
                    } else {
                        Text("${rec.fio} — ${rec.score} очков")
                        Text("Дата: ${Date(rec.timestamp)}")
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Divider()
        Spacer(Modifier.height(8.dp))
        Text("История игр", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))

        if (history.isEmpty()) {
            Text("Записей пока нет", color = MaterialTheme.colorScheme.onBackground)
        } else {
            LazyColumn {
                items(history) { r ->
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)) {
                        Text("${r.fio} — ${r.score} очков (сложность ${r.difficulty})", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Text("${Date(r.timestamp)}", color = MaterialTheme.colorScheme.onBackground)
                    }
                    Divider()
                }
            }
        }
    }
}

fun getZodiac(day: Int, month: Int): Pair<String, Int> {
    return when {
        month == 3 && day >= 21 || month == 4 && day <= 19 -> "Овен" to R.drawable.aries
        month == 4 && day >= 20 || month == 5 && day <= 20 -> "Телец" to R.drawable.taurus
        month == 5 && day >= 21 || month == 6 && day <= 20 -> "Близнецы" to R.drawable.gemini
        month == 6 && day >= 21 || month == 7 && day <= 22 -> "Рак" to R.drawable.cancer
        month == 7 && day >= 23 || month == 8 && day <= 22 -> "Лев" to R.drawable.leo
        month == 8 && day >= 23 || month == 9 && day <= 22 -> "Дева" to R.drawable.virgo
        month == 9 && day >= 23 || month == 10 && day <= 22 -> "Весы" to R.drawable.libra
        month == 10 && day >= 23 || month == 11 && day <= 21 -> "Скорпион" to R.drawable.scorpio
        month == 11 && day >= 22 || month == 12 && day <= 21 -> "Стрелец" to R.drawable.sagittarius
        month == 12 && day >= 22 || month == 1 && day <= 19 -> "Козерог" to R.drawable.capricorn
        month == 1 && day >= 20 || month == 2 && day <= 18 -> "Водолей" to R.drawable.aquarius
        month == 2 && day >= 19 || month == 3 && day <= 20 -> "Рыбы" to R.drawable.pisces
        else -> "Неизвестно" to R.drawable.ic_launcher_foreground
    }
}