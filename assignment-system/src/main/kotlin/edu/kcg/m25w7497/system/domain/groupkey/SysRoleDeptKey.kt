package edu.kcg.m25w7497.system.domain.groupkey

import java.io.Serializable

/**
 * Role and department table composite key
 *
 * @since 1.0,  2020-12-16
 */
class SysRoleDeptKey : Serializable {
    /**
     * Role ID
     */
    var roleId: Long? = null

    /**
     * Department ID
     */
    var deptId: Long? = null

    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysRoleDeptKey) return false

        return roleId == other.roleId && deptId == other.deptId
    }

    override fun hashCode(): Int {
        var result = roleId?.hashCode() ?: 0
        result = 31 * result + (deptId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysRoleDeptKey(roleId=$roleId, deptId=$deptId)"
    }
}
