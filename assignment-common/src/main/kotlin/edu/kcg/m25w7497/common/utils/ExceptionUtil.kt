package edu.kcg.m25w7497.common.utils

import org.apache.commons.lang3.exception.ExceptionUtils
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Error message handling class.
 *
 */
object ExceptionUtil {
    /**
     * Get detailed error message from exception.
     */
    fun getExceptionMessage(e: Throwable): String? {
        val sw = StringWriter()
        e.printStackTrace(PrintWriter(sw, true))
        val str: String? = sw.toString()
        return str
    }

    fun getRootErrorMseeage(e: Exception?): String {
        var root = ExceptionUtils.getRootCause(e)
        root = (if (root == null) e else root)
        if (root == null) {
            return ""
        }
        val msg = root.message
        if (msg == null) {
            return "null"
        }
        return StringUtils.defaultString(msg, "")
    }
}
