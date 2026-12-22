package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.common.core.domain.entity.SysDept

/**
 * Department management data layer
 *
 * @since 1.0  2020-12-11
 */
interface SysDeptDaoCustom {
    /**
     * @param roleId
     * @param deptCheckStrictly Whether department tree selection items are associated display (0: parent-child not associated display 1: parent-child associated display)
     * @return
     */
    fun findDeptListByRoleId(roleId: Long?, deptCheckStrictly: Boolean): MutableList<Long?>?

    fun findDeptList(req: SysDept?): MutableList<SysDept?>?
}
