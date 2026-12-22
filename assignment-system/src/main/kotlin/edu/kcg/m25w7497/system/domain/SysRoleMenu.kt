package edu.kcg.m25w7497.system.domain

import edu.kcg.m25w7497.system.domain.groupkey.SysRoleMenuKey
import java.io.Serializable
import javax.persistence.*

/**
 * Role and menu association sys_role_menu
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_role_menu")
@IdClass(SysRoleMenuKey::class)
class SysRoleMenu : Serializable {
    /**
     * Role ID
     */
    @Id
    @Column(name = "role_id")
    var roleId: Long? = null

    /**
     * Menu ID
     */
    @Id
    @Column(name = "menu_id")
    var menuId: Long? = null

    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysRoleMenu) return false

        return roleId == other.roleId && menuId == other.menuId
    }

    override fun hashCode(): Int {
        var result = roleId?.hashCode() ?: 0
        result = 31 * result + (menuId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysRoleMenu(roleId=$roleId, menuId=$menuId)"
    }
}
