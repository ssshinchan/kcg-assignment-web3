package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.common.core.domain.entity.SysUser
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

/**
 * User table data layer
 *
 * @since 1.0  2020-12-11
 */
interface SysUserDaoCustom {
    fun findMixPage(user: SysUser?, pageable: Pageable?): Page<SysUser?>?
}
