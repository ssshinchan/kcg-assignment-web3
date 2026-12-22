package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.common.core.domain.entity.SysMenu
import edu.kcg.m25w7497.common.core.domain.entity.SysRole
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable


/**
 * Menu table data layer
 *
 * @since 1.0  2020-12-11
 */
interface SysMenuDaoCustom {
    fun findMenuListByUserId(menu: SysMenu?): MutableList<SysMenu?>?

    fun findMenuPermsByUserId(userId: Long?): MutableList<String?>?

    fun findMenuListByRoleId(roleId: Long?, menuCheckStrictly: Boolean): MutableList<Long?>?

    fun findMixPage(req: SysRole?, pageable: Pageable?): Page<SysRole?>?

    fun findRolePermissionByUserId(userId: Long?): MutableList<SysRole?>?

    fun findMenuTreeAll(): MutableList<SysMenu?>?

    fun findMenuTreeByUserId(userId: Long?): MutableList<SysMenu?>?
}
