package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.system.domain.SysRoleMenu
import edu.kcg.m25w7497.system.domain.groupkey.SysRoleMenuKey
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

/**
 * Role and menu association table data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysRoleMenuDao : JpaRepository<SysRoleMenu?, SysRoleMenuKey?>, JpaSpecificationExecutor<SysRoleMenu?>,
    SysMenuDaoCustom {
    @Query(value = " select count(1) from sys_role_menu where menu_id = ?1   ", nativeQuery = true)
    fun checkMenuExistRole(menuId: Long?): Int?

    fun deleteByRoleId(roleId: Long?)

    fun deleteByRoleIdIn(roleId: MutableList<Long?>?)

    fun findByRoleId(roleId: Long?): MutableList<SysRoleMenu?>?
}
