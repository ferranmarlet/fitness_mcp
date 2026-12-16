package com.workadventure.fitness_mcp

import io.modelcontextprotocol.client.McpClient
import io.modelcontextprotocol.client.McpSyncClient
import io.modelcontextprotocol.client.transport.ServerParameters
import io.modelcontextprotocol.client.transport.StdioClientTransport
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper
import io.modelcontextprotocol.spec.McpError
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest
import io.modelcontextprotocol.spec.McpSchema.CallToolResult
import io.modelcontextprotocol.spec.McpSchema.CompleteRequest
import io.modelcontextprotocol.spec.McpSchema.CompleteRequest.CompleteArgument
import io.modelcontextprotocol.spec.McpSchema.GetPromptRequest
import io.modelcontextprotocol.spec.McpSchema.PromptReference
import io.modelcontextprotocol.spec.McpSchema.ReadResourceRequest
import io.modelcontextprotocol.spec.McpSchema.Role
import io.modelcontextprotocol.spec.McpSchema.TextContent
import io.modelcontextprotocol.spec.McpSchema.TextResourceContents
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import tools.jackson.databind.json.JsonMapper
import java.nio.file.Path
import java.time.Duration
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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
	fun `exposes the tools with their required arguments`() {
		val tools = client.listTools().tools().associateBy { it.name() }

		assertEquals(setOf("log_workout", "update_workout", "list_workouts"), tools.keys)
		assertEquals(listOf("exercise"), tools.getValue("log_workout").inputSchema()["required"])
		assertEquals(listOf("id"), tools.getValue("update_workout").inputSchema()["required"])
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

	@Test
	fun `reads an updated workout as a resource`() {
		call("log_workout", mapOf("exercise" to "Squat", "sets" to 5, "reps" to 3, "weightKg" to 100))

		val updated = call("update_workout", mapOf("id" to 1, "weightKg" to 102.5))
		assertNotEquals(true, updated.isError, updated.text())

		val resource = read("workout://1").text()
		assertContains(resource, "\"weightKg\":102.5")
		assertContains(resource, "\"sets\":5")
	}

	@Test
	fun `exposes a workout as a resource template`() {
		val templates = client.listResourceTemplates().resourceTemplates()

		assertEquals(listOf("workout://{id}"), templates.map { it.uriTemplate() })
	}

	@Test
	fun `reads a logged workout as a resource`() {
		call("log_workout", mapOf("exercise" to "Squat", "sets" to 5, "reps" to 3, "date" to "2026-12-01"))

		val resource = read("workout://1")

		assertEquals("application/json", resource.mimeType())
		assertContains(resource.text(), "\"exercise\":\"Squat\"")
		assertContains(resource.text(), "\"date\":\"2026-12-01\"")
	}

	@Test
	fun `reports that a workout resource does not exist`() {
		val error = assertFailsWith<McpError> { read("workout://99") }

		assertContains(error.message.orEmpty(), "No workout with id 99")
	}

	@Test
	fun `exposes the planning prompt requiring only the exercise`() {
		val prompt = client.listPrompts().prompts().single()

		assertEquals("plan_next_session", prompt.name())
		assertEquals(mapOf("exercise" to true, "goal" to false), prompt.arguments().associate { it.name() to it.required() })
	}

	@Test
	fun `plans from a workout logged through the protocol`() {
		call("log_workout", mapOf("exercise" to "Squat", "sets" to 5, "reps" to 3, "weightKg" to 102.5))

		val request = GetPromptRequest.builder("plan_next_session").arguments(mapOf("exercise" to "Squat")).build()
		val message = client.getPrompt(request).messages().single()

		assertEquals(Role.USER, message.role())
		assertContains((message.content() as TextContent).text(), "weightKg=102.5")
	}

	@Test
	fun `completes the planning prompt from a workout logged through the protocol`() {
		call("log_workout", mapOf("exercise" to "Squat", "sets" to 5, "reps" to 3))

		assertEquals(listOf("Squat"), complete("exercise", "sq"))
		assertEquals(listOf("strength"), complete("goal", "s"))
	}

	private fun complete(argument: String, typed: String): List<String> =
		client.completeCompletion(
			CompleteRequest.builder(PromptReference("plan_next_session"), CompleteArgument(argument, typed)).build(),
		).completion().values()

	private fun read(uri: String): TextResourceContents =
		client.readResource(ReadResourceRequest.builder(uri).build()).contents().single() as TextResourceContents

	private fun call(tool: String, arguments: Map<String, Any>): CallToolResult =
		client.callTool(CallToolRequest.builder(tool).arguments(arguments).build())

	private fun CallToolResult.text(): String =
		content().filterIsInstance<TextContent>().joinToString("\n") { it.text() }
}
