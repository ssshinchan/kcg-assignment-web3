package edu.kcg.m25w7497.framework.web.service

import edu.kcg.m25w7497.common.utils.ServletUtils.request
import edu.kcg.m25w7497.common.utils.StringUtils.isEmpty
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.common.utils.StringUtils.trim
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.util.CollectionUtils

/**
 * Assignment custom permission implementation, ss from SpringSecurity initials
 *
 */
@Service("ss")
class PermissionService {
    @Autowired
    private val tokenService: TokenService? = null

    /**
     * Verify if user has certain permission
     *
     * @param permission Permission string
     * @return Whether user has certain permission
     */
    fun hasPermi(permission: String?): Boolean {
        if (isEmpty(permission)) {
            return false
        }
        val loginUser = tokenService!!.getLoginUser(request)
        if (isNull(loginUser) || CollectionUtils.isEmpty(loginUser!!.permissions)) {
            return false
        }
        return hasPermissions(loginUser.permissions!!, permission)
    }

    /**
     * Verify if user does not have certain permission, opposite logic to hasPermi
     *
     * @param permission Permission string
     * @return Whether user does not have certain permission
     */
    fun lacksPermi(permission: String?): Boolean {
        return hasPermi(permission) != true
    }

    /**
     * Verify if user has any of the following permissions
     *
     * @param permissions Permission list separated by PERMISSION_NAMES_DELIMETER
     * @return Whether user has any of the following permissions
     */
    fun hasAnyPermi(permissions: String): Boolean {
        if (isEmpty(permissions)) {
            return false
        }
        val loginUser = tokenService!!.getLoginUser(request)
        if (isNull(loginUser) || CollectionUtils.isEmpty(loginUser!!.permissions)) {
            return false
        }
        val authorities: MutableSet<String?> = loginUser.permissions!!
        for (permission in permissions.split(PERMISSION_DELIMETER.toRegex()).dropLastWhile { it.isEmpty() }
            .toTypedArray()) {
            if (permission != null && hasPermissions(authorities, permission)) {
                return true
            }
        }
        return false
    }

    /**
     * Determine if user has certain role
     *
     * @param role Role string
     * @return Whether user has certain role
     */
    fun hasRole(role: String?): Boolean {
        if (isEmpty(role)) {
            return false
        }
        val loginUser = tokenService!!.getLoginUser(request)
        if (isNull(loginUser) || CollectionUtils.isEmpty(loginUser!!.user!!.roles)) {
            return false
        }
        for (sysRole in loginUser.user!!.roles!!) {
            val roleKey = sysRole!!.roleKey
            if (SUPER_ADMIN == roleKey || roleKey == trim(role)) {
                return true
            }
        }
        return false
    }

    /**
     * Verify if user does not have certain role, opposite logic to isRole
     *
     * @param role Role name
     * @return Whether user does not have certain role
     */
    fun lacksRole(role: String?): Boolean {
        return hasRole(role) != true
    }

    /**
     * Verify if user has any of the following roles
     *
     * @param roles Role list separated by ROLE_NAMES_DELIMETER
     * @return Whether user has any of the following roles
     */
    fun hasAnyRoles(roles: String): Boolean {
        if (isEmpty(roles)) {
            return false
        }
        val loginUser = tokenService!!.getLoginUser(request)
        if (isNull(loginUser) || CollectionUtils.isEmpty(loginUser!!.user!!.roles)) {
            return false
        }
        for (role in roles.split(ROLE_DELIMETER.toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()) {
            if (hasRole(role)) {
                return true
            }
        }
        return false
    }

    /**
     * Determine if permission is contained
     *
     * @param permissions Permission list
     * @param permission Permission string
     * @return Whether user has certain permission
     */
    private fun hasPermissions(permissions: MutableSet<String?>, permission: String?): Boolean {
        return permissions.contains(ALL_PERMISSION) || permissions.contains(trim(permission))
    }

    companion object {
        /**
         * All permission identifier
         */
        private const val ALL_PERMISSION = "*:*:*"

        /**
         * Administrator role permission identifier
         */
        private const val SUPER_ADMIN = "admin"

        private const val ROLE_DELIMETER = ","

        private const val PERMISSION_DELIMETER = ","
    }
}
