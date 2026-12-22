package edu.kcg.m25w7497.common.core.domain.model

/**
 * User login object
 *
 */
class LoginBody {
    /**
     * Username
     */
    var username: String? = null

    /**
     * User password
     */
    var password: String? = null

    /**
     * Captcha code
     */
    var code: String? = null

    /**
     * Unique identifier
     */
    var uuid: String? = ""

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LoginBody) return false

        return username == other.username
    }

    override fun hashCode(): Int {
        return username?.hashCode() ?: 0
    }

    override fun toString(): String {
        return "LoginBody(username=$username, code=$code, uuid=$uuid)"
    }
}
