package edu.kcg.m25w7497.framework.security.handle

import com.alibaba.fastjson.JSON
import edu.kcg.m25w7497.common.constant.HttpStatus
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.utils.ServletUtils.renderString
import edu.kcg.m25w7497.common.utils.StringUtils.format
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.stereotype.Component
import java.io.IOException
import java.io.Serializable
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse

/**
 * Authentication failure handler returns unauthorized
 *
 */
@Component
class AuthenticationEntryPointImpl : AuthenticationEntryPoint, Serializable {
    @Throws(IOException::class)
    override fun commence(request: HttpServletRequest, response: HttpServletResponse, e: AuthenticationException?) {
        val code = HttpStatus.UNAUTHORIZED
        val msg = format("Request access: {}, authentication failed, unable to access system resources", request.getRequestURI())
        renderString(response, JSON.toJSONString(error(code, msg)))
    }

    companion object {
        private val serialVersionUID = -8970718410437077606L
    }
}
