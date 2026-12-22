package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.common.core.domain.entity.SysUser
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.*

/**
 * User table data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysUserDao : JpaRepository<SysUser?, Long?>, JpaSpecificationExecutor<SysUser?>, SysUserDaoCustom {
    fun findByUserName(userName: String?): Optional<SysUser>

    fun findByPhonenumber(phonenumber: String?): Optional<SysUser>

    fun findByEmail(email: String?): Optional<SysUser>

    @Modifying
    @Query(value = " update sys_user set avatar = ?1 where user_name = ?2 ", nativeQuery = true)
    fun updateUserAvatar(userName: String?, avatar: String?): Int?

    fun deleteByUserIdIn(userIds: MutableList<Long?>?): Int?
}
