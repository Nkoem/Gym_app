package com.gymapp.mvp.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.time.DayOfWeek
import java.time.LocalDate

class GymRepository {
    private val exerciseLibrary = listOf(
        Exercise(
            id = "deadlift",
            name = "Martwy ciąg",
            muscleGroup = "Plecy / tył uda",
            techniqueChecklist = listOf(
                "Stopy na szerokość bioder, sztanga blisko piszczeli",
                "Brzuch napięty, plecy neutralne",
                "Ruch od biodra i nóg, nie z samych pleców",
                "Zablokuj biodra na górze bez przeprostu"
            )
        ),
        Exercise(
            id = "bench_press",
            name = "Wyciskanie leżąc",
            muscleGroup = "Klatka / triceps",
            techniqueChecklist = listOf(
                "Łopatki ściągnięte i stabilne",
                "Nadgarstek nad łokciem, tor sztangi pod kontrolą",
                "Dotknij klatki lekko i dynamicznie wypchnij",
                "Stopy mocno wbite, napięte całe ciało"
            )
        ),
        Exercise(
            id = "treadmill",
            name = "Bieżnia",
            muscleGroup = "Cardio",
            techniqueChecklist = listOf(
                "Bieg swobodny, barki luźne",
                "Krótkie, szybkie kroki i stabilny rytm",
                "Nie trzymaj się poręczy",
                "Pilnuj oddechu i tempa"
            )
        )
    )

    private val weekPlan = listOf(
        TrainingDay(DayOfWeek.MONDAY, listOf("bench_press", "deadlift")),
        TrainingDay(DayOfWeek.WEDNESDAY, listOf("deadlift", "treadmill")),
        TrainingDay(DayOfWeek.FRIDAY, listOf("bench_press", "treadmill"))
    )

    private val _logs = MutableStateFlow(
        listOf(
            ExerciseLog("deadlift", LocalDate.now().minusDays(7), listOf(WorkoutSet(5, 100.0), WorkoutSet(5, 100.0))),
            ExerciseLog("deadlift", LocalDate.now().minusDays(3), listOf(WorkoutSet(6, 102.5), WorkoutSet(5, 102.5))),
            ExerciseLog("bench_press", LocalDate.now().minusDays(4), listOf(WorkoutSet(8, 70.0), WorkoutSet(8, 70.0))),
        )
    )
    val logs: StateFlow<List<ExerciseLog>> = _logs

    fun getTodayWorkout(today: DayOfWeek = LocalDate.now().dayOfWeek): List<Exercise> {
        val ids = weekPlan.firstOrNull { it.dayOfWeek == today }?.exerciseIds.orEmpty()
        return exerciseLibrary.filter { it.id in ids }
    }

    fun allExercises(): List<Exercise> = exerciseLibrary

    fun addLog(exerciseId: String, reps: Int, weightKg: Double) {
        val today = LocalDate.now()
        _logs.update { current ->
            val existing = current.find { it.exerciseId == exerciseId && it.date == today }
            if (existing == null) {
                current + ExerciseLog(exerciseId, today, listOf(WorkoutSet(reps, weightKg)))
            } else {
                current.map {
                    if (it.exerciseId == exerciseId && it.date == today) {
                        it.copy(sets = it.sets + WorkoutSet(reps, weightKg))
                    } else it
                }
            }
        }
    }

    fun historyFor(exerciseId: String): List<ExerciseLog> =
        _logs.value.filter { it.exerciseId == exerciseId }.sortedBy { it.date }
}
