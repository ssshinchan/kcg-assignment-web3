package edu.kcg.m25w7497.framework.manager

import edu.kcg.m25w7497.common.utils.Threads.shutdownAndAwaitTermination
import edu.kcg.m25w7497.common.utils.spring.SpringUtils.Companion.getBean
import java.util.*
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/**
 * Async task manager
 *
 */
class AsyncManager
/**
 * Singleton pattern
 */
private constructor() {
    /**
     * Operation delay 10 milliseconds
     */
    private val OPERATE_DELAY_TIME = 10

    /**
     * Async operation task scheduling thread pool
     */
    private val executor = getBean<ScheduledExecutorService?>("scheduledExecutorService")

    /**
     * Execute task
     *
     * @param task Task
     */
    fun execute(task: TimerTask) {
        executor!!.schedule(task, OPERATE_DELAY_TIME.toLong(), TimeUnit.MILLISECONDS)
    }

    /**
     * Stop task thread pool
     */
    fun shutdown() {
        shutdownAndAwaitTermination(executor)
    }

    companion object {
        private val me = AsyncManager()

        @JvmStatic
        fun me(): AsyncManager {
            return me
        }
    }
}
