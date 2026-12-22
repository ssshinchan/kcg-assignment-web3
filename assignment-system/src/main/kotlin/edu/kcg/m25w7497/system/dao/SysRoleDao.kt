package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.common.core.domain.entity.SysRole
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

/**
 * Role table data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysRoleDao : JpaRepository<SysRole?, Long?>, JpaSpecificationExecutor<SysRole?>, SysMenuDaoCustom {
    fun findByRoleId(roleId: Long?): SysRole?

    @Query(
        value = (" select r.role_id    " +
                " from sys_role r  " +
                " left join sys_user_role ur on ur.role_id = r.role_id   " +
                " left join sys_user u on u.user_id = ur.user_id  " +
                " where u.user_id = ? "), nativeQuery = true
    )
    fun findRoleListByUserId(userId: Long?): MutableList<Long>

    fun findByRoleName(roleName: String?): MutableList<SysRole?>?

    fun findByRoleKey(roleKey: String?): MutableList<SysRole?>?

    fun deleteByRoleId(roleId: Long?)

    fun deleteByRoleIdIn(roleId: MutableList<Long?>?)

    @Query(
        "select distinct r from SysRole r " +
        "where r.roleId in (" +
        "  select ur.roleId from SysUserRole ur " +
        "  join SysUser u on u.userId = ur.userId " +
        "  where u.userName = ?1" +
        ") and r.delFlag = '0'"
    )
    fun findRolesByUserName(userName: String?): MutableList<SysRole>

    fun findByRoleIdIn(roleIds: MutableList<Long?>?): MutableList<SysRole?>?
}
