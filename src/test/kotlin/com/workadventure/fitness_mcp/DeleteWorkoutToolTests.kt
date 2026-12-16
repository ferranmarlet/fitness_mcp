package com.workadventure.fitness_mcp

import io.modelcontextprotocol.client.McpSyncClient
import io.modelcontextprotocol.spec.McpSchema.ClientCapabilities
import io.modelcontextprotocol.spec.McpSchema.ElicitResult
import io.modelcontextprotocol.spec.McpSchema.ElicitResult.Action
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class DeleteWorkoutToolTests {

	private lateinit var client: McpSyncClient
	private val questions = mutableListOf<String>()

	@AfterEach
	fun stopServer() {
		client.closeGracefully()
	}

	@Test
	fun `deletes only the confirmed workout`() {
		connectAnswering(ElicitResult(Action.ACCEPT, mapOf("confirm" to true)))
		logSquat()
		client.call("log_workout", mapOf("exercise" to "Run", "distanceKm" to 5))

		val result = client.call("delete_workout", mapOf("id" to 1))

		assertNotEquals(true, result.isError, result.text())
		assertEquals(listOf("Delete Squat from 2026-12-01? This can't be undone."), questions)
		assertEquals(listOf("Run"), loggedExercises())
	}

	@Test
	fun `keeps the workout when the confirmation is left unticked`() {
		assertKeptWhenAnswering(ElicitResult(Action.ACCEPT, mapOf("confirm" to false)))
	}

	@Test
	fun `keeps the workout when the user declines`() {
		assertKeptWhenAnswering(ElicitResult(Action.DECLINE, emptyMap()))
	}

	@Test
	fun `keeps the workout when the user cancels`() {
		assertKeptWhenAnswering(ElicitResult(Action.CANCEL, emptyMap()))
	}

	@Test
	fun `keeps the workout when the client cannot ask the user`() {
		client = fitnessClient().build()
		client.initialize()
		logSquat()

		val result = client.call("delete_workout", mapOf("id" to 1))

		assertEquals(true, result.isError)
		assertContains(result.text(), "Elicitation not supported")
		assertEquals(listOf("Squat"), loggedExercises())
	}

	@Test
	fun `reports an unknown workout without asking the user`() {
		connectAnswering(ElicitResult(Action.ACCEPT, mapOf("confirm" to true)))

		val result = client.call("delete_workout", mapOf("id" to 99))

		assertEquals(true, result.isError)
		assertContains(result.text(), "No workout with id 99")
		assertEquals(emptyList(), questions)
	}

	private fun assertKeptWhenAnswering(answer: ElicitResult) {
		connectAnswering(answer)
		logSquat()

		val result = client.call("delete_workout", mapOf("id" to 1))

		assertNotEquals(true, result.isError, result.text())
		assertContains(result.text(), "workout 1 was kept")
		assertEquals(1, questions.size)
		assertEquals(listOf("Squat"), loggedExercises())
	}

	private fun connectAnswering(answer: ElicitResult) {
		client = fitnessClient()
			.capabilities(ClientCapabilities.builder().elicitation().build())
			.elicitation { request ->
				questions += request.message()
				answer
			}
			.build()
		client.initialize()
	}

	private fun logSquat() {
		client.call("log_workout", mapOf("exercise" to "Squat", "sets" to 5, "reps" to 3, "date" to "2026-12-01"))
	}

	private fun loggedExercises(): List<String> =
		Regex("\"exercise\":\"([^\"]+)\"").findAll(client.call("list_workouts").text()).map { it.groupValues[1] }.toList()
}
