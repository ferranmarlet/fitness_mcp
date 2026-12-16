package com.workadventure.fitness_mcp

import io.modelcontextprotocol.spec.McpSchema.PromptMessage
import io.modelcontextprotocol.spec.McpSchema.Role
import io.modelcontextprotocol.spec.McpSchema.TextContent
import org.springframework.ai.mcp.annotation.McpArg
import org.springframework.ai.mcp.annotation.McpPrompt
import org.springframework.stereotype.Component

private const val RECENT_SESSIONS = 5

@Component
class WorkoutPrompts(private val repository: InMemoryWorkoutRepository) {

    @McpPrompt(
        name = "plan_next_session",
        description = "Plan the next session of an exercise from its recent history",
    )
    fun planNextSession(
        @McpArg(name = "exercise", description = "Exercise to plan, e.g. Squat", required = true) exercise: String,
        @McpArg(name = "goal", description = "What to aim for, e.g. strength or endurance", required = false) goal: String?,
    ): PromptMessage {
        val history = repository.findAll()
            .filter { it.exercise.equals(exercise.trim(), ignoreCase = true) }
            .sortedWith(mostRecentFirst)
            .take(RECENT_SESSIONS)
            .joinToString("\n") { "- $it" }
            .ifEmpty { "No sessions recorded yet." }

        val text = """
            |Plan my next $exercise session. My goal is ${goal ?: "steady progress"}.
            |
            |My most recent sessions, newest first:
            |$history
            |
            |Suggest concrete numbers and explain in one sentence why they follow from my history.
            |Once I confirm I have done it, record it with log_workout.
        """.trimMargin()

        return PromptMessage(Role.USER, TextContent.builder(text).build())
    }
}
