package com.workadventure.fitness_mcp

import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class WorkoutTools(private val repository: InMemoryWorkoutRepository) {

    @McpTool(
        name = "log_workout",
        description = "Record one completed strength or cardio exercise and return the saved workout. " +
            "Provide sets and reps for strength, or distanceKm and/or durationMinutes for cardio",
        annotations = McpTool.McpAnnotations(destructiveHint = false, openWorldHint = false),
    )
    fun logWorkout(
        @McpToolParam(description = "Exercise name, e.g. Squat or Run") exercise: String,
        @McpToolParam(description = "Number of sets, greater than 0. Requires reps. Omit for cardio", required = false) sets: Int?,
        @McpToolParam(description = "Repetitions per set, greater than 0. Requires sets. Omit for cardio", required = false) reps: Int?,
        @McpToolParam(description = "Weight in kilograms. Omit for bodyweight exercises", required = false) weightKg: Double?,
        @McpToolParam(description = "Distance in kilometers, greater than 0", required = false) distanceKm: Double?,
        @McpToolParam(description = "Duration in minutes, greater than 0. Decimals allowed, e.g. 27.5", required = false) durationMinutes: Double?,
        @McpToolParam(description = "Date of the workout as YYYY-MM-DD. Defaults to today", required = false) date: LocalDate?,
    ): Workout {
        val workout = Workout(
            id = repository.nextId(),
            exercise = exercise.trim(),
            sets = sets,
            reps = reps,
            weightKg = weightKg,
            distanceKm = distanceKm,
            durationMinutes = durationMinutes,
            date = date ?: LocalDate.now(),
        )
        repository.save(workout)
        return workout
    }

    @McpTool(
        name = "list_workouts",
        description = "List all recorded workouts, most recent first",
        annotations = McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false),
    )
    fun listWorkouts(): List<Workout> =
        repository.findAll().sortedWith(compareByDescending(Workout::date).thenByDescending(Workout::id))
}
