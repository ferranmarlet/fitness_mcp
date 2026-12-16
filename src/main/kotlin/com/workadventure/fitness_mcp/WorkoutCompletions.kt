package com.workadventure.fitness_mcp

import io.modelcontextprotocol.spec.McpSchema.CompleteRequest.CompleteArgument
import org.springframework.ai.mcp.annotation.McpComplete
import org.springframework.stereotype.Component

@Component
class WorkoutCompletions(private val repository: InMemoryWorkoutRepository) {

    @McpComplete(prompt = "plan_next_session")
    fun completePlanNextSession(argument: CompleteArgument): List<String> =
        when (argument.name()) {
            "exercise" -> loggedExercises()
            "goal" -> listOf("strength", "hypertrophy", "endurance")
            else -> emptyList()
        }.filter { it.startsWith(argument.value().trim(), ignoreCase = true) }

    private fun loggedExercises(): List<String> =
        repository.findAll()
            .sortedWith(mostRecentFirst)
            .map(Workout::exercise)
            .distinctBy(String::lowercase)
}
