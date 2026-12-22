package edu.kcg.m25w7497.system.domain

import edu.kcg.m25w7497.system.domain.groupkey.SysUserRoleKey
import java.io.Serializable
import javax.persistence.*

/**
 * User and role association sys_user_role
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_user_role")
@IdClass(SysUserRoleKey::class)
class SysUserRole : Serializable {
    /**
     * User ID
     */
    @Id
    @Column(name = "user_id")
    var userId: Long? = null

    /**
     * Role ID
     */
    @Id
    @Column(name = "role_id")
    var roleId: Long? = null

    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysUserRole) return false

        return userId == other.userId && roleId == other.roleId
    }

    override fun hashCode(): Int {
        var result = userId?.hashCode() ?: 0
        result = 31 * result + (roleId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysUserRole(userId=$userId, roleId=$roleId)"
    }
}
