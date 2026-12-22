package edu.kcg.m25w7497.system.domain.groupkey

import java.io.Serializable

/**
 * Role and menu association sys_role_menu composite key
 *
 * @since 1.0  2020-12-11
 */
class SysRoleMenuKey : Serializable {
    /**
     * Role ID
     */
    var roleId: Long? = null

    /**
     * Menu ID
     */
    var menuId: Long? = null

    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysRoleMenuKey) return false

        return roleId == other.roleId && menuId == other.menuId
    }

    override fun hashCode(): Int {
        var result = roleId?.hashCode() ?: 0
        result = 31 * result + (menuId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysRoleMenuKey(roleId=$roleId, menuId=$menuId)"
    }
}
