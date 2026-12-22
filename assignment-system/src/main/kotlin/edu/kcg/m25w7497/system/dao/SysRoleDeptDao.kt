package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.system.domain.SysRoleDept
import edu.kcg.m25w7497.system.domain.groupkey.SysRoleDeptKey
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * Role and department association table data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysRoleDeptDao : JpaRepository<SysRoleDept?, SysRoleDeptKey?> {
    fun findByRoleId(roleId: Long?): MutableList<SysRoleDept?>?

    fun deleteByRoleId(roleId: Long?)

    fun deleteByRoleIdIn(roleId: MutableList<Long?>?)
}
