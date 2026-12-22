package edu.kcg.m25w7497.common.utils

import edu.kcg.m25w7497.common.core.text.Convert.toInt
import edu.kcg.m25w7497.common.core.text.Convert.toStr
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import java.io.IOException
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse
import javax.servlet.http.HttpSession

/**
 * Client utility class
 *
 */
object ServletUtils {
    /**
     * Get String parameter
     */
    @JvmStatic
    fun getParameter(name: String?): String? {
        return request.getParameter(name)
    }

    /**
     * Get String parameter
     */
    @JvmStatic
    fun getParameter(name: String?, defaultValue: String?): String? {
        return toStr(request.getParameter(name), defaultValue)
    }

    /**
     * Get Integer parameter
     */
    @JvmStatic
    fun getParameterToInt(name: String?): Int? {
        return toInt(request.getParameter(name))
    }

    /**
     * Get Integer parameter
     */
    @JvmStatic
    fun getParameterToInt(name: String?, defaultValue: Int?): Int? {
        return toInt(request.getParameter(name), defaultValue)
    }

    /**
     * Get request
     */
    @JvmStatic
    val request: HttpServletRequest
        get() = getRequestAttributes()?.request
            ?: throw IllegalStateException("Current request is not available")

    /**
     * Get response
     */
    val response: HttpServletResponse?
        get() = getRequestAttributes()?.response

    /**
     * Get session
     */
    val session: HttpSession?
        get() = request.getSession(false)

    /**
     * Get ServletRequestAttributes
     */
    @JvmStatic
    fun getRequestAttributes(): ServletRequestAttributes? {
        val attributes = RequestContextHolder.getRequestAttributes()
        return attributes as? ServletRequestAttributes?
    }

    /**
     * Render string to client
     *
     * @param response Render object
     * @param string String to render
     * @return null
     */
    @JvmStatic
    fun renderString(response: HttpServletResponse, string: String?): String? {
        try {
            response.status = 200
            response.contentType = "application/json"
            response.characterEncoding = "utf-8"
            response.writer.print(string)
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    /**
     * Is Ajax asynchronous request
     *
     * @param request
     */
    @JvmStatic
    fun isAjaxRequest(request: HttpServletRequest): Boolean {
        val accept = request.getHeader("accept")
        if (accept != null && accept.indexOf("application/json") != -1) {
            return true
        }

        val xRequestedWith = request.getHeader("X-Requested-With")
        if (xRequestedWith != null && xRequestedWith.indexOf("XMLHttpRequest") != -1) {
            return true
        }

        val uri = request.requestURI
        if (StringUtils.inStringIgnoreCase(uri, ".json", ".xml")) {
            return true
        }

        val ajax = request.getParameter("__ajax")
        if (StringUtils.inStringIgnoreCase(ajax, ".json", ".xml")) {
            return true
        }
        return false
    }
}
