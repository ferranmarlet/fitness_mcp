package com.workadventure.fitness_mcp

import io.modelcontextprotocol.spec.McpSchema.ElicitFormRequest
import io.modelcontextprotocol.spec.McpSchema.ElicitResult.Action
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext
import org.springframework.stereotype.Component

private val noFields = mapOf("type" to "object", "properties" to emptyMap<String, Any>())

@Component
class DeleteWorkoutTool(private val repository: InMemoryWorkoutRepository) {

    @McpTool(
        name = "delete_workout",
        description = "Delete a workout after asking the user to confirm",
        annotations = McpTool.McpAnnotations(destructiveHint = true, openWorldHint = false),
    )
    fun deleteWorkout(
        context: McpSyncRequestContext,
        @McpToolParam(description = "Id of the workout to delete") id: Long,
    ): String {
        val workout = requireNotNull(repository.findAll().find { it.id == id }) { "No workout with id $id" }

        val question = "Delete ${workout.exercise} from ${workout.date}? This can't be undone."
        val answer = context.elicit(ElicitFormRequest.builder(question, noFields).build())

        if (answer.action() != Action.ACCEPT) {
            return "The user did not confirm, so workout $id was kept"
        }
        repository.delete(id)
        return "Deleted workout $id"
    }
}
