package com.workadventure.fitness_mcp

import io.modelcontextprotocol.client.McpClient
import io.modelcontextprotocol.client.McpSyncClient
import io.modelcontextprotocol.client.transport.ServerParameters
import io.modelcontextprotocol.client.transport.StdioClientTransport
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest
import io.modelcontextprotocol.spec.McpSchema.CallToolResult
import io.modelcontextprotocol.spec.McpSchema.TextContent
import tools.jackson.databind.json.JsonMapper
import java.nio.file.Path
import java.time.Duration

fun fitnessClient(): McpClient.SyncSpec {
	val java = Path.of(System.getProperty("java.home"), "bin", "java").toString()
	val server = ServerParameters.builder(java)
		.args("-cp", System.getProperty("java.class.path"), "com.workadventure.fitness_mcp.FitnessMcpApplicationKt")
		.build()
	return McpClient.sync(StdioClientTransport(server, JacksonMcpJsonMapper(JsonMapper())))
		.initializationTimeout(Duration.ofSeconds(60))
		.requestTimeout(Duration.ofSeconds(60))
}

fun McpSyncClient.call(tool: String, arguments: Map<String, Any> = emptyMap()): CallToolResult =
	callTool(CallToolRequest.builder(tool).arguments(arguments).build())

fun CallToolResult.text(): String =
	content().filterIsInstance<TextContent>().joinToString("\n") { it.text() }
