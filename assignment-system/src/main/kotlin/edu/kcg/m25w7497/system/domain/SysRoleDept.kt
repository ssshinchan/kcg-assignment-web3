package edu.kcg.m25w7497.system.domain

import edu.kcg.m25w7497.system.domain.groupkey.SysRoleDeptKey
import java.io.Serializable
import javax.persistence.*

/**
 * Role and department association sys_role_dept
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_role_dept")
@IdClass(SysRoleDeptKey::class)
class SysRoleDept : Serializable {
    /**
     * Role ID
     */
    @Id
    @Column(name = "role_id")
    var roleId: Long? = null

    /**
     * Department ID
     */
    @Id
    @Column(name = "dept_id")
    var deptId: Long? = null

    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysRoleDept) return false

        return roleId == other.roleId && deptId == other.deptId
    }

    override fun hashCode(): Int {
        var result = roleId?.hashCode() ?: 0
        result = 31 * result + (deptId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysRoleDept(roleId=$roleId, deptId=$deptId)"
    }
}
