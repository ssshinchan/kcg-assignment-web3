package edu.kcg.m25w7497.common.utils

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Precise floating-point arithmetic
 *
 */
object Arith {
    /** Default division scale  */
    private const val DEF_DIV_SCALE = 10

    /**
     * Provides precise addition operation.
     * @param v1 Augend
     * @param v2 Addend
     * @return Sum of two parameters
     */
    fun add(v1: Double, v2: Double): Double {
        val b1 = BigDecimal(v1.toString())
        val b2 = BigDecimal(v2.toString())
        return b1.add(b2).toDouble()
    }

    /**
     * Provides precise subtraction operation.
     * @param v1 Minuend
     * @param v2 Subtrahend
     * @return Difference of two parameters
     */
    fun sub(v1: Double, v2: Double): Double {
        val b1 = BigDecimal(v1.toString())
        val b2 = BigDecimal(v2.toString())
        return b1.subtract(b2).toDouble()
    }

    /**
     * Provides precise multiplication operation.
     * @param v1 Multiplicand
     * @param v2 Multiplier
     * @return Product of two parameters
     */
    @JvmStatic
    fun mul(v1: Double, v2: Double): Double {
        val b1 = BigDecimal(v1.toString())
        val b2 = BigDecimal(v2.toString())
        return b1.multiply(b2).toDouble()
    }

    /**
     * Provides (relatively) precise division operation. When the division is indivisible,
     * the scale parameter specifies the precision, rounding off subsequent digits.
     * @param v1 Dividend
     * @param v2 Divisor
     * @param scale Number of decimal places to round to
     * @return Quotient of two parameters
     */
    /**
     * Provides (relatively) precise division operation. When indivisible,
     * rounds to 10 decimal places by default.
     * @param v1 Dividend
     * @param v2 Divisor
     * @return Quotient of two parameters
     */
    @JvmStatic
    @JvmOverloads
    fun div(v1: Double, v2: Double, scale: Int = DEF_DIV_SCALE): Double {
        require(scale >= 0) { "The scale must be a positive integer or zero" }
        val b1 = BigDecimal(v1.toString())
        val b2 = BigDecimal(v2.toString())
        if (b1.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.toDouble()
        }
        return b1.divide(b2, scale, RoundingMode.HALF_UP).toDouble()
    }

    /**
     * Provides precise decimal rounding.
     * @param v Number to round
     * @param scale Number of decimal places to keep
     * @return Rounded result
     */
    @JvmStatic
    fun round(v: Double, scale: Int): Double {
        require(scale >= 0) { "The scale must be a positive integer or zero" }
        val b = BigDecimal(v.toString())
        val one = BigDecimal("1")
        return b.divide(one, scale, RoundingMode.HALF_UP).toDouble()
    }
}
