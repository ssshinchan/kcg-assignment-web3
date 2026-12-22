package edu.kcg.m25w7497.framework.web.service

import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.core.domain.model.LoginUser
import edu.kcg.m25w7497.common.core.redis.RedisCache
import edu.kcg.m25w7497.common.exception.CustomException
import edu.kcg.m25w7497.common.constant.HttpStatus
import edu.kcg.m25w7497.common.exception.user.CaptchaException
import edu.kcg.m25w7497.common.exception.user.CaptchaExpireException
import edu.kcg.m25w7497.common.exception.user.UserPasswordNotMatchException
import edu.kcg.m25w7497.common.utils.MessageUtils.message
import edu.kcg.m25w7497.framework.manager.AsyncManager.Companion.me
import edu.kcg.m25w7497.framework.manager.factory.AsyncFactory.recordLogininfor
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Component
import javax.annotation.Resource

/**
 * Login validation method
 *
 */
@Component
class SysLoginService {
    @Autowired
    private val tokenService: TokenService? = null

    @Resource
    private val authenticationManager: AuthenticationManager? = null

    @Autowired
    private val redisCache: RedisCache? = null

    // Captcha enable switch
    @Value("\${assignment.captchaEnabled:true}")
    private val captchaEnabled = false

    /**
     * Login validation
     *
     * @param username Username
     * @param password Password
     * @param code Captcha
     * @param uuid Unique identifier
     * @return Result
     */
    fun login(username: String?, password: String?, code: String?, uuid: String?): String? {
        // Captcha validation (only when captcha is enabled)
        if (captchaEnabled) {
            if (code.isNullOrBlank()) {
                throw CustomException("Captcha cannot be empty", HttpStatus.BAD_REQUEST)
            }
            val verifyKey = Constants.CAPTCHA_CODE_KEY + uuid
            val captcha = redisCache!!.getCacheObject<String>(verifyKey)
            redisCache.deleteObject(verifyKey)
            if (captcha == null) {
                me().execute(recordLogininfor(username, Constants.LOGIN_FAIL, message("user.jcaptcha.expire")))
                throw CaptchaExpireException()
            }
            if (!code.equals(captcha, ignoreCase = true)) {
                me().execute(recordLogininfor(username, Constants.LOGIN_FAIL, message("user.jcaptcha.error")))
                throw CaptchaException()
            }
        }
        // User validation
        val authentication: Authentication
        try {
            // This method calls UserDetailsServiceImpl.loadUserByUsername
            authentication =
                authenticationManager!!.authenticate(UsernamePasswordAuthenticationToken(username, password))
        } catch (e: Exception) {
            if (e is BadCredentialsException) {
                me().execute(recordLogininfor(username, Constants.LOGIN_FAIL, message("user.password.not.match")))
                throw UserPasswordNotMatchException()
            } else {
                me().execute(recordLogininfor(username, Constants.LOGIN_FAIL, e.message))
                throw CustomException(e.message)
            }
        }
        me().execute(recordLogininfor(username, Constants.LOGIN_SUCCESS, message("user.login.success")))
        val loginUser = authentication.getPrincipal() as LoginUser
        // Generate token
        return tokenService!!.createToken(loginUser)
    }
}
