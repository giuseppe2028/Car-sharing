package it.polito.wa2.apigateway.logger

import jakarta.annotation.PostConstruct
import org.springframework.core.env.Environment
import org.springframework.stereotype.Component

@Component
class ActiveProfileLogger(private val env: Environment) {
    private val logger = org.slf4j.LoggerFactory.getLogger(ActiveProfileLogger::class.java)

    @PostConstruct
    fun logActiveProfile() {
        val profiles = env.activeProfiles.ifEmpty { arrayOf("default") }
        logger.info("✅ Active Spring profiles: ${profiles.joinToString(", ")}")
    }
}

