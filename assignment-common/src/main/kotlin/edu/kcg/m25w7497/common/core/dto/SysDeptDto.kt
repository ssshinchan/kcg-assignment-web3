package edu.kcg.m25w7497.common.core.dto

import java.math.BigInteger
import java.util.*

/**
 * Department table sys_dept
 *
 * @since 1.0  2020-12-11
 */
class SysDeptDto {
    /**
     * Department ID
     */
    var deptId: BigInteger? = null

    /**
     * Parent department ID
     */
    var parentId: BigInteger? = null

    /**
     * Ancestor list
     */
    var ancestors: String? = null

    /**
     * Department name
     */
    var deptName: String? = null

    /**
     * Display order
     */
    var orderNum: Int? = null

    /**
     * Leader
     */
    var leader: String? = null

    /**
     * Phone number
     */
    var phone: String? = null

    /**
     * Email
     */
    var email: String? = null

    /**
     * Department status: 0 normal, 1 disabled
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

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysDeptDto) return false

        return deptId == other.deptId
    }

    override fun hashCode(): Int {
        return deptId?.hashCode() ?: 0
    }

    override fun toString(): String {
        return "SysDeptDto(deptId=$deptId, parentId=$parentId, deptName=$deptName, status=$status)"
    }
}
