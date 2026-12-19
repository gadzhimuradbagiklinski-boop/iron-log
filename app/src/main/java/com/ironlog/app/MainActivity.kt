package com.ironlog.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF17191B)
private val Paper = Color(0xFFF4F4F1)
private val Muted = Color(0xFF777A7B)
private val Accent = Color(0xFFE04F3F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IronLogApp() }
    }
}

@Composable
fun IronLogApp() {
    var selectedTab by remember { mutableStateOf(0) }
    var workouts by remember { mutableStateOf(listOf<String>()) }
    var showAdd by remember { mutableStateOf(false) }
    var workoutName by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Ink,
            secondary = Accent,
            background = Paper,
            surface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Paper,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Журнал", "Упражнения", "Прогресс").forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(Icons.Default.FitnessCenter, contentDescription = null) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            },
            floatingActionButton = {
                if (selectedTab == 0) {
                    FloatingActionButton(
                        onClick = { showAdd = true },
                        containerColor = Ink,
                        contentColor = Color.White
                    ) { Icon(Icons.Default.Add, contentDescription = "Добавить тренировку") }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(24.dp))
                Text("IRON LOG", fontSize = 13.sp, letterSpacing = 3.sp, color = Muted)
                Spacer(Modifier.height(12.dp))
                when (selectedTab) {
                    0 -> {
                        Text("ТВОЙ ПРОГРЕСС.\\nТВОИ ПРАВИЛА.", fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Black, color = Ink)
                        Spacer(Modifier.height(24.dp))
                        Text("ТРЕНИРОВКИ", fontSize = 11.sp, letterSpacing = 2.sp, color = Muted)
                        Spacer(Modifier.height(10.dp))
                        if (workouts.isEmpty()) {
                            EmptyState("Пока нет тренировок", "Нажми +, чтобы записать первую тренировку.")
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(workouts) { name ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(name, modifier = Modifier.padding(18.dp), fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        Text("БИБЛИОТЕКА", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Ink)
                        Spacer(Modifier.height(16.dp))
                        listOf("Жим лёжа", "Приседания со штангой", "Становая тяга", "Подтягивания", "Жим гантелей", "Планка").forEach {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) { Text(it, modifier = Modifier.padding(16.dp)) }
                        }
                    }
                    else -> {
                        Text("ПРОГРЕСС", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Ink)
                        Spacer(Modifier.height(16.dp))
                        EmptyState("Статистика появится здесь", "Записывай тренировки, чтобы отслеживать результаты.")
                    }
                }
            }
        }

        if (showAdd) {
            AlertDialog(
                onDismissRequest = { showAdd = false },
                title = { Text("Новая тренировка") },
                text = {
                    OutlinedTextField(
                        value = workoutName,
                        onValueChange = { workoutName = it },
                        label = { Text("Название тренировки") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (workoutName.isNotBlank()) workouts = workouts + workoutName.trim()
                        workoutName = ""
                        showAdd = false
                    }) { Text("СОХРАНИТЬ") }
                },
                dismissButton = {
                    TextButton(onClick = { showAdd = false }) { Text("ОТМЕНА") }
                }
            )
        }
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 34.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, fontSize = 13.sp, color = Muted)
    }
}
