package edu.kcg.m25w7497.framework.config

import edu.kcg.m25w7497.common.utils.ServletUtils.request
import org.springframework.stereotype.Component
import javax.servlet.http.HttpServletRequest

/**
 * Service related configuration
 *
 */
@Component
class ServerConfig {
    val url: String
        /**
         * Get complete request path, including: domain, port, context access path
         *
         * @return Service address
         */
        get() {
            val request = request
            return getDomain(request)
        }

    companion object {
        fun getDomain(request: HttpServletRequest): String {
            val url = request.getRequestURL()
            val contextPath = request.getServletContext().getContextPath()
            return url.delete(url.length - request.getRequestURI().length, url.length).append(contextPath).toString()
        }
    }
}
