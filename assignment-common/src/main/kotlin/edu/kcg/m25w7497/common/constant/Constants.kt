package edu.kcg.m25w7497.common.constant

/**
 * Common constant information
 *
 */
object Constants {
    /**
     * UTF-8 charset
     */
    const val UTF8: String = "UTF-8"

    /**
     * GBK charset
     */
    const val GBK: String = "GBK"

    /**
     * http request
     */
    const val HTTP: String = "http://"

    /**
     * https request
     */
    const val HTTPS: String = "https://"

    /**
     * Common success flag
     */
    const val SUCCESS: String = "0"

    /**
     * Common failure flag
     */
    const val FAIL: String = "1"

    /**
     * Login success
     */
    const val LOGIN_SUCCESS: String = "Success"

    /**
     * Logout
     */
    const val LOGOUT: String = "Logout"

    /**
     * Login failure
     */
    const val LOGIN_FAIL: String = "Error"

    /**
     * Captcha redis key
     */
    const val CAPTCHA_CODE_KEY: String = "captcha_codes:"

    /**
     * Login user redis key
     */
    const val LOGIN_TOKEN_KEY: String = "login_tokens:"

    /**
     * Repeat submit prevention redis key
     */
    const val REPEAT_SUBMIT_KEY: String = "repeat_submit:"

    /**
     * Captcha validity period (minutes)
     */
    const val CAPTCHA_EXPIRATION: Int = 2

    /**
     * Token
     */
    const val TOKEN: String = "token"

    /**
     * Token prefix
     */
    const val TOKEN_PREFIX: String = "Bearer "

    /**
     * Token prefix
     */
    const val LOGIN_USER_KEY: String = "login_user_key"

    /**
     * User ID
     */
    const val JWT_USERID: String = "userid"

    /**
     * Username
     */
    const val JWT_USERNAME: String = "sub"

    /**
     * User avatar
     */
    const val JWT_AVATAR: String = "avatar"

    /**
     * Created time
     */
    const val JWT_CREATED: String = "created"

    /**
     * User authorities
     */
    const val JWT_AUTHORITIES: String = "authorities"

    /**
     * Parameter management cache key
     */
    const val SYS_CONFIG_KEY: String = "sys_config:"

    /**
     * Dictionary management cache key
     */
    const val SYS_DICT_KEY: String = "sys_dict:"

    /**
     * Resource mapping path prefix
     */
    const val RESOURCE_PREFIX: String = "/profile"
}
