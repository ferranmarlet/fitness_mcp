package com.workadventure.fitness_mcp

import java.time.LocalDate

val mostRecentFirst: Comparator<Workout> =
    compareByDescending(Workout::date).thenByDescending(Workout::id)

data class Workout(
    val id: Long,
    val exercise: String,
    val sets: Int?,
    val reps: Int?,
    val weightKg: Double?,
    val distanceKm: Double?,
    val durationMinutes: Double?,
    val date: LocalDate,
) {
    init {
        require(exercise.isNotBlank()) { "exercise must not be blank" }
        require((sets == null) == (reps == null)) { "sets and reps must be provided together" }
        require(sets != null || distanceKm != null || durationMinutes != null) {
            "provide sets and reps, distanceKm or durationMinutes"
        }
        require(sets == null || sets > 0) { "sets must be greater than 0" }
        require(reps == null || reps > 0) { "reps must be greater than 0" }
        require(weightKg == null || weightKg > 0) { "weightKg must be greater than 0 when provided" }
        require(distanceKm == null || distanceKm > 0) { "distanceKm must be greater than 0 when provided" }
        require(durationMinutes == null || durationMinutes > 0) { "durationMinutes must be greater than 0 when provided" }
    }
}
