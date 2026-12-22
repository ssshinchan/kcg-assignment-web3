package edu.kcg.m25w7497.framework.web.domain.server

import edu.kcg.m25w7497.common.utils.Arith.mul
import edu.kcg.m25w7497.common.utils.Arith.round

/**
 * CPU related information
 *
 */
class Cpu {
    /**
     * Number of cores
     */
    var cpuNum: Int = 0

    /**
     * CPU total usage rate
     */
    private var total = 0.0

    /**
     * CPU system usage rate
     */
    var sys: Double = 0.0
        get() = round(mul(field / total, 100.0), 2)

    /**
     * CPU user usage rate
     */
    var used: Double = 0.0
        get() = round(mul(field / total, 100.0), 2)

    /**
     * CPU current wait rate
     */
    var wait: Double = 0.0
        get() = round(mul(field / total, 100.0), 2)

    /**
     * CPU current idle rate
     */
    var free: Double = 0.0
        get() = round(mul(field / total, 100.0), 2)

    fun getTotal(): Double {
        return round(mul(total, 100.0), 2)
    }

    fun setTotal(total: Double) {
        this.total = total
    }
}
