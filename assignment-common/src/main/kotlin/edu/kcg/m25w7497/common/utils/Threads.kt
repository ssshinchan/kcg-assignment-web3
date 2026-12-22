package edu.kcg.m25w7497.common.utils

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.concurrent.*

/**
 * Thread related utility class.
 *
 */
object Threads {
    private val logger: Logger = LoggerFactory.getLogger(Threads::class.java)

    /**
     * Sleep wait, in milliseconds
     */
    fun sleep(milliseconds: Long) {
        try {
            Thread.sleep(milliseconds)
        } catch (e: InterruptedException) {
            return
        }
    }

    /**
     * Stop thread pool
     * First use shutdown to stop receiving new tasks and try to complete all existing tasks.
     * If timeout, call shutdownNow to cancel pending tasks in workQueue and interrupt all blocking functions.
     * If still timeout, force exit.
     * Also handles the case where the thread itself is interrupted during shutdown.
     */
    @JvmStatic
    fun shutdownAndAwaitTermination(pool: ExecutorService?) {
        if (pool != null && !pool.isShutdown()) {
            pool.shutdown()
            try {
                if (!pool.awaitTermination(120, TimeUnit.SECONDS)) {
                    pool.shutdownNow()
                    if (!pool.awaitTermination(120, TimeUnit.SECONDS)) {
                        logger.info("Pool did not terminate")
                    }
                }
            } catch (ie: InterruptedException) {
                pool.shutdownNow()
                Thread.currentThread().interrupt()
            }
        }
    }

    /**
     * Print thread exception information
     */
    @JvmStatic
    fun printException(r: Runnable?, t: Throwable?) {
        var t = t
        if (t == null && r is Future<*>) {
            try {
                val future = r as Future<*>
                if (future.isDone()) {
                    future.get()
                }
            } catch (ce: CancellationException) {
                t = ce
            } catch (ee: ExecutionException) {
                t = ee.cause
            } catch (ie: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }
        if (t != null) {
            logger.error(t.message, t)
        }
    }
}
