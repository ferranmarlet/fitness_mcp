package com.workadventure.fitness_mcp

import io.modelcontextprotocol.spec.McpSchema.CompleteRequest.CompleteArgument
import org.junit.jupiter.api.Test
import java.time.LocalDate
import kotlin.test.assertEquals

class WorkoutCompletionsTests {

	private val repository = InMemoryWorkoutRepository()
	private val completions = WorkoutCompletions(repository)

	@Test
	fun `suggests logged exercises starting with the typed text`() {
		save("Squat", day = 1)
		save("Split squat", day = 2)
		save("Run", day = 3)

		assertEquals(listOf("Split squat", "Squat"), complete("exercise", " s"))
	}

	@Test
	fun `suggests every exercise once, most recent first, before typing`() {
		save("Squat", day = 1)
		save("Run", day = 2)
		save("squat", day = 3)

		assertEquals(listOf("squat", "Run"), complete("exercise", ""))
	}

	@Test
	fun `suggests nothing when no exercise matches`() {
		save("Squat", day = 1)

		assertEquals(emptyList(), complete("exercise", "row"))
	}

	@Test
	fun `suggests goals instead of exercises for the goal`() {
		save("Squat", day = 1)

		assertEquals(listOf("strength"), complete("goal", "S"))
		assertEquals(listOf("strength", "hypertrophy", "endurance"), complete("goal", ""))
	}

	@Test
	fun `suggests nothing for an unknown argument`() {
		save("Squat", day = 1)

		assertEquals(emptyList(), complete("other", ""))
	}

	private fun complete(argument: String, typed: String): List<String> =
		completions.completePlanNextSession(CompleteArgument(argument, typed))

	private fun save(exercise: String, day: Int) =
		repository.save(Workout(repository.nextId(), exercise, 5, 5, null, null, null, LocalDate.of(2026, 12, day)))
}
