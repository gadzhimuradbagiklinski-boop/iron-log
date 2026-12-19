package com.ironlog.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Background = Color(0xFF101112)
private val SurfaceDark = Color(0xFF1B1D1F)
private val SurfaceLight = Color(0xFF25282A)
private val Accent = Color(0xFFE34D3D)
private val MainText = Color(0xFFF4F3EF)
private val SecondaryText = Color(0xFF969A9C)

private data class Exercise(val name: String, val muscle: String, val equipment: String)
private data class SetEntry(val reps: Int, val weight: Double, val done: Boolean = false)
private data class ExerciseEntry(val exercise: Exercise, val sets: List<SetEntry>)
private data class WorkoutRecord(val name: String, val date: String, val volume: Double, val setCount: Int, val exerciseCount: Int)

private val exerciseCatalog = listOf(
    Exercise("Жим штанги лёжа", "Грудь", "Штанга"),
    Exercise("Жим гантелей лёжа", "Грудь", "Гантели"),
    Exercise("Сведение рук в кроссовере", "Грудь", "Блок"),
    Exercise("Отжимания на брусьях", "Грудь · Трицепс", "Собственный вес"),
    Exercise("Приседания со штангой", "Ноги", "Штанга"),
    Exercise("Жим ногами", "Ноги", "Тренажёр"),
    Exercise("Румынская тяга", "Задняя поверхность бедра", "Штанга"),
    Exercise("Разгибание ног", "Квадрицепс", "Тренажёр"),
    Exercise("Сгибание ног", "Бицепс бедра", "Тренажёр"),
    Exercise("Становая тяга", "Спина · Ноги", "Штанга"),
    Exercise("Тяга штанги в наклоне", "Спина", "Штанга"),
    Exercise("Тяга верхнего блока", "Спина", "Блок"),
    Exercise("Подтягивания", "Спина", "Собственный вес"),
    Exercise("Тяга горизонтального блока", "Спина", "Блок"),
    Exercise("Жим штанги стоя", "Плечи", "Штанга"),
    Exercise("Махи гантелями в стороны", "Плечи", "Гантели"),
    Exercise("Разведение в тренажёре", "Задняя дельта", "Тренажёр"),
    Exercise("Подъём штанги на бицепс", "Бицепс", "Штанга"),
    Exercise("Молотковые сгибания", "Бицепс", "Гантели"),
    Exercise("Французский жим", "Трицепс", "Штанга"),
    Exercise("Разгибание рук на блоке", "Трицепс", "Блок"),
    Exercise("Подъёмы на носки", "Икры", "Тренажёр"),
    Exercise("Планка", "Пресс", "Собственный вес"),
    Exercise("Скручивания", "Пресс", "Собственный вес")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IronLogApp(this) }
    }
}

