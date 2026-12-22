package edu.kcg.m25w7497.common.filter

import edu.kcg.m25w7497.common.utils.StringUtils
import org.springframework.http.MediaType
import java.io.IOException
import javax.servlet.*
import javax.servlet.http.HttpServletRequest

/**
 * Repeatable filter
 *
 */
class RepeatableFilter : Filter {
    @Throws(ServletException::class)
    override fun init(filterConfig: FilterConfig?) {
    }

    @Throws(IOException::class, ServletException::class)
    override fun doFilter(request: ServletRequest?, response: ServletResponse, chain: FilterChain) {
        var requestWrapper: ServletRequest? = null
        if (request is HttpServletRequest && StringUtils.equalsAnyIgnoreCase(
                request.contentType,
                MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_JSON_UTF8_VALUE
            )
        ) {
            requestWrapper = RepeatedlyRequestWrapper(request, response)
        }
        if (null == requestWrapper) {
            chain.doFilter(request, response)
        } else {
            chain.doFilter(requestWrapper, response)
        }
    }

    override fun destroy() {
    }
}
