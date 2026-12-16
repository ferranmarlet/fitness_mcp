package com.workadventure.fitness_mcp

import io.modelcontextprotocol.spec.McpSchema.ElicitResult.Action
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext
import org.springframework.stereotype.Component

data class DeleteConfirmation(val confirm: Boolean)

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

        val answer = context.elicit(
            { it.message("Delete ${workout.exercise} from ${workout.date}? This can't be undone.") },
            DeleteConfirmation::class.java,
        )

        if (answer.action() != Action.ACCEPT || !answer.structuredContent().confirm) {
            return "The user did not confirm, so workout $id was kept"
        }
        repository.delete(id)
        return "Deleted workout $id"
    }
}