@Composable
private fun IronLogApp(context: Context) {
    val prefs = remember { context.getSharedPreferences("iron_log", Context.MODE_PRIVATE) }
    var records by remember { mutableStateOf(loadRecords(prefs)) }
    var tab by remember { mutableIntStateOf(0) }
    var activeWorkout by remember { mutableStateOf(false) }
    var workoutName by remember { mutableStateOf("Силовая тренировка") }
    var entries by remember { mutableStateOf(listOf<ExerciseEntry>()) }
    var showExercisePicker by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            background = Background,
            surface = SurfaceDark,
            onBackground = MainText,
            onSurface = MainText
        )
    ) {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                if (!activeWorkout) NavigationBar(containerColor = SurfaceDark, contentColor = MainText) {
                    listOf("Журнал", "Упражнения", "Прогресс").forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = { tab = index },
                            icon = { Text(listOf("▤", "▦", "↗")[index], fontSize = 20.sp) },
                            label = { Text(label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Accent,
                                selectedTextColor = Accent,
                                indicatorColor = Accent.copy(alpha = .14f),
                                unselectedIconColor = SecondaryText,
                                unselectedTextColor = SecondaryText
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("IRON LOG", color = MainText, fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text(if (activeWorkout) "ТРЕНИРОВКА В ПРОЦЕССЕ" else "ТВОЯ СИЛА. ТВОЯ СИСТЕМА.", color = SecondaryText, fontSize = 9.sp, letterSpacing = 1.5.sp)
                    }
                    Box(Modifier.size(38.dp).background(Accent, CircleShape), contentAlignment = Alignment.Center) {
                        Text("IL", color = Color.White, fontWeight = FontWeight.Black)
                    }
                }

                if (activeWorkout) {
                    ActiveWorkout(
                        name = workoutName,
                        onNameChange = { workoutName = it },
                        entries = entries,
                        onAddExercise = { showExercisePicker = true },
                        onUpdateSet = { exerciseIndex, setIndex, updated ->
                            entries = entries.toMutableList().also { list ->
                                val item = list[exerciseIndex]
                                list[exerciseIndex] = item.copy(sets = item.sets.toMutableList().also { it[setIndex] = updated })
                            }
                        },
                        onAddSet = { index ->
                            entries = entries.toMutableList().also { list ->
                                val item = list[index]
                                val previous = item.sets.lastOrNull()
                                list[index] = item.copy(sets = item.sets + SetEntry(previous?.reps ?: 10, previous?.weight ?: 0.0))
                            }
                        },
                        onRemoveExercise = { index -> entries = entries.toMutableList().also { it.removeAt(index) } },
                        onFinish = {
                            val allSets = entries.flatMap { it.sets }.filter { it.done }
                            val volume = allSets.sumOf { it.reps * it.weight }
                            val date = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
                            records = listOf(WorkoutRecord(workoutName.ifBlank { "Тренировка" }, date, volume, allSets.size, entries.size)) + records
                            saveRecords(prefs, records)
                            activeWorkout = false
                            entries = emptyList()
                            tab = 0
                        },
                        onCancel = { activeWorkout = false; entries = emptyList() }
                    )
                } else {
                    when (tab) {
                        0 -> JournalScreen(
                            records = records,
                            onStart = { name ->
                                workoutName = name
                                entries = emptyList()
                                activeWorkout = true
                            }
                        )
                        1 -> ExerciseLibrary()
                        else -> ProgressScreen(records)
                    }
                }
            }
        }

        if (showExercisePicker) {
            AlertDialog(
                onDismissRequest = { showExercisePicker = false; search = "" },
                containerColor = SurfaceDark,
                title = { Text("Добавить упражнение", color = MainText, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        OutlinedTextField(
                            value = search, onValueChange = { search = it },
                            placeholder = { Text("Поиск упражнения") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Accent,
                                unfocusedBorderColor = SecondaryText,
                                focusedTextColor = MainText,
                                unfocusedTextColor = MainText
                            )
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(Modifier.heightIn(max = 360.dp)) {
                            items(exerciseCatalog.filter { it.name.contains(search, true) || it.muscle.contains(search, true) }) { exercise ->
                                Column(Modifier.fillMaxWidth().clickable {
                                    entries = entries + ExerciseEntry(exercise, listOf(SetEntry(10, 0.0)))
                                    showExercisePicker = false
                                    search = ""
                                }.padding(vertical = 11.dp)) {
                                    Text(exercise.name, color = MainText, fontWeight = FontWeight.SemiBold)
                                    Text("${exercise.muscle} · ${exercise.equipment}", color = SecondaryText, fontSize = 11.sp)
                                }
                                HorizontalDivider(color = SurfaceLight)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showExercisePicker = false; search = "" }) { Text("ЗАКРЫТЬ", color = Accent) } }
            )
        }
    }
}

@Composable
private fun JournalScreen(records: List<WorkoutRecord>, onStart: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("СТРОЙ СВОЙ ПРОГРЕСС", color = MainText, fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("ТРЕНИРОВОК", records.size.toString(), Modifier.weight(1f))
                StatCard("ОБЪЁМ", formatNumber(records.sumOf { it.volume }) + " кг", Modifier.weight(1f))
            }
            Spacer(Modifier.height(22.dp))
            Text("НАЧАТЬ ТРЕНИРОВКУ", color = SecondaryText, fontSize = 10.sp, letterSpacing = 1.6.sp)
            Spacer(Modifier.height(10.dp))
            CardButton("＋  Новая тренировка", "Создать занятие с нуля", onClick = { onStart("Новая тренировка") })
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Верх тела", "Низ тела", "Всё тело").forEach { name ->
                    Box(Modifier.weight(1f).background(SurfaceDark, RoundedCornerShape(12.dp)).clickable { onStart(name) }.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                        Text(name, color = MainText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            Text("ИСТОРИЯ", color = SecondaryText, fontSize = 10.sp, letterSpacing = 1.6.sp)
            Spacer(Modifier.height(8.dp))
        }
        if (records.isEmpty()) {
            item { EmptyPanel("История пока пуста", "Заверши первую тренировку — здесь появятся её результаты.") }
        } else {
            items(records) { record ->
                Column(Modifier.fillMaxWidth().background(SurfaceDark, RoundedCornerShape(14.dp)).padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(record.name, color = MainText, fontWeight = FontWeight.Bold)
                        Text(record.date, color = SecondaryText, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("${record.exerciseCount} упражн.  ·  ${record.setCount} подходов  ·  ${formatNumber(record.volume)} кг объёма", color = SecondaryText, fontSize = 12.sp)
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ActiveWorkout(
    name: String, onNameChange: (String) -> Unit, entries: List<ExerciseEntry>,
    onAddExercise: () -> Unit, onUpdateSet: (Int, Int, SetEntry) -> Unit,
    onAddSet: (Int) -> Unit, onRemoveExercise: (Int) -> Unit,
    onFinish: () -> Unit, onCancel: () -> Unit
) {
    val completed = entries.sumOf { it.sets.count { set -> set.done } }
    val total = entries.sumOf { it.sets.size }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("АКТИВНОЕ ЗАНЯТИЕ", color = Accent, fontSize = 10.sp, letterSpacing = 1.4.sp)
                TextButton(onClick = onCancel) { Text("Отменить", color = SecondaryText) }
            }
            OutlinedTextField(
                value = name, onValueChange = onNameChange, modifier = Modifier.fillMaxWidth(),
                label = { Text("Название тренировки") }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent, focusedTextColor = MainText, unfocusedTextColor = MainText)
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("УПРАЖНЕНИЙ", entries.size.toString(), Modifier.weight(1f))
                StatCard("ПОДХОДОВ", "$completed / $total", Modifier.weight(1f))
            }
        }
        items(entries.size) { index ->
            val entry = entries[index]
            Column(Modifier.fillMaxWidth().background(SurfaceDark, RoundedCornerShape(14.dp)).padding(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(entry.exercise.name, color = MainText, fontWeight = FontWeight.Bold)
                        Text(entry.exercise.muscle, color = SecondaryText, fontSize = 11.sp)
                    }
                    TextButton(onClick = { onRemoveExercise(index) }) { Text("Убрать", color = Accent, fontSize = 11.sp) }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("№", color = SecondaryText, modifier = Modifier.width(22.dp), fontSize = 11.sp)
                    Text("КГ", color = SecondaryText, modifier = Modifier.weight(1f), fontSize = 11.sp)
                    Text("ПОВТ.", color = SecondaryText, modifier = Modifier.weight(1f), fontSize = 11.sp)
                    Text("ГОТОВО", color = SecondaryText, modifier = Modifier.width(62.dp), fontSize = 10.sp)
                }
                entry.sets.forEachIndexed { setIndex, set ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text((setIndex + 1).toString(), color = SecondaryText, modifier = Modifier.width(22.dp))
                        NumberCell(set.weight.toString().removeSuffix(".0"), Modifier.weight(1f)) { value ->
                            onUpdateSet(index, setIndex, set.copy(weight = value.toDoubleOrNull() ?: 0.0))
                        }
                        NumberCell(set.reps.toString(), Modifier.weight(1f)) { value ->
                            onUpdateSet(index, setIndex, set.copy(reps = value.toIntOrNull() ?: 0))
                        }
                        Checkbox(checked = set.done, onCheckedChange = { onUpdateSet(index, setIndex, set.copy(done = it)) }, colors = CheckboxDefaults.colors(checkedColor = Accent, uncheckedColor = SecondaryText), modifier = Modifier.width(62.dp))
                    }
                }
                TextButton(onClick = { onAddSet(index) }) { Text("＋ Добавить подход", color = Accent, fontSize = 12.sp) }
            }
        }
        item {
            OutlinedButton(onClick = onAddExercise, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent)) {
                Text("＋  ДОБАВИТЬ УПРАЖНЕНИЕ")
            }
            Spacer(Modifier.height(4.dp))
            Button(onClick = onFinish, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = Accent), shape = RoundedCornerShape(14.dp)) {
                Text("ЗАВЕРШИТЬ И СОХРАНИТЬ", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun NumberCell(value: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, modifier = modifier.height(52.dp),
        singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = MainText),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        contentPadding = PaddingValues(0.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent, unfocusedBorderColor = SurfaceLight, focusedTextColor = MainText, unfocusedTextColor = MainText)
    )
}

@Composable
private fun ExerciseLibrary() {
    var selectedMuscle by remember { mutableStateOf("Все") }
    var query by remember { mutableStateOf("") }
    val groups = listOf("Все", "Грудь", "Спина", "Ноги", "Плечи", "Бицепс", "Трицепс", "Пресс")
    val filtered = exerciseCatalog.filter { (selectedMuscle == "Все" || it.muscle.contains(selectedMuscle, true)) && (it.name.contains(query, true) || it.muscle.contains(query, true)) }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Text("БИБЛИОТЕКА", color = MainText, fontSize = 27.sp, fontWeight = FontWeight.Black)
        Text("${exerciseCatalog.size} упражнений · основные мышечные группы", color = SecondaryText, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Найти упражнение") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent, focusedTextColor = MainText, unfocusedTextColor = MainText))
        Spacer(Modifier.height(10.dp))
        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            items(groups) { group ->
                FilterChip(selected = selectedMuscle == group, onClick = { selectedMuscle = group }, label = { Text(group) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Accent, selectedLabelColor = Color.White))
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { exercise ->
                Row(Modifier.fillMaxWidth().background(SurfaceDark, RoundedCornerShape(12.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).background(SurfaceLight, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) { Text("↗", color = Accent, fontSize = 18.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(exercise.name, color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("${exercise.muscle} · ${exercise.equipment}", color = SecondaryText, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressScreen(records: List<WorkoutRecord>) {
    val totalVolume = records.sumOf { it.volume }
    val totalSets = records.sumOf { it.setCount }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Text("АНАЛИТИКА", color = MainText, fontSize = 27.sp, fontWeight = FontWeight.Black)
        Text("Твои результаты на одной странице", color = SecondaryText, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("ТРЕНИРОВОК", records.size.toString(), Modifier.weight(1f))
            StatCard("ПОДХОДОВ", totalSets.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        StatCard("ОБЩИЙ ОБЪЁМ", "${formatNumber(totalVolume)} кг", Modifier.fillMaxWidth())
        Spacer(Modifier.height(18.dp))
        Text("ПОСЛЕДНИЕ РЕЗУЛЬТАТЫ", color = SecondaryText, fontSize = 10.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(8.dp))
        if (records.isEmpty()) EmptyPanel("Пока нет данных", "После сохранения тренировок здесь появится статистика.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(records.take(10)) { record ->
                Row(Modifier.fillMaxWidth().background(SurfaceDark, RoundedCornerShape(12.dp)).padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(record.name, color = MainText, fontWeight = FontWeight.SemiBold)
                        Text(record.date, color = SecondaryText, fontSize = 11.sp)
                    }
                    Text("${formatNumber(record.volume)} кг", color = Accent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(SurfaceDark, RoundedCornerShape(14.dp)).padding(14.dp)) {
        Text(label, color = SecondaryText, fontSize = 9.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(7.dp))
        Text(value, color = MainText, fontSize = 22.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun CardButton(title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Accent, RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(subtitle, color = Color.White.copy(alpha = .8f), fontSize = 11.sp)
        }
        Text("→", color = Color.White, fontSize = 24.sp)
    }
}

@Composable
private fun EmptyPanel(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().background(SurfaceDark, RoundedCornerShape(14.dp)).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = MainText, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, color = SecondaryText, fontSize = 12.sp)
    }
}

private fun formatNumber(value: Double): String = String.format(Locale.getDefault(), "%.0f", value)

private fun loadRecords(prefs: android.content.SharedPreferences): List<WorkoutRecord> {
    return try {
        val array = JSONArray(prefs.getString("records", "[]"))
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            WorkoutRecord(item.optString("name"), item.optString("date"), item.optDouble("volume"), item.optInt("sets"), item.optInt("exercises"))
        }
    } catch (_: Exception) { emptyList() }
}

private fun saveRecords(prefs: android.content.SharedPreferences, records: List<WorkoutRecord>) {
    val array = JSONArray()
    records.forEach { record ->
        array.put(JSONObject().put("name", record.name).put("date", record.date).put("volume", record.volume).put("sets", record.setCount).put("exercises", record.exerciseCount))
    }
    prefs.edit().putString("records", array.toString()).apply()
}
