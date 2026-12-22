package edu.kcg.m25w7497.common.utils.http

import org.apache.commons.lang3.exception.ExceptionUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.nio.charset.Charset
import javax.servlet.ServletRequest

/**
 * General HTTP utility wrapper
 *
 */
object HttpHelper {
    private val LOGGER: Logger = LoggerFactory.getLogger(HttpHelper::class.java)

    @JvmStatic
    fun getBodyString(request: ServletRequest): String {
        val sb = StringBuilder()
        var reader: BufferedReader? = null
        try {
            request.getInputStream().use { inputStream ->
                reader = BufferedReader(InputStreamReader(inputStream, Charset.forName("UTF-8")))
                var line: String? = ""
                while ((reader.readLine().also { line = it }) != null) {
                    sb.append(line)
                }
            }
        } catch (e: IOException) {
            LOGGER.warn("getBodyString encountered an issue!")
        } finally {
            if (reader != null) {
                try {
                    reader.close()
                } catch (e: IOException) {
                    LOGGER.error(ExceptionUtils.getMessage(e))
                }
            }
        }
        return sb.toString()
    }
}
