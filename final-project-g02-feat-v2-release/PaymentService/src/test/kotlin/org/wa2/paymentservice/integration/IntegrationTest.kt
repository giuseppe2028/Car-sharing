package org.wa2.paymentservice.integration

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.util.TestPropertyValues
import org.springframework.context.ApplicationContextInitializer
import org.springframework.context.ConfigurableApplicationContext
import org.springframework.test.context.ContextConfiguration
import org.testcontainers.containers.PostgreSQLContainer
import java.sql.DriverManager
import java.sql.SQLException

@SpringBootTest
@ContextConfiguration(initializers = [IntegrationTest.Initializer::class])
abstract class IntegrationTest {

    companion object {
        private val db = PostgreSQLContainer("postgres:latest")
    }

    internal class Initializer: ApplicationContextInitializer<ConfigurableApplicationContext> {
        override fun initialize(applicationContext: ConfigurableApplicationContext) {
            db.withInitScript("./schema.sql").start()

            TestPropertyValues.of(
                "spring.datasource.url=${db.jdbcUrl}",
                "spring.datasource.username=${db.username}",
                "spring.datasource.password=${db.password}"
            ).applyTo(applicationContext.environment)
            try {
                val conn = DriverManager.getConnection(db.jdbcUrl, db.username, db.password)
                conn.createStatement().use { stmt ->
                    val rs = stmt.executeQuery("SELECT 1")
                    if (rs.next()) {
                        println("Database connection test successful: ${rs.getInt(1)}")
                    }
                }
                conn.close()
            } catch (e: SQLException) {
                println("Database connection test failed: ${e.message}")
            }
        }

    }
}

