package edu.kcg.m25w7497.system.dto


/**
 * Current online session
 *
 * @since 1.0  2020-12-11
 */
class SysUserOnline {
    /**
     * Session number
     */
    var tokenId: String? = null

    /**
     * Department name
     */
    var deptName: String? = null

    /**
     * User name
     */
    var userName: String? = null

    /**
     * Login IP address
     */
    var ipaddr: String? = null

    /**
     * Login location
     */
    var loginLocation: String? = null

    /**
     * Browser type
     */
    var browser: String? = null

    /**
     * Operating system
     */
    var os: String? = null

    /**
     * Login time
     */
    var loginTime: Long? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysUserOnline) return false

        return tokenId == other.tokenId
    }

    override fun hashCode(): Int {
        return tokenId?.hashCode() ?: 0
    }

    override fun toString(): String {
        return "SysUserOnline(tokenId=$tokenId, userName=$userName, deptName=$deptName)"
    }
}
