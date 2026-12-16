package com.workadventure.fitness_mcp

import io.modelcontextprotocol.client.McpClient
import io.modelcontextprotocol.client.McpSyncClient
import io.modelcontextprotocol.client.transport.ServerParameters
import io.modelcontextprotocol.client.transport.StdioClientTransport
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest
import io.modelcontextprotocol.spec.McpSchema.CallToolResult
import io.modelcontextprotocol.spec.McpSchema.TextContent
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import tools.jackson.databind.json.JsonMapper
import java.nio.file.Path
import java.time.Duration
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class McpStdioTests {

	private lateinit var client: McpSyncClient

	@BeforeEach
	fun startServer() {
		val java = Path.of(System.getProperty("java.home"), "bin", "java").toString()
		val server = ServerParameters.builder(java)
			.args("-cp", System.getProperty("java.class.path"), "com.workadventure.fitness_mcp.FitnessMcpApplicationKt")
			.build()
		client = McpClient.sync(StdioClientTransport(server, JacksonMcpJsonMapper(JsonMapper())))
			.initializationTimeout(Duration.ofSeconds(60))
			.requestTimeout(Duration.ofSeconds(60))
			.build()
		client.initialize()
	}

	@AfterEach
	fun stopServer() {
		client.closeGracefully()
	}

	@Test
	fun `exposes both tools requiring only the exercise name`() {
		val tools = client.listTools().tools().associateBy { it.name() }

		assertEquals(setOf("log_workout", "list_workouts"), tools.keys)
		assertEquals(
			setOf("exercise"),
			(tools.getValue("log_workout").inputSchema()["required"] as List<*>).toSet(),
		)
	}

	@Test
	fun `lists a workout logged through the protocol`() {
		val logged = call(
			"log_workout",
			mapOf("exercise" to "Squat", "sets" to 5, "reps" to 3, "weightKg" to 102.5, "date" to "2026-12-01"),
		)
		assertNotEquals(true, logged.isError, logged.text())

		val listed = call("list_workouts", emptyMap()).text()

		assertContains(listed, "\"exercise\":\"Squat\"")
		assertContains(listed, "\"weightKg\":102.5")
		assertContains(listed, "\"date\":\"2026-12-01\"")
	}

	@Test
	fun `lists a cardio workout logged through the protocol`() {
		val logged = call("log_workout", mapOf("exercise" to "Run", "distanceKm" to 5, "durationMinutes" to 27.5))
		assertNotEquals(true, logged.isError, logged.text())

		val listed = call("list_workouts", emptyMap()).text()

		assertContains(listed, "\"exercise\":\"Run\"")
		assertContains(listed, "\"distanceKm\":5.0")
		assertContains(listed, "\"durationMinutes\":27.5")
	}

	@Test
	fun `reports why a workout is invalid`() {
		val result = call("log_workout", mapOf("exercise" to "Squat", "sets" to 0, "reps" to 3))

		assertEquals(true, result.isError)
		assertContains(result.text(), "sets must be greater than 0")
	}

	private fun call(tool: String, arguments: Map<String, Any>): CallToolResult =
		client.callTool(CallToolRequest.builder(tool).arguments(arguments).build())

	private fun CallToolResult.text(): String =
		content().filterIsInstance<TextContent>().joinToString("\n") { it.text() }
}
