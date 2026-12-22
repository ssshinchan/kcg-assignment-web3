package edu.kcg.m25w7497.framework.datasource

import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Datasource switching handling
 *
 */
object DynamicDataSourceContextHolder {
    val log: Logger = LoggerFactory.getLogger(DynamicDataSourceContextHolder::class.java)

    /**
     * Use ThreadLocal to maintain variables, ThreadLocal provides independent variable copies for each thread using the variable,
     * so each thread can independently change its own copy without affecting other threads' copies.
     */
    private val CONTEXT_HOLDER = ThreadLocal<String?>()

    var dataSourceType: String?
        /**
         * Get datasource variable
         */
        get() = CONTEXT_HOLDER.get()
        /**
         * Set datasource variable
         */
        set(dsType) {
            log.info("Switching to {} datasource", dsType)
            CONTEXT_HOLDER.set(dsType)
        }

    /**
     * Clear datasource variable
     */
    fun clearDataSourceType() {
        CONTEXT_HOLDER.remove()
    }
}
