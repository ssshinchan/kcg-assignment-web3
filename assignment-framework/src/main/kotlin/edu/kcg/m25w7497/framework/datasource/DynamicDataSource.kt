package edu.kcg.m25w7497.framework.datasource

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource
import javax.sql.DataSource

/**
 * Dynamic datasource
 *
 */
class DynamicDataSource(defaultTargetDataSource: DataSource, targetDataSources: MutableMap<Any?, Any?>) :
    AbstractRoutingDataSource() {
    init {
        super.setDefaultTargetDataSource(defaultTargetDataSource)
        super.setTargetDataSources(targetDataSources)
        super.afterPropertiesSet()
    }

    override fun determineCurrentLookupKey(): Any? {
        return DynamicDataSourceContextHolder.dataSourceType
    }
}
