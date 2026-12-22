package edu.kcg.m25w7497.common.filter

import edu.kcg.m25w7497.common.utils.StringUtils
import java.io.IOException
import java.util.regex.Pattern
import javax.servlet.*
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse

/**
 * XSS attack prevention filter
 *
 */
class XssFilter : Filter {
    /**
     * Excluded URLs
     */
    var excludes: MutableList<String?>? = ArrayList<String?>()

    /**
     * XSS filter switch
     */
    var enabled: Boolean = false

    @Throws(ServletException::class)
    override fun init(filterConfig: FilterConfig) {
        val tempExcludes = filterConfig.getInitParameter("excludes")
        val tempEnabled = filterConfig.getInitParameter("enabled")
        if (StringUtils.isNotEmpty(tempExcludes)) {
            val url: Array<String?> = tempExcludes.split(",".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            var i = 0
            while (url != null && i < url.size) {
                excludes!!.add(url[i])
                i++
            }
        }
        if (StringUtils.isNotEmpty(tempEnabled)) {
            enabled = tempEnabled.toBoolean()
        }
    }

    @Throws(IOException::class, ServletException::class)
    override fun doFilter(request: ServletRequest, response: ServletResponse?, chain: FilterChain) {
        val req = request as HttpServletRequest
        val resp = response as HttpServletResponse?
        if (handleExcludeURL(req, resp)) {
            chain.doFilter(request, response)
            return
        }
        val xssRequest = XssHttpServletRequestWrapper(request)
        chain.doFilter(xssRequest, response)
    }

    private fun handleExcludeURL(request: HttpServletRequest, response: HttpServletResponse?): Boolean {
        if (!enabled) {
            return true
        }
        if (excludes == null || excludes!!.isEmpty()) {
            return false
        }
        val url = request.getServletPath()
        for (pattern in excludes) {
            val p = Pattern.compile("^" + pattern)
            val m = p.matcher(url)
            if (m.find()) {
                return true
            }
        }
        return false
    }

    override fun destroy() {
    }
}