package edu.kcg.m25w7497.framework.config

import edu.kcg.m25w7497.common.filter.RepeatableFilter
import edu.kcg.m25w7497.common.filter.XssFilter
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import javax.servlet.DispatcherType

/**
 * Filter configuration
 *
 */
@Configuration
class FilterConfig {
    @Value("\${xss.enabled}")
    private val enabled: String? = null

    @Value("\${xss.excludes}")
    private val excludes: String? = null

    @Value("\${xss.urlPatterns}")
    private val urlPatterns: String? = null

    @Bean
    fun xssFilterRegistration(): FilterRegistrationBean<XssFilter> {
        val registration = FilterRegistrationBean<XssFilter>()
        registration.setDispatcherTypes(DispatcherType.REQUEST)
        registration.filter = XssFilter()
        val patterns = urlPatterns?.split(",")?.toTypedArray() ?: emptyArray()
        registration.addUrlPatterns(*patterns)
        registration.setName("xssFilter")
        registration.order = FilterRegistrationBean.HIGHEST_PRECEDENCE
        val initParameters: MutableMap<String, String> = HashMap()
        initParameters["excludes"] = excludes ?: ""
        initParameters["enabled"] = enabled ?: ""
        registration.initParameters = initParameters
        return registration
    }

    @Bean
    fun someFilterRegistration(): FilterRegistrationBean<RepeatableFilter> {
        val registration = FilterRegistrationBean<RepeatableFilter>()
        registration.filter = RepeatableFilter()
        registration.addUrlPatterns("/*")
        registration.setName("repeatableFilter")
        registration.order = FilterRegistrationBean.LOWEST_PRECEDENCE
        return registration
    }
}
