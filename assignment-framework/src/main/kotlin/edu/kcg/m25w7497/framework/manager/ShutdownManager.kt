package edu.kcg.m25w7497.framework.manager

import edu.kcg.m25w7497.framework.manager.AsyncManager.Companion.me
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import javax.annotation.PreDestroy

/**
 * Ensure background threads are closed when application exits
 *
 */
@Component
class ShutdownManager {
    @PreDestroy
    fun destroy() {
        shutdownAsyncManager()
    }

    /**
     * Stop async execution task
     */
    private fun shutdownAsyncManager() {
        try {
            logger.info("====Closing background task thread pool====")
            me().shutdown()
        } catch (e: Exception) {
            logger.error(e.message, e)
        }
    }

    companion object {
        private val logger: Logger = LoggerFactory.getLogger("sys-user")
    }
}
