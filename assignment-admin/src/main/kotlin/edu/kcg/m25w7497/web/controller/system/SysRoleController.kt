package edu.kcg.m25w7497.web.controller.system

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.domain.entity.SysDept
import edu.kcg.m25w7497.common.core.domain.entity.SysRole
import edu.kcg.m25w7497.common.core.page.TableDataInfo
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.SecurityUtils.username
import edu.kcg.m25w7497.common.utils.ServletUtils.request
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.poi.ExcelUtil
import edu.kcg.m25w7497.framework.web.service.SysPermissionService
import edu.kcg.m25w7497.framework.web.service.TokenService
import edu.kcg.m25w7497.system.service.ISysDeptService
import edu.kcg.m25w7497.system.service.ISysRoleService
import edu.kcg.m25w7497.system.service.ISysUserService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

/**
 * Role information
 *
 */
@RestController
@RequestMapping("/system/role")
class SysRoleController : BaseController() {
    @Autowired
    private val roleService: ISysRoleService? = null

    @Autowired
    private val tokenService: TokenService? = null

    @Autowired
    private val permissionService: SysPermissionService? = null

    @Autowired
    private val userService: ISysUserService? = null

    @Autowired
    private val deptService: ISysDeptService? = null

    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @GetMapping("/list")
    fun list(role: SysRole?): TableDataInfo {
        val page = roleService!!.findPage(role)
        return getDataTable(page!!)
    }

    @Log(title = "Role Management", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:role:export')")
    @GetMapping("/export")
    fun export(role: SysRole?): AjaxResult {
        val page = roleService!!.findPage(role)
        val util = ExcelUtil<SysRole?>(SysRole::class.java)
        return util.exportExcel(page!!.getContent(), "Role Data")
    }

    /**
     * Get role details by ID
     */
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    @GetMapping(value = ["/{roleId}"])
    fun getInfo(@PathVariable roleId: Long): AjaxResult {
        return success(roleService!!.selectRoleById(roleId))
    }

    /**
     * Add role
     */
    @PreAuthorize("@ss.hasPermi('system:role:add')")
    @Log(title = "Role Management", businessType = BusinessType.INSERT)
    @PostMapping
    fun add(@Validated @RequestBody role: SysRole): AjaxResult {
        if (UserConstants.NOT_UNIQUE == roleService!!.checkRoleNameUnique(role)) {
            return error("Failed to add role '" + role.roleName + "', role name already exists")
        } else if (UserConstants.NOT_UNIQUE == roleService.checkRoleKeyUnique(role)) {
            return error("Failed to add role '" + role.roleName + "', role permission already exists")
        }
        role.createBy = username
        return toAjax(roleService.insertRole(role))
    }

    /**
     * Edit and save role
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "Role Management", businessType = BusinessType.UPDATE)
    @PutMapping
    fun edit(@Validated @RequestBody role: SysRole): AjaxResult {
        roleService!!.checkRoleAllowed(role)
        if (UserConstants.NOT_UNIQUE == roleService.checkRoleNameUnique(role)) {
            return error("Failed to edit role '" + role.roleName + "', role name already exists")
        } else if (UserConstants.NOT_UNIQUE == roleService.checkRoleKeyUnique(role)) {
            return error("Failed to edit role '" + role.roleName + "', role permission already exists")
        }
        role.updateBy = username

        if (roleService.updateRole(role) > 0) {
            // Update cached user permissions
            val loginUser = tokenService!!.getLoginUser(request)
            if (isNotNull(loginUser!!.user) && !loginUser.user!!.isAdmin) {
                loginUser.permissions = permissionService!!.getMenuPermission(loginUser.user!!)
                loginUser.user = userService!!.selectUserByUserName(loginUser.user!!.userName)
                tokenService.setLoginUser(loginUser)
            }
            return success()
        }
        return error("Failed to edit role '" + role.roleName + "', please contact administrator")
    }

    /**
     * Edit and save data scope
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "Role Management", businessType = BusinessType.UPDATE)
    @PutMapping("/dataScope")
    fun dataScope(@RequestBody role: SysRole): AjaxResult {
        roleService!!.checkRoleAllowed(role)
        return toAjax(roleService.authDataScope(role))
    }

    /**
     * Change status
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "Role Management", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    fun changeStatus(@RequestBody role: SysRole): AjaxResult {
        roleService!!.checkRoleAllowed(role)
        role.updateBy = username
        return toAjax(roleService.updateRoleStatus(role))
    }

    /**
     * Delete role
     */
    @PreAuthorize("@ss.hasPermi('system:role:remove')")
    @Log(title = "Role Management", businessType = BusinessType.DELETE)
    @DeleteMapping("/{roleIds}")
    fun remove(@PathVariable roleIds: Array<Long?>): AjaxResult {
        return toAjax(roleService!!.deleteRoleByIds(roleIds))
    }

    /**
     * Get role selection list
     */
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    @GetMapping("/optionselect")
    fun optionselect(): AjaxResult {
        return success(roleService!!.selectRoleAll())
    }

    /**
     * Get department tree list (role data scope)
     */
    @GetMapping("/deptTree/{roleId}")
    fun deptTree(@PathVariable("roleId") roleId: Long): AjaxResult {
        val depts = deptService!!.selectDeptList(SysDept())
        val ajax = success()
        ajax.put("checkedKeys", deptService.selectDeptListByRoleId(roleId))
        ajax.put("depts", deptService.buildDeptTreeSelect(depts))
        return ajax
    }
}