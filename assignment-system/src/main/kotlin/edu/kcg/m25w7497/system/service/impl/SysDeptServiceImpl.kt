package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.common.annotation.DataScope
import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.domain.TreeSelect
import edu.kcg.m25w7497.common.core.domain.entity.SysDept
import edu.kcg.m25w7497.common.exception.CustomException
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode
import edu.kcg.m25w7497.common.utils.code.CommonBizCode
import edu.kcg.m25w7497.system.dao.SysDeptDao
import edu.kcg.m25w7497.system.dao.SysRoleDao
import edu.kcg.m25w7497.system.service.ISysDeptService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*
import java.util.stream.Collectors

/**
 * Department management service implementation
 *
 * @since 1.0  2020-12-11
 */
@Transactional(readOnly = true)
@Service
class SysDeptServiceImpl : ISysDeptService {
    @Autowired
    private val sysDeptDao: SysDeptDao? = null

    @Autowired
    private val sysRoleDao: SysRoleDao? = null

    /**
     * Query department management data
     *
     * @param req Department information
     * @return Department information collection
     */
    @DataScope(deptAlias = "d")
    override fun selectDeptList(req: SysDept?): MutableList<SysDept?>? {
        val sysDepts = sysDeptDao!!.findDeptList(req)
        return sysDepts
    }

    /**
     * Build tree structure needed by frontend
     *
     * @param depts Department list
     * @return Tree structure list
     */
    override fun buildDeptTree(depts: MutableList<SysDept?>?): MutableList<SysDept?>? {
        if (depts == null) return mutableListOf()
        var returnList: MutableList<SysDept?> = ArrayList<SysDept?>()
        val tempList: MutableList<Long?> = ArrayList<Long?>()
        for (dept in depts) {
            tempList.add(dept?.deptId)
        }
        val iterator = depts.iterator()
        while (iterator.hasNext()) {
            val dept = iterator.next()
            // If it is a top-level node, traverse all child nodes of the parent node
            if (dept != null && !tempList.contains(dept.parentId)) {
                recursionFn(depts, dept)
                returnList.add(dept)
            }
        }
        if (returnList.isEmpty()) {
            returnList = depts
        }
        return returnList
    }

    /**
     * Build dropdown tree structure needed by frontend
     *
     * @param depts Department list
     * @return Dropdown tree structure list
     */
    override fun buildDeptTreeSelect(depts: MutableList<SysDept?>?): MutableList<TreeSelect?>? {
        val deptTrees: MutableList<SysDept?>? = buildDeptTree(depts)
        return deptTrees?.stream()?.map<TreeSelect?> { dept: SysDept? -> TreeSelect(dept!!) }
            ?.collect(Collectors.toList())
    }

    /**
     * Query department tree information by role ID
     *
     * @param roleId Role ID
     * @return Selected department list
     */
    override fun selectDeptListByRoleId(roleId: Long?): MutableList<Long?>? {
        val role = sysRoleDao!!.findByRoleId(roleId)
        val ret = sysDeptDao!!.findDeptListByRoleId(roleId, role!!.isDeptCheckStrictly)
        return ret
    }

    /**
     * Query information by department ID
     *
     * @param deptId Department ID
     * @return Department information
     */
    override fun selectDeptById(deptId: Long?): SysDept? {
        val sysDept: SysDept = sysDeptDao!!.findById(deptId).orElse(SysDept())!!
        return sysDept
    }

    /**
     * Query all child departments by ID (normal status)
     *
     * @param deptId Department ID
     * @return Number of child departments
     */
    override fun selectNormalChildrenDeptById(deptId: Long?): Int {
        val count: Int = sysDeptDao!!.findNormalChildrenDeptById(deptId)!!
        return count
    }

    /**
     * Check if child nodes exist
     *
     * @param deptId Department ID
     * @return Result
     */
    override fun hasChildByDeptId(deptId: Long?): Boolean {
        val result: Int = sysDeptDao!!.hasChildByDeptId(deptId)!!
        return if (result > 0) true else false
    }

    /**
     * Check if users exist in department
     *
     * @param deptId Department ID
     * @return Result true exists false not exists
     */
    override fun checkDeptExistUser(deptId: Long?): Boolean {
        val result: Int = sysDeptDao!!.checkDeptExistUser(deptId)!!
        return if (result > 0) true else false
    }

