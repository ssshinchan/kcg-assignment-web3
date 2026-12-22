package edu.kcg.m25w7497.common.utils

/**
 * Handle and record log files
 *
 */
object LogUtils {
    @JvmStatic
    fun getBlock(msg: Any?): String {
        var msg = msg
        if (msg == null) {
            msg = ""
        }
        return "[" + msg.toString() + "]"
    }
}
