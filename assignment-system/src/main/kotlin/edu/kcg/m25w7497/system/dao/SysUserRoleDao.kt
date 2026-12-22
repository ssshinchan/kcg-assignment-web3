package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.system.domain.SysUserRole
import edu.kcg.m25w7497.system.domain.groupkey.SysUserRoleKey
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

/**
 * User and role association table data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysUserRoleDao : JpaRepository<SysUserRole?, SysUserRoleKey?>, JpaSpecificationExecutor<SysUserRole?>,
    SysMenuDaoCustom {
    @Query(value = " select count(1) from sys_user_role where role_id=? ", nativeQuery = true)
    fun countUserRoleByRoleId(roleId: Long?): Int?

    fun deleteByUserId(userId: Long?)

    fun deleteByUserIdIn(userIds: MutableList<Long?>?): Int?

    fun findByUserId(userId: Long?): MutableList<SysUserRole?>?
}