    /**
     * Verify if department name is unique
     *
     * @param dept Department information
     * @return Result
     */
    override fun checkDeptNameUnique(dept: SysDept?): String? {
        if (dept == null) return UserConstants.UNIQUE
        val deptId = if (isNull(dept.deptId)) -1L else dept.deptId
        val sysDepts = sysDeptDao!!.findByParentIdAndDeptName(dept.parentId, dept.deptName)
        if (!sysDepts!!.isEmpty() && sysDepts[0]!!.deptId != deptId) {
            return UserConstants.NOT_UNIQUE
        }
        return UserConstants.UNIQUE
    }

    /**
     * Add and save department information
     *
     * @param dept Department information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun insertDept(dept: SysDept?): Int {
        if (dept == null) return BusinessBizCode.OPTION_ERROR.code
        val info: SysDept = sysDeptDao!!.findById(dept.parentId).orElse(SysDept())!!
        // If parent node is not in normal status, adding child nodes is not allowed
        if (UserConstants.DEPT_NORMAL != info.status) {
            throw CustomException("Department is disabled, adding is not allowed")
        }
        dept.ancestors = info.ancestors + "," + dept.parentId
        dept.delFlag = CommonBizCode.DelFlag.NO.getCode()
        dept.createTime = Date()
        sysDeptDao.save<SysDept?>(dept)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update and save department information
     *
     * @param dept Department information
     * @return Result
     */
    @Transactional(readOnly = false, rollbackFor = [Exception::class])
    override fun updateDept(dept: SysDept?): Int {
        if (dept == null) return BusinessBizCode.OPTION_ERROR.code
        val newParentDept: SysDept = sysDeptDao!!.findById(dept.parentId).orElse(SysDept())!!
        val oldDept: SysDept = sysDeptDao.findById(dept.deptId).orElse(SysDept())!!
        if (isNotNull(newParentDept) && isNotNull(oldDept)) {
            val newAncestors = newParentDept.ancestors + "," + newParentDept.deptId
            val oldAncestors = oldDept.ancestors
            dept.ancestors = newAncestors
            updateDeptChildren(dept.deptId, newAncestors, oldAncestors)
        }
        sysDeptDao.save<SysDept?>(dept)
        if (UserConstants.DEPT_NORMAL == dept.status) {
            // If the department is enabled, enable all parent departments
            updateParentDeptStatus(dept)
        }
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update the parent department status
     *
     * @param dept Current department
     */
    private fun updateParentDeptStatus(dept: SysDept) {
        var dept = dept
        val updateBy = dept.updateBy
        dept = sysDeptDao!!.findById(dept.deptId).orElse(SysDept())!!
        dept.updateBy = updateBy
        sysDeptDao.save<SysDept?>(dept)
    }

    /**
     * Update child element relationships
     *
     * @param deptId       Modified department ID
     * @param newAncestors New parent ID collection
     * @param oldAncestors Old parent ID collection
     */
    @Transactional(readOnly = false, rollbackFor = [Exception::class])
    fun updateDeptChildren(deptId: Long?, newAncestors: String, oldAncestors: String?) {
        val children = sysDeptDao!!.findChildrenDeptById(deptId)
        for (child in children) {
            child.ancestors = child.ancestors!!.replace(oldAncestors!!, newAncestors)
        }
        if (children.size > 0) {
            sysDeptDao.saveAll<SysDept?>(children)
        }
    }

    /**
     * Delete department management information
     *
     * @param deptId Department ID
     * @return Result
     */
    @Transactional(readOnly = false, rollbackFor = [Exception::class])
    override fun deleteDeptById(deptId: Long?): Int {
        sysDeptDao!!.deleteById(deptId)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Recursive list
     */
    private fun recursionFn(list: MutableList<SysDept?>, t: SysDept) {
        // Get child node list
        val childList = getChildList(list, t)
        t.children = childList
        for (tChild in childList) {
            if (hasChild(list, tChild)) {
                recursionFn(list, tChild)
            }
        }
    }

    /**
     * Get child node list
     */
    private fun getChildList(list: MutableList<SysDept?>, t: SysDept): MutableList<SysDept> {
        val tlist: MutableList<SysDept> = ArrayList<SysDept>()
        val it = list.iterator()
        while (it.hasNext()) {
            val n = it.next()
            if (n != null && isNotNull(n.parentId) && n.parentId == t.deptId) {
                tlist.add(n)
            }
        }
        return tlist
    }

    /**
     * Determine if there are child nodes
     */
    private fun hasChild(list: MutableList<SysDept?>, t: SysDept): Boolean {
        return if (getChildList(list, t).size > 0) true else false
    }
}
