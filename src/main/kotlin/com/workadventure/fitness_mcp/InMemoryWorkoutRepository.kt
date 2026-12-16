package com.workadventure.fitness_mcp

import org.springframework.stereotype.Repository
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicLong

@Repository
class InMemoryWorkoutRepository {

    private val workouts = CopyOnWriteArrayList<Workout>()
    private val lastId = AtomicLong()

    fun nextId(): Long =
        lastId.incrementAndGet()

    fun save(workout: Workout) {
        workouts.add(workout)
    }

    fun update(id: Long, change: (Workout) -> Workout): Workout? {
        var updated: Workout? = null
        workouts.replaceAll { workout ->
            if (workout.id == id) change(workout).also { updated = it } else workout
        }
        return updated
    }

    fun delete(id: Long): Boolean =
        workouts.removeIf { it.id == id }

    fun findAll(): List<Workout> =
        workouts.toList()
}
