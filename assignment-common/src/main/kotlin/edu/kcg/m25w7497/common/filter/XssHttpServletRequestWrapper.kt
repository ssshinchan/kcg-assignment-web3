package edu.kcg.m25w7497.common.filter

import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.html.EscapeUtil
import org.apache.commons.io.IOUtils
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import java.io.ByteArrayInputStream
import java.io.IOException
import javax.servlet.ReadListener
import javax.servlet.ServletInputStream
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletRequestWrapper

/**
 * XSS filter processing
 *
 */
class XssHttpServletRequestWrapper
/**
 * @param request
 */
    (request: HttpServletRequest) : HttpServletRequestWrapper(request) {
    override fun getParameterValues(name: String?): Array<String?>? {
        val values = super.getParameterValues(name)
        if (values != null) {
            val length = values.size
            val escapseValues = arrayOfNulls<String>(length)
            for (i in 0..<length) {
                // Prevent XSS attack and filter leading/trailing spaces
                escapseValues[i] = EscapeUtil.clean(values[i])?.trim { it <= ' ' }
            }
            return escapseValues
        }
        return super.getParameterValues(name)
    }

    @Throws(IOException::class)
    override fun getInputStream(): ServletInputStream? {
        // Non-JSON type, return directly
        if (!this.isJsonRequest) {
            return super.getInputStream()
        }

        // If empty, return directly
        var json = IOUtils.toString(super.getInputStream(), "utf-8")
        if (StringUtils.isEmpty(json)) {
            return super.getInputStream()
        }

        // XSS filter
        json = EscapeUtil.clean(json)?.trim { it <= ' ' } ?: json
        val bis = ByteArrayInputStream(json.toByteArray(charset("utf-8")))
        return object : ServletInputStream() {
            override fun isFinished(): Boolean {
                return true
            }

            override fun isReady(): Boolean {
                return true
            }

            override fun setReadListener(readListener: ReadListener?) {
            }

            @Throws(IOException::class)
            override fun read(): Int {
                return bis.read()
            }
        }
    }

    val isJsonRequest: Boolean
        /**
         * Is JSON request
         *
         * @param request
         */
        get() {
            val header = super.getHeader(HttpHeaders.CONTENT_TYPE)
            return MediaType.APPLICATION_JSON_VALUE.equals(header, ignoreCase = true)
                    || MediaType.APPLICATION_JSON_UTF8_VALUE.equals(header, ignoreCase = true)
        }
}