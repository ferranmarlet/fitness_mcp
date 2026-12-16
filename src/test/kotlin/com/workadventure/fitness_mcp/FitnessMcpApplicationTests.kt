package com.workadventure.fitness_mcp

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

// Gradle talks to the test JVM over stdin/stdout, which the STDIO transport would take over.
@SpringBootTest(properties = ["spring.ai.mcp.server.stdio=false"])
class FitnessMcpApplicationTests {

	@Test
	fun contextLoads() {
	}

}
