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

    fun findAll(): List<Workout> =
        workouts.toList()
}
