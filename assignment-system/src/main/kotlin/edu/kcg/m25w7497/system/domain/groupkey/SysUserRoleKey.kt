package edu.kcg.m25w7497.system.domain.groupkey

import java.io.Serializable

/**
 * User and role association sys_user_role composite key
 *
 * @since 1.0  2020-12-11
 */
class SysUserRoleKey : Serializable {
    /**
     * User ID
     */
    var userId: Long? = null

    /**
     * Role ID
     */
    var roleId: Long? = null

    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysUserRoleKey) return false

        return userId == other.userId && roleId == other.roleId
    }

    override fun hashCode(): Int {
        var result = userId?.hashCode() ?: 0
        result = 31 * result + (roleId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysUserRoleKey(userId=$userId, roleId=$roleId)"
    }
}
