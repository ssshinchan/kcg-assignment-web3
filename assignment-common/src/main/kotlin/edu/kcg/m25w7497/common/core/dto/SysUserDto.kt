package edu.kcg.m25w7497.common.core.dto

import java.math.BigInteger
import java.util.*

/**
 * User object sys_user
 *
 * @since 1.0  2020-12-11
 */
class SysUserDto {
    var userId: BigInteger? = null

    var deptId: BigInteger? = null

    var nickName: String? = null

    var userName: String? = null

    var email: String? = null

    var avatar: String? = null

    var phonenumber: String? = null

    var password: String? = null

    var sex: Char? = null

    var status: Char? = null

    var delFlag: Char? = null

    var loginIp: String? = null

    var loginDate: Date? = null

    var createBy: String? = null

    var createTime: Date? = null

    var updateTime: Date? = null

    var updateBy: String? = null

    var remark: String? = null

    var deptName: String? = null

    var leader: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysUserDto) return false

        return userId == other.userId
    }

    override fun hashCode(): Int {
        return userId?.hashCode() ?: 0
    }

    override fun toString(): String {
        return "SysUserDto(userId=$userId, userName=$userName, nickName=$nickName, deptId=$deptId)"
    }
}
