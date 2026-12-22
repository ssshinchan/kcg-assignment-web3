package edu.kcg.m25w7497.framework.web.domain.server

import edu.kcg.m25w7497.common.utils.Arith.div
import edu.kcg.m25w7497.common.utils.Arith.mul

/**
 * Memory related information
 *
 */
class Mem {
    /**
     * Total memory
     */
    private var total = 0.0

    /**
     * Used memory
     */
    private var used = 0.0

    /**
     * Free memory
     */
    private var free = 0.0

    fun getTotal(): Double {
        return div(total, (1024 * 1024 * 1024).toDouble(), 2)
    }

    fun setTotal(total: Long) {
        this.total = total.toDouble()
    }

    fun getUsed(): Double {
        return div(used, (1024 * 1024 * 1024).toDouble(), 2)
    }

    fun setUsed(used: Long) {
        this.used = used.toDouble()
    }

    fun getFree(): Double {
        return div(free, (1024 * 1024 * 1024).toDouble(), 2)
    }

    fun setFree(free: Long) {
        this.free = free.toDouble()
    }

    val usage: Double
        get() = mul(div(used, total, 4), 100.0)
}
