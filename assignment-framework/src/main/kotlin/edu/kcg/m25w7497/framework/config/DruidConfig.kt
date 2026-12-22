package edu.kcg.m25w7497.framework.config

import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceBuilder
import com.alibaba.druid.spring.boot.autoconfigure.properties.DruidStatProperties
import com.alibaba.druid.util.Utils
import edu.kcg.m25w7497.common.enums.DataSourceType
import edu.kcg.m25w7497.common.utils.spring.SpringUtils.Companion.getBean
import edu.kcg.m25w7497.framework.config.properties.DruidProperties
import edu.kcg.m25w7497.framework.datasource.DynamicDataSource
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import java.io.IOException
import javax.servlet.*
import javax.servlet.FilterConfig
import javax.sql.DataSource

/**
 * Druid configuration for multi-datasource
 *
 */
@Configuration
class DruidConfig {
    @Bean
    @ConfigurationProperties("spring.datasource.druid.master")
    fun masterDataSource(druidProperties: DruidProperties): DataSource? {
        val dataSource = DruidDataSourceBuilder.create().build()
        return druidProperties.dataSource(dataSource)
    }

    @Bean
    @ConfigurationProperties("spring.datasource.druid.slave")
    @ConditionalOnProperty(prefix = "spring.datasource.druid.slave", name = ["enabled"], havingValue = "true")
    fun slaveDataSource(druidProperties: DruidProperties): DataSource? {
        val dataSource = DruidDataSourceBuilder.create().build()
        return druidProperties.dataSource(dataSource)
    }

    @Bean(name = ["dynamicDataSource"])
    @Primary
    fun dataSource(masterDataSource: DataSource?): DynamicDataSource {
        val targetDataSources: MutableMap<Any?, Any?> = HashMap<Any?, Any?>()
        targetDataSources.put(DataSourceType.MASTER.name, masterDataSource)
        setDataSource(targetDataSources, DataSourceType.SLAVE.name, "slaveDataSource")
        return DynamicDataSource(masterDataSource!!, targetDataSources)
    }

    /**
     * Set datasource
     *
     * @param targetDataSources Alternative datasource collection
     * @param sourceName Datasource name
     * @param beanName Bean name
     */
    fun setDataSource(targetDataSources: MutableMap<Any?, Any?>, sourceName: String?, beanName: String) {
        try {
            val dataSource = getBean<DataSource?>(beanName)
            targetDataSources.put(sourceName, dataSource)
        } catch (e: Exception) {
        }
    }

    /**
     * Remove advertisement at the bottom of the monitoring page
     */
    @Bean
    @ConditionalOnProperty(name = ["spring.datasource.druid.statViewServlet.enabled"], havingValue = "true")
    fun removeDruidFilterRegistrationBean(properties: DruidStatProperties): FilterRegistrationBean<*> {
        // Get web monitoring page parameters
        val config = properties.getStatViewServlet()
        // Extract common.js configuration path
        val pattern = if (config.getUrlPattern() != null) config.getUrlPattern() else "/druid/*"
        val commonJsPattern = pattern.replace("\\*".toRegex(), "js/common.js")
        val filePath = "support/http/resources/js/common.js"
        // Create filter for filtering
        val filter: Filter = object : Filter {
            @Throws(ServletException::class)
            override fun init(filterConfig: FilterConfig?) {
            }

            @Throws(IOException::class, ServletException::class)
            override fun doFilter(request: ServletRequest?, response: ServletResponse, chain: FilterChain) {
                chain.doFilter(request, response)
                // Reset buffer, response headers will not be reset
                response.resetBuffer()
                // Get common.js
                var text = Utils.readFromResource(filePath)
                // Regex replace banner, remove bottom advertisement information
                text = text.replace("<a.*?banner\"></a><br/>".toRegex(), "")
                text = text.replace("powered.*?shrek.wang</a>".toRegex(), "")
                response.getWriter().write(text)
            }

            override fun destroy() {
            }
        }
        val registrationBean = FilterRegistrationBean<Filter>()
        registrationBean.setFilter(filter)
        registrationBean.addUrlPatterns(commonJsPattern)
        return registrationBean
    }
}
