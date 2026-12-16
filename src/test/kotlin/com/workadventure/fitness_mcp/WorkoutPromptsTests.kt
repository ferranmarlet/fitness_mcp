package com.workadventure.fitness_mcp

import io.modelcontextprotocol.spec.McpSchema.Role
import io.modelcontextprotocol.spec.McpSchema.TextContent
import org.junit.jupiter.api.Test
import java.time.LocalDate
import kotlin.test.assertContains
import kotlin.test.assertEquals

class WorkoutPromptsTests {

	private val repository = InMemoryWorkoutRepository()
	private val prompts = WorkoutPrompts(repository)

	@Test
	fun `speaks as the user`() {
		assertEquals(Role.USER, prompts.planNextSession("Squat", null).role())
	}

	@Test
	fun `includes the exercise and goal`() {
		assertContains(plan("Squat", "strength"), "Plan my next Squat session. My goal is strength.")
	}

	@Test
	fun `goal is optional`() {
		assertContains(plan("Squat"), "My goal is steady progress.")
	}

	@Test
	fun `says when the exercise has no history`() {
		save("Row", day = 1)

		assertContains(plan("Squat"), "No sessions recorded yet.")
	}

	@Test
	fun `includes only the five most recent sessions of the exercise, newest first`() {
		val squats = listOf(3, 1, 6, 2, 5, 5).map { day -> save("Squat", day) }
		save("Row", day = 7)

		val expected = listOf(squats[2], squats[5], squats[4], squats[0], squats[3])

		assertEquals(expected.map { "- $it" }, plan(" squat ").lines().filter { it.startsWith("- ") })
	}

	private fun plan(exercise: String, goal: String? = null): String =
		(prompts.planNextSession(exercise, goal).content() as TextContent).text()

	private fun save(exercise: String, day: Int): Workout =
		Workout(repository.nextId(), exercise, 5, 5, 100.0, null, null, LocalDate.of(2026, 12, day))
			.also(repository::save)
}
