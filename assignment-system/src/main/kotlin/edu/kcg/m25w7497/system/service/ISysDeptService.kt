package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.common.core.domain.TreeSelect
import edu.kcg.m25w7497.common.core.domain.entity.SysDept

/**
 * Department management service layer
 *
 */
interface ISysDeptService {
    /**
     * Query department management data
     *
     * @param dept Department information
     * @return Department information collection
     */
    fun selectDeptList(dept: SysDept?): MutableList<SysDept?>?

    /**
     * Build tree structure needed by frontend
     *
     * @param depts Department list
     * @return Tree structure list
     */
    fun buildDeptTree(depts: MutableList<SysDept?>?): MutableList<SysDept?>?

    /**
     * Build dropdown tree structure needed by frontend
     *
     * @param depts Department list
     * @return Dropdown tree structure list
     */
    fun buildDeptTreeSelect(depts: MutableList<SysDept?>?): MutableList<TreeSelect?>?

    /**
     * Query department tree information by role ID
     *
     * @param roleId Role ID
     * @return Selected department list
     */
    fun selectDeptListByRoleId(roleId: Long?): MutableList<Long?>?

    /**
     * Query information by department ID
     *
     * @param deptId Department ID
     * @return Department information
     */
    fun selectDeptById(deptId: Long?): SysDept?

    /**
     * Query all child departments by ID (normal status)
     *
     * @param deptId Department ID
     * @return Number of child departments
     */
    fun selectNormalChildrenDeptById(deptId: Long?): Int

    /**
     * Check if department child nodes exist
     *
     * @param deptId Department ID
     * @return Result
     */
    fun hasChildByDeptId(deptId: Long?): Boolean

    /**
     * Check if users exist in department
     *
     * @param deptId Department ID
     * @return Result true exists false not exists
     */
    fun checkDeptExistUser(deptId: Long?): Boolean

    /**
     * Verify if department name is unique
     *
     * @param dept Department information
     * @return Result
     */
    fun checkDeptNameUnique(dept: SysDept?): String?

    /**
     * Add and save department information
     *
     * @param dept Department information
     * @return Result
     */
    fun insertDept(dept: SysDept?): Int

    /**
     * Update and save department information
     *
     * @param dept Department information
     * @return Result
     */
    fun updateDept(dept: SysDept?): Int

    /**
     * Delete department management information
     *
     * @param deptId Department ID
     * @return Result
     */
    fun deleteDeptById(deptId: Long?): Int
}
