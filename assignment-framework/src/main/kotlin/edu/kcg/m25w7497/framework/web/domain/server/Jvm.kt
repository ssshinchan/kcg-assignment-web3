package edu.kcg.m25w7497.framework.web.domain.server

import edu.kcg.m25w7497.common.utils.Arith.div
import edu.kcg.m25w7497.common.utils.Arith.mul
import edu.kcg.m25w7497.common.utils.DateUtils.getDatePoor
import edu.kcg.m25w7497.common.utils.DateUtils.nowDate
import edu.kcg.m25w7497.common.utils.DateUtils.parseDateToStr
import edu.kcg.m25w7497.common.utils.DateUtils.serverStartDate
import edu.kcg.m25w7497.common.utils.DateUtils.YYYY_MM_DD_HH_MM_SS
import java.lang.management.ManagementFactory

/**
 * JVM related information
 *
 */
class Jvm {
    /**
     * Current JVM total memory usage (M)
     */
    private var total = 0.0

    /**
     * JVM maximum available memory (M)
     */
    private var maxField = 0.0

    val max: Double
        get() = div(maxField, (1024 * 1024).toDouble(), 2)

    fun setMax(max: Double) {
        this.maxField = max
    }

    /**
     * JVM free memory (M)
     */
    private var free = 0.0

    /**
     * JDK version
     */
    var version: String? = null

    /**
     * JDK path
     */
    var home: String? = null

    fun getTotal(): Double {
        return div(total, (1024 * 1024).toDouble(), 2)
    }

    fun setTotal(total: Double) {
        this.total = total
    }

    fun getFree(): Double {
        return div(free, (1024 * 1024).toDouble(), 2)
    }

    fun setFree(free: Double) {
        this.free = free
    }

    val used: Double
        get() = div(total - free, (1024 * 1024).toDouble(), 2)

    val usage: Double
        get() = mul(div(total - free, total, 4), 100.0)

    val name: String?
        /**
         * Get JDK name
         */
        get() = ManagementFactory.getRuntimeMXBean().getVmName()

    val startTime: String
        /**
         * JDK start time
         */
        get() = parseDateToStr(YYYY_MM_DD_HH_MM_SS, serverStartDate)

    val runTime: String
        /**
         * JDK run time
         */
        get() = getDatePoor(nowDate, serverStartDate)
}
