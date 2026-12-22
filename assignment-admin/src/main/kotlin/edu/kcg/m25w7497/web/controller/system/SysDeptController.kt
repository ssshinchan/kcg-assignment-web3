package edu.kcg.m25w7497.web.controller.system

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.domain.entity.SysDept
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.SecurityUtils.username
import edu.kcg.m25w7497.system.service.ISysDeptService
import org.apache.commons.lang3.ArrayUtils
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

/**
 * Department information
 *
 */
@RestController
@RequestMapping("/system/dept")
class SysDeptController : BaseController() {
    @Autowired
    private val deptService: ISysDeptService? = null

    /**
     * Get department list
     */
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping("/list")
    fun list(dept: SysDept?): AjaxResult {
        val depts = deptService!!.selectDeptList(dept)
        return success(depts)
    }

    /**
     * Query department list (exclude nodes)
     */
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping("/list/exclude/{deptId}")
    fun excludeChild(@PathVariable(value = "deptId", required = false) deptId: Long?): AjaxResult {
        val depts = deptService!!.selectDeptList(SysDept())
        val it = depts!!.iterator()
        while (it.hasNext()) {
            val d: SysDept? = it.next() as SysDept
            if (d!!.deptId == deptId
                || ArrayUtils.contains(d.ancestors!!.split(",".toRegex()).dropLastWhile { it.isEmpty() }
                    .toTypedArray(), deptId.toString() + "")
            ) {
                it.remove()
            }
        }
        return success(depts)
    }

    /**
     * Get department details by ID
     */
    @PreAuthorize("@ss.hasPermi('system:dept:query')")
    @GetMapping(value = ["/{deptId}"])
    fun getInfo(@PathVariable deptId: Long): AjaxResult {
        return success(deptService!!.selectDeptById(deptId))
    }

    /**
     * Get department dropdown tree list
     */
    @GetMapping("/treeselect")
    fun treeselect(dept: SysDept?): AjaxResult {
        val depts = deptService!!.selectDeptList(dept)
        return success(deptService.buildDeptTreeSelect(depts))
    }

    /**
     * Load department tree list for role
     */
    @GetMapping(value = ["/roleDeptTreeselect/{roleId}"])
    fun roleDeptTreeselect(@PathVariable("roleId") roleId: Long): AjaxResult {
        val depts = deptService!!.selectDeptList(SysDept())
        val ajax = success()
        ajax.put("checkedKeys", deptService.selectDeptListByRoleId(roleId))
        ajax.put("depts", deptService.buildDeptTreeSelect(depts))
        return ajax
    }

    /**
     * Add department
     */
    @PreAuthorize("@ss.hasPermi('system:dept:add')")
    @Log(title = "Department Management", businessType = BusinessType.INSERT)
    @PostMapping
    fun add(@Validated @RequestBody dept: SysDept): AjaxResult {
        if (UserConstants.NOT_UNIQUE == deptService!!.checkDeptNameUnique(dept)) {
            return error("Failed to add department '" + dept.deptName + "', department name already exists")
        }
        dept.createBy = username
        return toAjax(deptService.insertDept(dept))
    }

    /**
     * Edit department
     */
    @PreAuthorize("@ss.hasPermi('system:dept:edit')")
    @Log(title = "Department Management", businessType = BusinessType.UPDATE)
    @PutMapping
    fun edit(@Validated @RequestBody dept: SysDept): AjaxResult {
        if (UserConstants.NOT_UNIQUE == deptService!!.checkDeptNameUnique(dept)) {
            return error("Failed to edit department '" + dept.deptName + "', department name already exists")
        } else if (dept.parentId == dept.deptId) {
            return error("Failed to edit department '" + dept.deptName + "', parent department cannot be itself")
        } else if (UserConstants.DEPT_DISABLE == dept.status
            && deptService.selectNormalChildrenDeptById(dept.deptId) > 0
        ) {
            return error("This department contains active child departments!")
        }
        dept.updateBy = username
        return toAjax(deptService.updateDept(dept))
    }

    /**
     * Delete department
     */
    @PreAuthorize("@ss.hasPermi('system:dept:remove')")
    @Log(title = "Department Management", businessType = BusinessType.DELETE)
    @DeleteMapping("/{deptId}")
    fun remove(@PathVariable deptId: Long): AjaxResult {
        if (deptService!!.hasChildByDeptId(deptId)) {
            return error("Child departments exist, deletion not allowed")
        }
        if (deptService.checkDeptExistUser(deptId)) {
            return error("Department has users, deletion not allowed")
        }
        return toAjax(deptService.deleteDeptById(deptId))
    }
}
