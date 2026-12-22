package edu.kcg.m25w7497.common.utils

import edu.kcg.m25w7497.common.constant.HttpStatus
import edu.kcg.m25w7497.common.core.domain.model.LoginUser
import edu.kcg.m25w7497.common.exception.CustomException
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

/**
 * Security service utility class
 *
 */
object SecurityUtils {
    @JvmStatic
    val username: String?
        /**
         * Get user account
         */
        get() {
            try {
                return getLoginUser()?.username
            } catch (e: Exception) {
                throw CustomException("Get user account exception", HttpStatus.UNAUTHORIZED)
            }
        }

    /**
     * Get user
     */
    @JvmStatic
    fun getLoginUser(): LoginUser? {
        try {
            return getAuthentication()?.principal as? LoginUser?
        } catch (e: Exception) {
            throw CustomException("Get user information exception", HttpStatus.UNAUTHORIZED)
        }
    }

    /**
     * Get Authentication
     */
    @JvmStatic
    fun getAuthentication(): Authentication? {
        return SecurityContextHolder.getContext()?.authentication
    }

    /**
     * Generate BCryptPasswordEncoder password
     *
     * @param password Password
     * @return Encrypted string
     */
    @JvmStatic
    fun encryptPassword(password: String?): String? {
        val passwordEncoder = BCryptPasswordEncoder()
        return passwordEncoder.encode(password)
    }

    /**
     * Check if passwords match
     *
     * @param rawPassword Real password
     * @param encodedPassword Encrypted string
     * @return Result
     */
    @JvmStatic
    fun matchesPassword(rawPassword: String?, encodedPassword: String?): Boolean {
        val passwordEncoder = BCryptPasswordEncoder()
        return passwordEncoder.matches(rawPassword, encodedPassword)
    }

    /**
     * Is administrator
     *
     * @param userId User ID
     * @return Result
     */
    @JvmStatic
    fun isAdmin(userId: Long?): Boolean {
        return userId != null && 1L == userId
    }
}
