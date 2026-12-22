package edu.kcg.m25w7497.framework.security.handle

import com.alibaba.fastjson.JSON
import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.constant.HttpStatus
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.utils.ServletUtils.renderString
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.framework.manager.AsyncManager.Companion.me
import edu.kcg.m25w7497.framework.manager.factory.AsyncFactory.recordLogininfor
import edu.kcg.m25w7497.framework.web.service.TokenService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Configuration
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler
import java.io.IOException
import javax.servlet.ServletException
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse

/**
 * Custom logout handler returns success
 *
 */
@Configuration
class LogoutSuccessHandlerImpl : LogoutSuccessHandler {
    @Autowired
    private val tokenService: TokenService? = null

    /**
     * Logout handling
     *
     * @return
     */
    @Throws(IOException::class, ServletException::class)
    override fun onLogoutSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication?
    ) {
        val loginUser = tokenService!!.getLoginUser(request)
        if (isNotNull(loginUser)) {
            val userName = loginUser!!.getUsername()
            // Delete user cache record
            tokenService.delLoginUser(loginUser.token)
            // Record user logout log
            me().execute(recordLogininfor(userName, Constants.LOGOUT, "Logout successful"))
        }
        renderString(response, JSON.toJSONString(error(HttpStatus.SUCCESS, "Logout successful")))
    }
}
