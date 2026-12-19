package com.ironlog.app

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutCalculationTest {
    @Test
    fun volumeSumsWeightTimesRepetitionsAcrossAllSets() {
        val workout = Workout(
            id = 1L,
            name = "Проверка",
            date = 0L,
            exercises = listOf(
                ExerciseLog("Жим", listOf(SetLine("60", "10"), SetLine("65", "8"))),
                ExerciseLog("Тяга", listOf(SetLine("40", "12")))
            )
        )

        assertEquals(1660.0, workout.volume, 0.0001)
    }

    @Test
    fun emptyWorkoutHasZeroVolume() {
        val workout = Workout(2L, "Пустая", 0L, emptyList())

        assertEquals(0.0, workout.volume, 0.0001)
    }

    @Test
    fun invalidNumericFieldsDoNotCrashVolumeCalculation() {
        val workout = Workout(
            3L,
            "Некорректные данные",
            0L,
            listOf(ExerciseLog("Жим", listOf(SetLine("не число", "10"), SetLine("50", "x"))))
        )

        assertEquals(0.0, workout.volume, 0.0001)
    }
}
