package edu.kcg.m25w7497

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration

/**
 * Application entry point
 *
 */
@SpringBootApplication(exclude = [DataSourceAutoConfiguration::class])
open class AssignmentApplication {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // System.setProperty("spring.devtools.restart.enabled", "false"); a test
            SpringApplication.run(AssignmentApplication::class.java, *args)
        }
    }
}
