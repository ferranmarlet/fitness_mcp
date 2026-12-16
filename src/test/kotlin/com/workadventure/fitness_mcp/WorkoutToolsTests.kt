package com.workadventure.fitness_mcp

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WorkoutToolsTests {

	private val tools = WorkoutTools(InMemoryWorkoutRepository())

	@Test
	fun `logs a workout`() {
		val date = LocalDate.of(2026, 12, 1)

		val logged = tools.logWorkout(" Squat ", 5, 3, 100.0, date)

		assertEquals(Workout(1, "Squat", 5, 3, 100.0, date), logged)
		assertEquals(listOf(logged), tools.listWorkouts())
	}

	@Test
	fun `weight and date are optional`() {
		val before = LocalDate.now()
		val logged = tools.logWorkout("Pull-up", 3, 8, null, null)
		val after = LocalDate.now()

		assertNull(logged.weightKg)
		assertTrue(logged.date in before..after)
	}

	@Test
	fun `lists most recent first`() {
		val older = LocalDate.of(2026, 12, 1)
		val newer = LocalDate.of(2026, 12, 2)
		tools.logWorkout("Squat", 5, 5, 100.0, newer)
		tools.logWorkout("Row", 5, 5, 60.0, older)
		tools.logWorkout("Press", 5, 5, 40.0, newer)

		assertEquals(listOf("Press", "Squat", "Row"), tools.listWorkouts().map { it.exercise })
	}

	@Test
	fun `rejects invalid workouts without storing them`() {
		assertThrows<IllegalArgumentException> { tools.logWorkout(" ", 5, 5, null, null) }
		assertThrows<IllegalArgumentException> { tools.logWorkout("Squat", 0, 5, null, null) }
		assertThrows<IllegalArgumentException> { tools.logWorkout("Squat", 5, 0, null, null) }
		assertThrows<IllegalArgumentException> { tools.logWorkout("Squat", 5, 5, 0.0, null) }

		assertTrue(tools.listWorkouts().isEmpty())
	}
}
