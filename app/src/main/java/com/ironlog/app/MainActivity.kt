package com.ironlog.app

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF17191B)
private val Paper = Color(0xFFF2F2EF)
private val Muted = Color(0xFF777A7B)
private val Accent = Color(0xFFE04F3F)
private val Catalog = listOf(
    "Жим штанги лёжа","Жим гантелей лёжа","Жим гантелей на наклонной скамье","Разведение гантелей лёжа","Отжимания от пола","Сведение рук в тренажёре",
    "Приседания со штангой","Фронтальные приседания","Жим ногами","Выпады с гантелями","Разгибание ног","Сгибание ног",
    "Становая тяга","Румынская тяга","Тяга штанги в наклоне","Тяга верхнего блока","Горизонтальная тяга","Подтягивания",
    "Жим штанги стоя","Жим гантелей сидя","Подъём гантелей в стороны","Сгибание рук со штангой","Молотки с гантелями","Разгибание рук на блоке",
    "Французский жим","Подъём на носки","Планка","Скручивания","Гиперэкстензия","Беговая дорожка","Велотренажёр","Эллиптический тренажёр","Гребной тренажёр",
    "Подтягивания обратным хватом","Подтягивания узким хватом","Подтягивания широким хватом","Австралийские подтягивания","Подтягивания с паузой",
    "Отжимания узким хватом","Отжимания широким хватом","Отжимания с постановкой ног выше","Отжимания с постановкой рук выше","Отжимания с колен","Алмазные отжимания","Отжимания с хлопком","Отжимания на брусьях","Отжимания на кольцах","Отжимания в стойке на руках",
    "Приседания с собственным весом","Приседания сумо","Болгарские выпады","Обратные выпады","Выпады вперёд","Пистолетик","Ягодичный мост","Ягодичный мост на одной ноге","Подъёмы на носки стоя","Прыжковые приседания","Берпи",
    "Планка боковая","Планка с касанием плеч","Подъём коленей в висе","Подъём прямых ног в висе","Подъём ног лёжа","Велосипед","Русские скручивания","Обратные скручивания","Супермен","Альпинист",
    "Выход силой на турнике","Подъём переворотом","Удержание уголка","L-sit","Ходьба на руках","Прыжки на скакалке"
)
private val MuscleGroups = listOf("Все", "Грудь", "Спина", "Ноги", "Плечи", "Руки", "Пресс", "Кардио")
private fun exerciseGroup(name: String): String = when (name) {
    in listOf("Жим штанги лёжа", "Жим гантелей лёжа", "Жим гантелей на наклонной скамье", "Разведение гантелей лёжа", "Отжимания от пола", "Сведение рук в тренажёре", "Отжимания узким хватом", "Отжимания широким хватом", "Отжимания с постановкой ног выше", "Отжимания с постановкой рук выше", "Отжимания с колен", "Алмазные отжимания", "Отжимания с хлопком", "Отжимания на брусьях", "Отжимания на кольцах", "Отжимания в стойке на руках") -> "Грудь"
    in listOf("Становая тяга", "Румынская тяга", "Тяга штанги в наклоне", "Тяга верхнего блока", "Горизонтальная тяга", "Подтягивания", "Гиперэкстензия", "Подтягивания обратным хватом", "Подтягивания узким хватом", "Подтягивания широким хватом", "Австралийские подтягивания", "Подтягивания с паузой", "Супермен", "Выход силой на турнике", "Подъём переворотом") -> "Спина"
    in listOf("Приседания со штангой", "Фронтальные приседания", "Жим ногами", "Выпады с гантелями", "Разгибание ног", "Сгибание ног", "Подъём на носки", "Приседания с собственным весом", "Приседания сумо", "Болгарские выпады", "Обратные выпады", "Выпады вперёд", "Пистолетик", "Ягодичный мост", "Ягодичный мост на одной ноге", "Подъёмы на носки стоя", "Прыжковые приседания", "Берпи", "Прыжки на скакалке") -> "Ноги"
    in listOf("Жим штанги стоя", "Жим гантелей сидя", "Подъём гантелей в стороны") -> "Плечи"
    in listOf("Сгибание рук со штангой", "Молотки с гантелями", "Разгибание рук на блоке", "Французский жим") -> "Руки"
    in listOf("Планка", "Скручивания", "Планка боковая", "Планка с касанием плеч", "Подъём коленей в висе", "Подъём прямых ног в висе", "Подъём ног лёжа", "Велосипед", "Русские скручивания", "Обратные скручивания", "Альпинист", "Удержание уголка", "L-sit") -> "Пресс"
    in listOf("Беговая дорожка", "Велотренажёр", "Эллиптический тренажёр", "Гребной тренажёр") -> "Кардио"
    else -> "Другое"
}
data class SetLine(val weight: String, val reps: String)
data class ExerciseLog(val name: String, val sets: List<SetLine>)
data class Workout(val id: Long, val name: String, val date: Long, val exercises: List<ExerciseLog>) {
    val volume: Double get() = exercises.sumOf { e -> e.sets.sumOf { (it.weight.toDoubleOrNull() ?: 0.0) * (it.reps.toDoubleOrNull() ?: 0.0) } }
}
private fun encodeWorkouts(list: List<Workout>): String {
    val a = JSONArray()
    list.forEach { w ->
        val ea = JSONArray()
        w.exercises.forEach { e ->
            val sa = JSONArray()
            e.sets.forEach { set -> sa.put(JSONObject().put("weight", set.weight).put("reps", set.reps)) }
            ea.put(JSONObject().put("name", e.name).put("sets", sa))
        }
        a.put(JSONObject().put("id", w.id).put("name", w.name).put("date", w.date).put("exercises", ea))
    }
    return JSONObject().put("format", "IRON_LOG_BACKUP").put("version", 1).put("exportedAt", System.currentTimeMillis()).put("workouts", a).toString(2)
}
private fun decodeWorkouts(json: String): List<Workout> {
    val root = JSONObject(json)
    require(root.optString("format") == "IRON_LOG_BACKUP") { "Это не резервная копия IRON LOG." }
    require(root.optInt("version", -1) == 1) { "Версия резервной копии не поддерживается." }
    val a = root.getJSONArray("workouts")
    require(a.length() <= 10000) { "Слишком много записей в файле." }
    return (0 until a.length()).map { i ->
        val w = a.getJSONObject(i)
        val ea = w.getJSONArray("exercises")
        val es = (0 until ea.length()).map { j ->
            val e = ea.getJSONObject(j)
            val sa = e.getJSONArray("sets")
            ExerciseLog(e.getString("name"), (0 until sa.length()).map { k ->
                val set = sa.getJSONObject(k)
                SetLine(set.getString("weight"), set.getString("reps"))
            })
        }
        Workout(w.getLong("id"), w.getString("name"), w.getLong("date"), es)
    }
}
private fun load(context: Context): List<Workout> = try {
    val a = JSONArray(context.getSharedPreferences("iron_log", 0).getString("workouts", "[]"))
    (0 until a.length()).map { i ->
        val w = a.getJSONObject(i); val ea = w.getJSONArray("exercises")
        val es = (0 until ea.length()).map { j ->
            val e = ea.getJSONObject(j); val sa = e.getJSONArray("sets")
            ExerciseLog(e.getString("name"), (0 until sa.length()).map { k ->
                val set = sa.getJSONObject(k); SetLine(set.getString("weight"), set.getString("reps"))
            })
        }
        Workout(w.getLong("id"), w.getString("name"), w.getLong("date"), es)
    }
} catch (_: Exception) { emptyList() }
private fun save(context: Context, list: List<Workout>) {
    val root = JSONObject(encodeWorkouts(list))
    context.getSharedPreferences("iron_log", 0).edit().putString("workouts", root.getJSONArray("workouts").toString()).apply()
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { IronLogApp(this) } }
}
@Composable
fun IronLogApp(context: Context) {
    var tab by remember { mutableIntStateOf(0) }
    var workouts by remember { mutableStateOf(load(context)) }
    var editing by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var editingDate by remember { mutableLongStateOf(0L) }
    var picker by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("Тренировка") }
    var logs by remember { mutableStateOf(listOf<ExerciseLog>()) }
    var seconds by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<List<Workout>?>(null) }
    var importError by remember { mutableStateOf<String?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) try {
            context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(encodeWorkouts(workouts)) }
                ?: throw IllegalStateException("Не удалось создать файл.")
        } catch (e: Exception) { importError = "Не удалось сохранить копию: " + (e.localizedMessage ?: "ошибка записи") }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) try {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: throw IllegalStateException("Не удалось открыть файл.")
            pendingImport = decodeWorkouts(json)
        } catch (e: Exception) { importError = "Файл не удалось прочитать: " + (e.localizedMessage ?: "неверный формат") }
    }
    fun persist(value: List<Workout>) { workouts = value; save(context, value) }
    LaunchedEffect(running, seconds) {
        if (running && seconds > 0) {
            delay(1000)
            seconds--
        } else if (running && seconds == 0) {
            running = false
            val tone = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP, 850)
            delay(900)
            tone.release()
        }
    }
    MaterialTheme(colorScheme = lightColorScheme(primary = Ink, secondary = Accent, background = Paper, surface = Color.White)) {
        Scaffold(containerColor = Paper, bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf("Журнал", "Упражнения", "Прогресс").forEachIndexed { i, label ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(Icons.Default.FitnessCenter, null) }, label = { Text(label, fontSize = 11.sp) })
                }
            }
        }, floatingActionButton = {
            if (tab == 0) FloatingActionButton(onClick = { editingId = null; editingDate = 0L; name = "Тренировка"; logs = emptyList(); editing = true }, containerColor = Ink, contentColor = Color.White) {
                Icon(Icons.Default.Add, contentDescription = "Добавить тренировку")
            }
        }) { pad ->
            Column(Modifier.fillMaxSize().padding(pad).padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(20.dp))
                Text("IRON LOG", fontSize = 12.sp, letterSpacing = 3.sp, color = Muted)
                when (tab) {
                    0 -> {
                        Spacer(Modifier.height(12.dp))
                        Text("ТВОЯ РАБОТА.\nТВОЙ РЕЗУЛЬТАТ.", fontSize = 29.sp, lineHeight = 33.sp, fontWeight = FontWeight.Black, color = Ink)
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Metric("ТРЕНИРОВКИ", workouts.size.toString(), Modifier.weight(1f))
                            Metric("ОБЪЁМ", "%.0f кг".format(workouts.sumOf { it.volume }), Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("ИСТОРИЯ", Modifier.weight(1f), fontSize = 11.sp, letterSpacing = 2.sp, color = Muted)
                            TextButton(onClick = { exportLauncher.launch("iron-log-backup-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".json") }) { Text("ЭКСПОРТ") }
                            TextButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/json", "application/octet-stream")) }) { Text("ИМПОРТ") }
                        }
                        if (workouts.isEmpty()) Empty("Пока нет тренировок", "Нажми +, чтобы записать первую тренировку.")
                        else LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            items(workouts.sortedByDescending { it.date }, key = { it.id }) { w ->
                                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(15.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text(w.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                                Text(SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("ru")).format(Date(w.date)), color = Muted, fontSize = 12.sp)
                                            }
                                            IconButton(onClick = { persist(workouts.filterNot { it.id == w.id }) }) { Icon(Icons.Default.Delete, "Удалить", tint = Muted) }
                                        }
                                        Text(w.exercises.size.toString() + " упражн. • " + w.exercises.sumOf { it.sets.size } + " подходов • " + "%.0f".format(w.volume) + " кг", color = Muted, fontSize = 12.sp)
                                        w.exercises.forEach { e ->
                                            Text("• " + e.name + ": " + e.sets.joinToString { it.weight + "×" + it.reps }, fontSize = 12.sp)
                                        }
                                        TextButton(onClick = { editingId = w.id; editingDate = w.date; name = w.name; logs = w.exercises.map { it.copy(sets = it.sets.toList()) }; editing = true }) { Text("РЕДАКТИРОВАТЬ") }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        Spacer(Modifier.height(16.dp)); Text("БИБЛИОТЕКА", fontSize = 28.sp, fontWeight = FontWeight.Black)
                        Text(Catalog.size.toString() + " упражнений", color = Muted, fontSize = 13.sp)
                        var query by remember { mutableStateOf("") }
                        var selectedGroup by remember { mutableStateOf("Все") }
                        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Поиск упражнения") }, singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MuscleGroups.forEach { group ->
                                FilterChip(selected = selectedGroup == group, onClick = { selectedGroup = group }, label = { Text(group) })
                            }
                        }
                        val filteredExercises = Catalog.filter {
                            it.contains(query, true) && (selectedGroup == "Все" || exerciseGroup(it) == selectedGroup)
                        }
                        Text("${filteredExercises.size} упражнений", color = Muted, fontSize = 12.sp)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(filteredExercises) { item ->
                                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(item, Modifier.weight(1f))
                                        Text(exerciseGroup(item), color = Muted, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        Spacer(Modifier.height(16.dp)); Text("ПРОГРЕСС", fontSize = 28.sp, fontWeight = FontWeight.Black)
                        Metric("ВСЕГО ТРЕНИРОВОК", workouts.size.toString(), Modifier.fillMaxWidth())
                        Metric("ОБЩИЙ ТОННАЖ", "%.1f кг".format(workouts.sumOf { it.volume }), Modifier.fillMaxWidth())
                        Metric("ПОДХОДОВ", workouts.sumOf { w -> w.exercises.sumOf { it.sets.size } }.toString(), Modifier.fillMaxWidth())
                        Spacer(Modifier.height(14.dp)); Text("ДИНАМИКА ОБЪЁМА", fontSize = 11.sp, letterSpacing = 2.sp, color = Muted)
                        Spacer(Modifier.height(8.dp)); ProgressChart(workouts)
                        Text("Каждая точка — отдельная тренировка. Объём: кг × повторения.", color = Muted, fontSize = 11.sp)
                        Spacer(Modifier.height(14.dp)); Text("ЛИЧНЫЕ РЕКОРДЫ", fontSize = 11.sp, letterSpacing = 2.sp, color = Muted)
                        workouts.flatMap { it.exercises }.groupBy { it.name }.forEach { (exercise, entries) ->
                            val best = entries.flatMap { it.sets }.maxOfOrNull { it.weight.toDoubleOrNull() ?: 0.0 } ?: 0.0
                            Text(exercise + " — " + "%.1f".format(best) + " кг", Modifier.padding(vertical = 5.dp), fontSize = 13.sp)
                        }
                        if (workouts.isEmpty()) Empty("Данных пока нет", "Сохрани тренировку, чтобы увидеть статистику.")
                    }
                }
            }
        }
        if (pendingImport != null) AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("Восстановить резервную копию?") },
            text = { Text("Текущие записи: " + workouts.size + ". В файле тренировок: " + pendingImport!!.size + ". Восстановление заменит текущую историю.") },
            confirmButton = { TextButton(onClick = { persist(pendingImport!!); pendingImport = null }) { Text("ВОССТАНОВИТЬ") } },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text("ОТМЕНА") } }
        )
        if (importError != null) AlertDialog(
            onDismissRequest = { importError = null },
            title = { Text("Ошибка резервной копии") },
            text = { Text(importError!!) },
            confirmButton = { TextButton(onClick = { importError = null }) { Text("ПОНЯТНО") } }
        )
        if (editing) AlertDialog(onDismissRequest = { editing = false }, title = { Text(if (editingId == null) "Новая тренировка" else "Редактировать тренировку") }, text = {
            Column(Modifier.heightIn(max = 500.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Название") }, singleLine = true)
                Text("УПРАЖНЕНИЯ", fontSize = 11.sp, color = Muted)
                logs.forEachIndexed { i, e ->
                    Text(e.name, fontWeight = FontWeight.Bold)
                    e.sets.forEachIndexed { j, s ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text((j + 1).toString() + ".", Modifier.width(22.dp))
                            OutlinedTextField(s.weight, { v -> logs = logs.toMutableList().also { a -> val b = a[i].sets.toMutableList(); b[j] = b[j].copy(weight = v); a[i] = a[i].copy(sets = b) } },
                                Modifier.weight(1f), label = { Text("кг") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                            Spacer(Modifier.width(5.dp))
                            OutlinedTextField(s.reps, { v -> logs = logs.toMutableList().also { a -> val b = a[i].sets.toMutableList(); b[j] = b[j].copy(reps = v); a[i] = a[i].copy(sets = b) } },
                                Modifier.weight(1f), label = { Text("повт.") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                            TextButton(onClick = { logs = logs.toMutableList().also { a -> a[i] = a[i].copy(sets = a[i].sets.filterIndexed { index, _ -> index != j }) } }) { Text("×") }
                        }
                    }
                    Row {
                        TextButton(onClick = { logs = logs.toMutableList().also { a -> a[i] = a[i].copy(sets = a[i].sets + SetLine("0", "10")) } }) { Text("+ подход") }
                        TextButton(onClick = { logs = logs.filterIndexed { index, _ -> index != i } }) { Text("Убрать") }
                    }
                }
                TextButton(onClick = { picker = true }) { Text("+ ДОБАВИТЬ УПРАЖНЕНИЕ") }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Отдых: " + (seconds / 60) + ":" + "%02d".format(seconds % 60), color = Accent, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { seconds = 30; running = true }) { Text("30с") }
                    TextButton(onClick = { seconds = 60; running = true }) { Text("60с") }
                    TextButton(onClick = { seconds = 90; running = true }) { Text("90с") }
                    TextButton(onClick = { seconds = 120; running = true }) { Text("120с") }
                    TextButton(onClick = { running = !running }) { Text(if (running) "Пауза" else "Старт") }
                    TextButton(onClick = { seconds = 0; running = false }) { Text("Сброс") }
                }
            }
        }, confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank() && logs.isNotEmpty()) {
                    val now = System.currentTimeMillis()
                    val id = editingId
                    val updated = Workout(id ?: now, name.trim(), if (id == null) now else editingDate, logs)
                    persist(if (id == null) workouts + updated else workouts.map { if (it.id == id) updated else it })
                }
                running = false; seconds = 0; editing = false; editingId = null; editingDate = 0L
            }) { Text("СОХРАНИТЬ") }
        }, dismissButton = { TextButton(onClick = { editing = false }) { Text("ОТМЕНА") } })
        if (picker) {
            var query by remember { mutableStateOf("") }
            var own by remember { mutableStateOf("") }
            AlertDialog(onDismissRequest = { picker = false }, title = { Text("Добавить упражнение") }, text = {
                Column(Modifier.heightIn(max = 420.dp)) {
                    OutlinedTextField(query, { query = it }, label = { Text("Поиск") }, singleLine = true)
                    OutlinedTextField(own, { own = it }, label = { Text("Своё упражнение") }, singleLine = true)
                    TextButton(onClick = { if (own.isNotBlank()) { logs = logs + ExerciseLog(own.trim(), listOf(SetLine("0", "10"))); own = "" } }) { Text("Добавить своё") }
                    LazyColumn { items(Catalog.filter { it.contains(query, true) }) { item ->
                        Text(item, Modifier.fillMaxWidth().clickable { logs = logs + ExerciseLog(item, listOf(SetLine("0", "10"))); picker = false }.padding(9.dp))
                    } }
                }
            }, confirmButton = { TextButton(onClick = { picker = false }) { Text("ГОТОВО") } })
        }
    }
}
@Composable private fun ProgressChart(workouts: List<Workout>) {
    val points = workouts.sortedBy { it.date }.takeLast(10).map { it.volume.toFloat() }
    if (points.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(130.dp), contentAlignment = Alignment.Center) { Text("Недостаточно данных для графика", color = Muted, fontSize = 12.sp) }
        return
    }
    val maxValue = (points.maxOrNull() ?: 1f).coerceAtLeast(1f)
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val left = 12f
        val right = size.width - 12f
        val top = 12f
        val bottom = size.height - 18f
        drawLine(Muted.copy(alpha = 0.35f), Offset(left, bottom), Offset(right, bottom), 1.5f)
        val coords = points.mapIndexed { index, value ->
            val x = if (points.size == 1) (left + right) / 2f else left + (right - left) * index / (points.size - 1)
            val y = bottom - (bottom - top) * (value / maxValue)
            Offset(x, y)
        }
        coords.zipWithNext().forEach { (a, b) -> drawLine(Accent, a, b, 4f) }
        coords.forEach { drawCircle(Accent, 6f, it) }
    }
}

@Composable private fun Metric(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier.padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(13.dp)) {
        Column(Modifier.padding(15.dp)) { Text(label, fontSize = 10.sp, letterSpacing = 1.sp, color = Muted); Text(value, fontSize = 21.sp, fontWeight = FontWeight.Black, color = Ink) }
    }
}
@Composable private fun Empty(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(top = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(8.dp)); Text(subtitle, fontSize = 13.sp, color = Muted)
    }
}
