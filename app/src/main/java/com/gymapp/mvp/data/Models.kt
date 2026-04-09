package com.gymapp.mvp.data

import java.time.DayOfWeek
import java.time.LocalDate

data class Exercise(
    val id: String,
    val name: String,
    val muscleGroup: String,
    val techniqueChecklist: List<String>
)

data class WorkoutSet(
    val reps: Int,
    val weightKg: Double
)

data class ExerciseLog(
    val exerciseId: String,
    val date: LocalDate,
    val sets: List<WorkoutSet>
) {
    val totalReps: Int = sets.sumOf { it.reps }
    val totalVolume: Double = sets.sumOf { it.reps * it.weightKg }
}

data class TrainingDay(
    val dayOfWeek: DayOfWeek,
    val exerciseIds: List<String>
)
