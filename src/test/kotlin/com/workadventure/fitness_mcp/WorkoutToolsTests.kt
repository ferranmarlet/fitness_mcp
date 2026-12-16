package com.workadventure.fitness_mcp

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDate
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WorkoutToolsTests {

	private val tools = WorkoutTools(InMemoryWorkoutRepository())

	@Test
	fun `logs a workout`() {
		val date = LocalDate.of(2026, 12, 1)

		val logged = log(" Squat ", 5, 3, 100.0, date = date)

		assertEquals(Workout(1, "Squat", 5, 3, 100.0, null, null, date), logged)
		assertEquals(listOf(logged), tools.listWorkouts())
	}

	@Test
	fun `weight and date are optional`() {
		val before = LocalDate.now()
		val logged = log("Pull-up", 3, 8)
		val after = LocalDate.now()

		assertNull(logged.weightKg)
		assertTrue(logged.date in before..after)
	}

	@Test
	fun `lists most recent first`() {
		val older = LocalDate.of(2026, 12, 1)
		val newer = LocalDate.of(2026, 12, 2)
		log("Squat", 5, 5, 100.0, date = newer)
		log("Row", 5, 5, 60.0, date = older)
		log("Press", 5, 5, 40.0, date = newer)

		assertEquals(listOf("Press", "Squat", "Row"), tools.listWorkouts().map { it.exercise })
	}

	@Test
	fun `logs cardio without sets and reps`() {
		val date = LocalDate.of(2026, 12, 1)

		val logged = log("Run", distanceKm = 5.0, durationMinutes = 27.5, date = date)

		assertEquals(Workout(1, "Run", null, null, null, 5.0, 27.5, date), logged)
		assertEquals(listOf(logged), tools.listWorkouts())
	}

	@Test
	fun `cardio needs only a distance or a duration`() {
		assertEquals(5.0, log("Run", distanceKm = 5.0).distanceKm)
		assertEquals(30.0, log("Cycling", durationMinutes = 30.0).durationMinutes)
	}

	@Test
	fun `rejects invalid workouts without storing them`() {
		assertRejected("exercise must not be blank") { log(" ", 5, 5) }
		assertRejected("sets must be greater than 0") { log("Squat", 0, 5) }
		assertRejected("reps must be greater than 0") { log("Squat", 5, 0) }
		assertRejected("weightKg must be greater than 0") { log("Squat", 5, 5, 0.0) }
		assertRejected("distanceKm must be greater than 0") { log("Run", distanceKm = 0.0) }
		assertRejected("durationMinutes must be greater than 0") { log("Run", durationMinutes = -1.0) }
		assertRejected("sets and reps must be provided together") { log("Squat", sets = 5) }
		assertRejected("sets and reps must be provided together") { log("Run", reps = 5, distanceKm = 5.0) }
		assertRejected("provide sets and reps, distanceKm or durationMinutes") { log("Squat", weightKg = 100.0) }

		assertTrue(tools.listWorkouts().isEmpty())
	}

	@Test
	fun `updates only the provided fields`() {
		val squat = log("Squat", 5, 3, 100.0, date = LocalDate.of(2026, 12, 1))
		val row = log("Row", 5, 5, 60.0, date = LocalDate.of(2026, 12, 1))

		val updated = update(squat.id, exercise = " Front squat ", weightKg = 80.0)

		assertEquals(squat.copy(exercise = "Front squat", weightKg = 80.0), updated)
		assertEquals(listOf(row, updated), tools.listWorkouts())
	}

	@Test
	fun `rejects invalid updates without changing the workout`() {
		val squat = log("Squat", 5, 3, 100.0)

		assertRejected("exercise must not be blank") { update(squat.id, exercise = " ") }
		assertRejected("sets must be greater than 0") { update(squat.id, sets = 0) }
		assertRejected("No workout with id 99") { update(99, sets = 4) }

		assertEquals(listOf(squat), tools.listWorkouts())
	}

	private fun update(
		id: Long,
		exercise: String? = null,
		sets: Int? = null,
		reps: Int? = null,
		weightKg: Double? = null,
		distanceKm: Double? = null,
		durationMinutes: Double? = null,
		date: LocalDate? = null,
	): Workout = tools.updateWorkout(id, exercise, sets, reps, weightKg, distanceKm, durationMinutes, date)

	private fun assertRejected(reason: String, block: () -> Unit) {
		val error = assertThrows<IllegalArgumentException> { block() }
		assertContains(error.message.orEmpty(), reason)
	}

	private fun log(
		exercise: String,
		sets: Int? = null,
		reps: Int? = null,
		weightKg: Double? = null,
		distanceKm: Double? = null,
		durationMinutes: Double? = null,
		date: LocalDate? = null,
	): Workout = tools.logWorkout(exercise, sets, reps, weightKg, distanceKm, durationMinutes, date)
}
