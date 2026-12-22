package edu.kcg.m25w7497.framework.web.service

import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.core.domain.model.LoginUser
import edu.kcg.m25w7497.common.core.redis.RedisCache
import edu.kcg.m25w7497.common.utils.ServletUtils.request
import edu.kcg.m25w7497.common.utils.StringUtils.isNotEmpty
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.ip.AddressUtils.getRealAddressByIP
import edu.kcg.m25w7497.common.utils.ip.IpUtils.getIpAddr
import edu.kcg.m25w7497.common.utils.uuid.IdUtils.fastUUID
import eu.bitwalker.useragentutils.UserAgent
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit
import javax.servlet.http.HttpServletRequest

/**
 * Token validation handling
 *
 */
@Component
class TokenService {
    // Token custom identifier
    @Value("\${token.header}")
    private val header: String? = null

    // Token secret key
    @Value("\${token.secret}")
    private val secret: String? = null

    // Token validity period (default 30 minutes)
    @Value("\${token.expireTime}")
    private val expireTime = 0

    @Autowired
    private val redisCache: RedisCache? = null

    /**
     * Get user identity information
     *
     * @return User information
     */
    fun getLoginUser(request: HttpServletRequest): LoginUser? {
        // Get token carried in request
        val token = getToken(request)
        if (isNotEmpty(token)) {
            try {
                val claims = parseToken(token)
                // Parse corresponding permissions and user information
                val uuid: String? = claims.get(Constants.LOGIN_USER_KEY) as? String
                if (uuid == null) {
                    return null
                }
                val userKey = getTokenKey(uuid)
                return redisCache!!.getCacheObject<LoginUser>(userKey)
            } catch (e: Exception) {
                // Invalid token, return null
                return null
            }
        }
        return null
    }

    /**
     * Set user identity information
     */
    fun setLoginUser(loginUser: LoginUser) {
        if (isNotNull(loginUser) && isNotEmpty(loginUser.token)) {
            refreshToken(loginUser)
        }
    }

    /**
     * Delete user identity information
     */
    fun delLoginUser(token: String?) {
        if (isNotEmpty(token)) {
            val userKey = getTokenKey(token)
            redisCache!!.deleteObject(userKey)
        }
    }

    /**
     * Create token
     *
     * @param loginUser User information
     * @return Token
     */
    fun createToken(loginUser: LoginUser): String? {
        val token = fastUUID()
        loginUser.token = token
        setUserAgent(loginUser)
        refreshToken(loginUser)

        val claims: MutableMap<String?, Any?> = HashMap<String?, Any?>()
        claims.put(Constants.LOGIN_USER_KEY, token)
        return createToken(claims)
    }

    /**
     * Verify token validity period, auto refresh cache if less than 20 minutes
     *
     * @param loginUser
     * @return Token
     */
    fun verifyToken(loginUser: LoginUser) {
        val expireTime: Long = loginUser.expireTime!!
        val currentTime = System.currentTimeMillis()
        if (expireTime - currentTime <= MILLIS_MINUTE_TEN) {
            refreshToken(loginUser)
        }
    }

    /**
     * Refresh token validity period
     *
     * @param loginUser Login information
     */
    fun refreshToken(loginUser: LoginUser) {
        loginUser.loginTime = System.currentTimeMillis()
        loginUser.expireTime = loginUser.loginTime!! + expireTime * MILLIS_MINUTE
        // Cache loginUser by uuid
        val userKey = getTokenKey(loginUser.token)
        redisCache!!.setCacheObject(userKey, loginUser, expireTime, TimeUnit.MINUTES)
    }

    /**
     * Set user agent information
     *
     * @param loginUser Login information
     */
    fun setUserAgent(loginUser: LoginUser) {
        val userAgent = UserAgent.parseUserAgentString(request.getHeader("User-Agent"))
        val ip = getIpAddr(request)
        loginUser.ipaddr = ip
        loginUser.loginLocation = getRealAddressByIP(ip)
        loginUser.browser = userAgent.getBrowser().getName()
        loginUser.os = userAgent.getOperatingSystem().getName()
    }

    /**
     * Generate token from data claims
     *
     * @param claims Data claims
     * @return Token
     */
    private fun createToken(claims: MutableMap<String?, Any?>): String? {
        val token = Jwts.builder()
            .setClaims(claims)
            .signWith(SignatureAlgorithm.HS512, secret).compact()
        return token
    }

    /**
     * Get data claims from token
     *
     * @param token Token
     * @return Data claims
     */
    private fun parseToken(token: String?): Claims {
        return Jwts.parser()
            .setSigningKey(secret)
            .parseClaimsJws(token)
            .getBody()
    }

    /**
     * Get username from token
     *
     * @param token Token
     * @return Username
     */
    fun getUsernameFromToken(token: String?): String? {
        val claims = parseToken(token)
        return claims.getSubject()
    }

    /**
     * Get request token
     *
     * @param request
     * @return token
     */
    private fun getToken(request: HttpServletRequest): String? {
        var token = request.getHeader(header)
        if (isNotEmpty(token) && token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.replace(Constants.TOKEN_PREFIX, "")
        }
        return token
    }

    private fun getTokenKey(uuid: String?): String {
        return Constants.LOGIN_TOKEN_KEY + uuid
    }

    companion object {
        protected const val MILLIS_SECOND: Long = 1000

        protected val MILLIS_MINUTE: Long = 60 * MILLIS_SECOND

        private val MILLIS_MINUTE_TEN = 20 * 60 * 1000L
    }
}
