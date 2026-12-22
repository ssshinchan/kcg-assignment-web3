package edu.kcg.m25w7497.common.utils

import org.apache.commons.lang3.time.DateFormatUtils
import org.apache.commons.lang3.time.DateUtils
import java.lang.management.ManagementFactory
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

/**
 * Time utility class
 *
 */
object DateUtils : DateUtils() {
    var YYYY: String = "yyyy"

    var YYYY_MM: String = "yyyy-MM"

    var YYYY_MM_DD: String = "yyyy-MM-dd"

    var YYYYMMDDHHMMSS: String = "yyyyMMddHHmmss"

    @JvmField
    var YYYY_MM_DD_HH_MM_SS: String = "yyyy-MM-dd HH:mm:ss"

    private val parsePatterns = arrayOf<String?>(
        "yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM",
        "yyyy/MM/dd", "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm", "yyyy/MM",
        "yyyy.MM.dd", "yyyy.MM.dd HH:mm:ss", "yyyy.MM.dd HH:mm", "yyyy.MM"
    )

    @JvmStatic
    val nowDate: Date
        /**
         * Get current Date type date
         *
         * @return Date() current date
         */
        get() = Date()

    val date: String
        /**
         * Get current date, default format is yyyy-MM-dd
         *
         * @return String
         */
        get() = dateTimeNow(YYYY_MM_DD)

    val time: String
        get() = dateTimeNow(YYYY_MM_DD_HH_MM_SS)

    @JvmOverloads
    fun dateTimeNow(format: String = YYYYMMDDHHMMSS): String {
        return parseDateToStr(format, Date())
    }

    fun dateTime(date: Date?): String {
        return parseDateToStr(YYYY_MM_DD, date)
    }

    @JvmStatic
    fun parseDateToStr(format: String, date: Date?): String {
        return SimpleDateFormat(format).format(date)
    }

    fun dateTime(format: String, ts: String?): Date? {
        try {
            return SimpleDateFormat(format).parse(ts)
        } catch (e: ParseException) {
            throw RuntimeException(e)
        }
    }

    /**
     * Date path, i.e. year/month/day such as 2018/08/08
     */
    @JvmStatic
    fun datePath(): String? {
        val now = Date()
        return DateFormatUtils.format(now, "yyyy/MM/dd")
    }

    /**
     * Date path, i.e. year/month/day such as 20180808
     */
    fun dateTime(): String? {
        val now = Date()
        return DateFormatUtils.format(now, "yyyyMMdd")
    }

    /**
     * Convert date string to date format
     */
    @JvmStatic
    fun parseDate(str: Any?): Date? {
        if (str == null) {
            return null
        }
        try {
            return parseDate(str.toString(), *parsePatterns)
        } catch (e: ParseException) {
            return null
        }
    }

    @JvmStatic
    val serverStartDate: Date
        /**
         * Get server startup time
         */
        get() {
            val time = ManagementFactory.getRuntimeMXBean().getStartTime()
            return Date(time)
        }

    /**
     * Calculate time difference between two dates
     */
    @JvmStatic
    fun getDatePoor(endDate: Date, nowDate: Date): String {
        val nd = (1000 * 24 * 60 * 60).toLong()
        val nh = (1000 * 60 * 60).toLong()
        val nm = (1000 * 60).toLong()
        // long ns = 1000;
        // Get millisecond time difference between two times
        val diff = endDate.getTime() - nowDate.getTime()
        // Calculate how many days difference
        val day = diff / nd
        // Calculate how many hours difference
        val hour = diff % nd / nh
        // Calculate how many minutes difference
        val min = diff % nd % nh / nm
        // Calculate how many seconds //output result
        // long sec = diff % nd % nh % nm / ns;
        return day.toString() + "days " + hour + "hours " + min + "minutes"
    }
}
