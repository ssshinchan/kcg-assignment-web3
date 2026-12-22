package edu.kcg.m25w7497.framework.config

import edu.kcg.m25w7497.common.utils.Threads.printException
import org.apache.commons.lang3.concurrent.BasicThreadFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledThreadPoolExecutor
import java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy

/**
 * Thread pool configuration
 *
 */
@Configuration
class ThreadPoolConfig {
    // Core thread pool size
    private val corePoolSize = 50

    // Maximum number of threads that can be created
    private val maxPoolSize = 200

    // Maximum queue length
    private val queueCapacity = 1000

    // Idle time allowed for thread pool maintenance threads
    private val keepAliveSeconds = 300

    @Bean(name = ["threadPoolTaskExecutor"])
    fun threadPoolTaskExecutor(): ThreadPoolTaskExecutor {
        val executor = ThreadPoolTaskExecutor()
        executor.setMaxPoolSize(maxPoolSize)
        executor.setCorePoolSize(corePoolSize)
        executor.setQueueCapacity(queueCapacity)
        executor.setKeepAliveSeconds(keepAliveSeconds)
        // Thread pool policy for rejected tasks (no threads available)
        executor.setRejectedExecutionHandler(CallerRunsPolicy())
        return executor
    }

    /**
     * Execute periodic or scheduled tasks
     */
    @Bean(name = ["scheduledExecutorService"])
    protected fun scheduledExecutorService(): ScheduledExecutorService {
        return object : ScheduledThreadPoolExecutor(
            corePoolSize,
            BasicThreadFactory.Builder().namingPattern("schedule-pool-%d").daemon(true).build()
        ) {
            override fun afterExecute(r: Runnable?, t: Throwable?) {
                super.afterExecute(r, t)
                printException(r, t)
            }
        }
    }
}
