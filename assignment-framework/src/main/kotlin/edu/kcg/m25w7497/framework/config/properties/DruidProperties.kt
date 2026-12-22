package edu.kcg.m25w7497.framework.config.properties

import com.alibaba.druid.pool.DruidDataSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration

/**
 * Druid configuration properties
 *
 */
@Configuration
class DruidProperties {
    @Value("\${spring.datasource.druid.initialSize}")
    private val initialSize = 0

    @Value("\${spring.datasource.druid.minIdle}")
    private val minIdle = 0

    @Value("\${spring.datasource.druid.maxActive}")
    private val maxActive = 0

    @Value("\${spring.datasource.druid.maxWait}")
    private val maxWait = 0

    @Value("\${spring.datasource.druid.timeBetweenEvictionRunsMillis}")
    private val timeBetweenEvictionRunsMillis = 0

    @Value("\${spring.datasource.druid.minEvictableIdleTimeMillis}")
    private val minEvictableIdleTimeMillis = 0

    @Value("\${spring.datasource.druid.maxEvictableIdleTimeMillis}")
    private val maxEvictableIdleTimeMillis = 0

    @Value("\${spring.datasource.druid.validationQuery}")
    private val validationQuery: String? = null

    @Value("\${spring.datasource.druid.testWhileIdle}")
    private val testWhileIdle = false

    @Value("\${spring.datasource.druid.testOnBorrow}")
    private val testOnBorrow = false

    @Value("\${spring.datasource.druid.testOnReturn}")
    private val testOnReturn = false

    fun dataSource(datasource: DruidDataSource): DruidDataSource {
        /** Configure initial size, minimum, maximum */
        datasource.setInitialSize(initialSize)
        datasource.setMaxActive(maxActive)
        datasource.setMinIdle(minIdle)

        /** Configure timeout for getting connection */
        datasource.setMaxWait(maxWait.toLong())

        /** Configure interval for checking idle connections to close, in milliseconds */
        datasource.setTimeBetweenEvictionRunsMillis(timeBetweenEvictionRunsMillis.toLong())

        /** Configure minimum and maximum survival time for a connection in the pool, in milliseconds */
        datasource.setMinEvictableIdleTimeMillis(minEvictableIdleTimeMillis.toLong())
        datasource.setMaxEvictableIdleTimeMillis(maxEvictableIdleTimeMillis.toLong())

        /**
         * SQL used to detect if connection is valid, should be a query statement, commonly select 'x'.
         * If validationQuery is null, testOnBorrow, testOnReturn, testWhileIdle will not work.
         */
        datasource.setValidationQuery(validationQuery)
        /** Recommended to set true, does not affect performance and ensures security. Check when requesting connection, if idle time > timeBetweenEvictionRunsMillis, execute validationQuery to check connection validity. */
        datasource.setTestWhileIdle(testWhileIdle)
        /** Execute validationQuery when requesting connection to check validity, this configuration will reduce performance. */
        datasource.setTestOnBorrow(testOnBorrow)
        /** Execute validationQuery when returning connection to check validity, this configuration will reduce performance. */
        datasource.setTestOnReturn(testOnReturn)
        return datasource
    }
}
