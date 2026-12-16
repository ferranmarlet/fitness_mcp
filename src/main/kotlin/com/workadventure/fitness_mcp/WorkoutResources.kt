package com.workadventure.fitness_mcp

import org.springframework.ai.mcp.annotation.McpResource
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

@Component
class WorkoutResources(private val repository: InMemoryWorkoutRepository) {

    private val jsonMapper = JsonMapper()

    @McpResource(
        uri = "workout://{id}",
        name = "workout",
        description = "A single recorded workout",
        mimeType = "application/json",
    )
    fun workout(id: String): String {
        val workout = repository.findAll().find { it.id == id.toLongOrNull() }
        return jsonMapper.writeValueAsString(requireNotNull(workout) { "No workout with id $id" })
    }
}
