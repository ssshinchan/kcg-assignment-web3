package edu.kcg.m25w7497.framework.config

import edu.kcg.m25w7497.common.config.AssignmentConfig.Companion.profile
import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.framework.interceptor.RepeatSubmitInterceptor
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.web.filter.CorsFilter
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

/**
 * General configuration
 *
 */
@Configuration
class ResourcesConfig : WebMvcConfigurer {
    @Autowired
    private val repeatSubmitInterceptor: RepeatSubmitInterceptor? = null

    override fun addResourceHandlers(registry: ResourceHandlerRegistry) {
        /** Local file upload path */
        registry.addResourceHandler(Constants.RESOURCE_PREFIX + "/**").addResourceLocations("file:" + profile + "/")

        /** Swagger configuration */
        registry.addResourceHandler("swagger-ui.html").addResourceLocations("classpath:/META-INF/resources/")
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/")
    }

    /**
     * Custom interceptor rules
     */
    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(repeatSubmitInterceptor).addPathPatterns("/**")
    }

    /**
     * CORS configuration
     */
    @Bean
    fun corsFilter(): CorsFilter {
        val source = UrlBasedCorsConfigurationSource()
        val config = CorsConfiguration()
        config.setAllowCredentials(true)
        // Set access source address
        config.addAllowedOrigin("*")
        // Set access source request headers
        config.addAllowedHeader("*")
        // Set access source request methods
        config.addAllowedMethod("*")
        // Configure CORS settings for endpoints
        source.registerCorsConfiguration("/**", config)
        return CorsFilter(source)
    }
}
