package edu.kcg.m25w7497.common.core.domain.model

import com.fasterxml.jackson.annotation.JsonIgnore
import edu.kcg.m25w7497.common.core.domain.entity.SysUser
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

/**
 * Login user identity permission
 *
 */
class LoginUser : UserDetails {
    /**
     * User unique identifier
     */
    var token: String? = null

    /**
     * Login time
     */
    var loginTime: Long? = null

    /**
     * Expiration time
     */
    var expireTime: Long? = null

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
     * Permission list
     */
    var permissions: MutableSet<String?>? = null

    /**
     * User information
     */
    var user: SysUser? = null

    constructor()

    constructor(user: SysUser?, permissions: MutableSet<String?>?) {
        this.user = user
        this.permissions = permissions
    }

    @JsonIgnore
    override fun getPassword(): String? {
        return user!!.password
    }

    override fun getUsername(): String? {
        return user!!.userName
    }

    /**
     * Account is not expired, expired cannot verify
     */
    @JsonIgnore
    override fun isAccountNonExpired(): Boolean {
        return true
    }

    /**
     * Specify whether user is unlocked, locked user cannot authenticate
     *
     * @return
     */
    @JsonIgnore
    override fun isAccountNonLocked(): Boolean {
        return true
    }

    /**
     * Indicates whether user credentials (password) have expired, expired credentials prevent authentication
     *
     * @return
     */
    @JsonIgnore
    override fun isCredentialsNonExpired(): Boolean {
        return true
    }

    /**
     * Is available, disabled user cannot authenticate
     *
     * @return
     */
    @JsonIgnore
    override fun isEnabled(): Boolean {
        return true
    }

    override fun getAuthorities(): MutableCollection<out GrantedAuthority?>? {
        return null
    }

    companion object {
        private const val serialVersionUID = 1L
    }
}
