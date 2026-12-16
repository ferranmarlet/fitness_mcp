package com.workadventure.fitness_mcp

import java.time.LocalDate

data class Workout(
    val id: Long,
    val exercise: String,
    val sets: Int,
    val reps: Int,
    val weightKg: Double?,
    val date: LocalDate,
) {
    init {
        require(exercise.isNotBlank()) { "exercise must not be blank" }
        require(sets > 0) { "sets must be greater than 0" }
        require(reps > 0) { "reps must be greater than 0" }
        require(weightKg == null || weightKg > 0) { "weightKg must be greater than 0 when provided" }
    }
}
