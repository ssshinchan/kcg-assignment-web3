package edu.kcg.m25w7497.web.core.config

import edu.kcg.m25w7497.common.config.AssignmentConfig
import io.swagger.annotations.ApiOperation
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import springfox.documentation.builders.ApiInfoBuilder
import springfox.documentation.builders.PathSelectors
import springfox.documentation.builders.RequestHandlerSelectors
import springfox.documentation.service.*
import springfox.documentation.spi.DocumentationType
import springfox.documentation.spi.service.contexts.SecurityContext
import springfox.documentation.spring.web.plugins.Docket
import springfox.documentation.swagger2.annotations.EnableSwagger2

/**
 * Swagger2 API configuration
 *
 */
@Configuration
@EnableSwagger2
class SwaggerConfig {
    /**
     * System base configuration
     */
    @Autowired
    private val assignmentConfig: AssignmentConfig? = null

    /**
     * Whether to enable swagger
     */
    @Value("\${swagger.enabled}")
    private val enabled = false

    /**
     * Set the unified prefix for requests
     */
    @Value("\${swagger.pathMapping}")
    private val pathMapping: String? = null

    /**
     * Create API
     */
    @Bean
    fun createRestApi(): Docket? {
        return Docket(DocumentationType.SWAGGER_2) // Whether to enable Swagger
            .enable(enabled) // Used to create basic information for the API, displayed in the document page (custom display information)
            .apiInfo(apiInfo()) // Set which interfaces are exposed to Swagger for display
            .select() // Scan all annotated APIs, this approach is more flexible
            .apis(RequestHandlerSelectors.withMethodAnnotation(ApiOperation::class.java)) // Scan swagger annotations in the specified package
            // .apis(RequestHandlerSelectors.basePackage("edu.kcg.m25w7497.project.tool.swagger"))
            // Scan all .apis(RequestHandlerSelectors.any())
            .paths(PathSelectors.any())
            .build() /* Set security mode, swagger can set access token */
            .securitySchemes(securitySchemes())
            .securityContexts(securityContexts())
            .pathMapping(pathMapping)
    }

    /**
     * Security mode, here specifies that the token is passed through the Authorization request header
     */
    private fun securitySchemes(): MutableList<ApiKey?> {
        val apiKeyList: MutableList<ApiKey?> = ArrayList<ApiKey?>()
        apiKeyList.add(ApiKey("Authorization", "Authorization", "header"))
        return apiKeyList
    }

    /**
     * Security context
     */
    private fun securityContexts(): MutableList<SecurityContext?> {
        val securityContexts: MutableList<SecurityContext?> = ArrayList<SecurityContext?>()
        securityContexts.add(
            SecurityContext.builder()
                .securityReferences(defaultAuth())
                .forPaths(PathSelectors.regex("^(?!auth).*$"))
                .build()
        )
        return securityContexts
    }

    /**
     * Default security reference
     */
    private fun defaultAuth(): MutableList<SecurityReference?> {
        val authorizationScope = AuthorizationScope("global", "accessEverything")
        val authorizationScopes = arrayOfNulls<AuthorizationScope>(1)
        authorizationScopes[0] = authorizationScope
        val securityReferences: MutableList<SecurityReference?> = ArrayList<SecurityReference?>()
        securityReferences.add(SecurityReference("Authorization", authorizationScopes))
        return securityReferences
    }

    /**
     * Add summary information
     */
    private fun apiInfo(): ApiInfo? {
        // Customize with ApiInfoBuilder
        return ApiInfoBuilder() // Set title
            .title("Title: Assignment System_API Documentation") // Description
            .description("Description: Assignment management system for organization and task management") // Author information
            .contact(Contact(assignmentConfig!!.name, null, null)) // Version
            .version("Version:" + assignmentConfig.version)
            .build()
    }
}