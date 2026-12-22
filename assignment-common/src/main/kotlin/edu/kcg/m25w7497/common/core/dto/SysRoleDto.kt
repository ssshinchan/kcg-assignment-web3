package edu.kcg.m25w7497.common.core.dto

import edu.kcg.m25w7497.common.core.domain.BaseEntity
import java.math.BigInteger
import java.util.*

/**
 * Role table sys_role
 *
 * @since 1.0  2020-12-11
 */
class SysRoleDto : BaseEntity() {
    /**
     * Role ID
     */
    var roleId: BigInteger? = null

    /**
     * Role name
     */
    var roleName: String? = null

    /**
     * Role permission
     */
    var roleKey: String? = null

    /**
     * Role sort
     */
    var roleSort: Int? = null

    /**
     * Data scope (1: All data permission; 2: Custom data permission; 3: Department data permission; 4: Department and below data permission)
     */
    var dataScope: Char? = null

    /**
     * Menu tree selection item association display (0: Parent-child not associated, 1: Parent-child associated)
     */
    var menuCheckStrictly: Boolean = false

    /**
     * Department tree selection item association display (0: Parent-child not associated, 1: Parent-child associated)
     */
    var deptCheckStrictly: Boolean = false

    /**
     * Role status (0 normal, 1 disabled)
     */
    var status: Char? = null

    /**
     * Delete flag (0 exists, 2 deleted)
     */
    var delFlag: Char? = null

    /**
     * Created by
     */
    var createBy: String? = null

    /**
     * Created time
     */
    var createTime: Date? = null

    /**
     * Updated by
     */
    var updateBy: String? = null

    /**
     * Updated time
     */
    var updateTime: Date? = null

    /**
     * Remark
     */
    var remark: String? = null


    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysRoleDto) return false
        if (!super.equals(other)) return false

        return roleId == other.roleId
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + (roleId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysRoleDto(roleId=$roleId, roleName=$roleName, roleKey=$roleKey, status=$status)"
    }
}
