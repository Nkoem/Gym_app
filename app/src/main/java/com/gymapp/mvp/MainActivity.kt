package com.gymapp.mvp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.AssistChip
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gymapp.mvp.data.Exercise
import com.gymapp.mvp.data.GymRepository
import com.gymapp.mvp.ui.theme.GymTheme
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GymTheme {
                GymApp()
            }
        }
    }
}

enum class Tab { TODAY, PROGRESS, EXERCISES }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GymApp() {
    val repo = remember { GymRepository() }
    var selectedTab by remember { mutableStateOf(Tab.TODAY) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            if (selectedTab == Tab.TODAY) {
                FloatingActionButton(onClick = {
                    repo.getTodayWorkout().firstOrNull()?.let { repo.addLog(it.id, reps = 8, weightKg = 80.0) }
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Dodaj serię")
                }
            }
        },
        bottomBar = {
            BottomAppBar(actions = {
                IconButton(onClick = { selectedTab = Tab.TODAY }) {
                    Icon(Icons.Default.DateRange, contentDescription = "Dziś")
                }
                IconButton(onClick = { selectedTab = Tab.PROGRESS }) {
                    Icon(Icons.Default.ShowChart, contentDescription = "Progres")
                }
                IconButton(onClick = { selectedTab = Tab.EXERCISES }) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = "Ćwiczenia")
                }
            }, windowInsets = BottomAppBarDefaults.windowInsets)
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            when (selectedTab) {
                Tab.TODAY -> TodayScreen(repo)
                Tab.PROGRESS -> ProgressScreen(repo)
                Tab.EXERCISES -> ExercisesScreen(repo)
            }
        }
    }
}

@Composable
private fun TodayScreen(repo: GymRepository) {
    val today = LocalDate.now().dayOfWeek
    val workout = repo.getTodayWorkout(today)

    Text("Dzisiaj: $today", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))

    if (workout.isEmpty()) {
        Text("Dzień regeneracji. Dodaj cardio albo mobilność 💪")
        return
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(workout) { exercise ->
            ExerciseCard(exercise)
        }
    }
}

@Composable
private fun ExerciseCard(exercise: Exercise) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(exercise.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(exercise.muscleGroup, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            exercise.techniqueChecklist.forEach { point ->
                Text("• $point", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ProgressScreen(repo: GymRepository) {
    val deadliftHistory = repo.historyFor("deadlift")
    Text("Progres (MVP)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Text("Martwy ciąg - objętość na trening")
    Spacer(Modifier.height(8.dp))

    deadliftHistory.forEach {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(it.date.toString())
            Text("${it.totalVolume} kg")
        }
        Divider()
    }

    Spacer(Modifier.height(12.dp))
    if (deadliftHistory.size >= 2) {
        val prev = deadliftHistory[deadliftHistory.lastIndex - 1]
        val last = deadliftHistory.last()
        val diff = ((last.totalReps - prev.totalReps).toFloat() / prev.totalReps.toFloat()) * 100f
        Text("Porównanie ostatnich treningów: ${"%.1f".format(diff)}% reps")
    }
}

@Composable
private fun ExercisesScreen(repo: GymRepository) {
    Text("Biblioteka ćwiczeń", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    repo.allExercises().forEach {
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Column(Modifier.padding(12.dp)) {
                Text(it.name, fontWeight = FontWeight.Bold)
                Text(it.muscleGroup, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip(onClick = {}, label = { Text("Edytuj") })
                    AssistChip(onClick = {}, label = { Text("Dodaj do planu") })
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    TextButton(onClick = {}) {
        Text("+ Dodaj nowe ćwiczenie")
    }
}
