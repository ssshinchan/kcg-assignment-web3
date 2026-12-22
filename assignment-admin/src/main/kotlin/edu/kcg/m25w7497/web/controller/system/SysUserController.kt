package edu.kcg.m25w7497.web.controller.system

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.domain.entity.SysDept
import edu.kcg.m25w7497.common.core.domain.entity.SysRole
import edu.kcg.m25w7497.common.core.domain.entity.SysUser
import edu.kcg.m25w7497.common.core.domain.entity.SysUser.Companion.isAdmin
import edu.kcg.m25w7497.common.core.page.TableDataInfo
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.SecurityUtils.encryptPassword
import edu.kcg.m25w7497.common.utils.SecurityUtils.username
import edu.kcg.m25w7497.common.utils.ServletUtils.request
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.poi.ExcelUtil
import edu.kcg.m25w7497.framework.web.service.TokenService
import edu.kcg.m25w7497.system.service.ISysDeptService
import edu.kcg.m25w7497.system.service.ISysPostService
import edu.kcg.m25w7497.system.service.ISysRoleService
import edu.kcg.m25w7497.system.service.ISysUserService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.util.stream.Collectors

/**
 * User information
 *
 */
@RestController
@RequestMapping("/system/user")
class SysUserController : BaseController() {
    @Autowired
    private val userService: ISysUserService? = null

    @Autowired
    private val roleService: ISysRoleService? = null

    @Autowired
    private val postService: ISysPostService? = null

    @Autowired
    private val deptService: ISysDeptService? = null

    @Autowired
    private val tokenService: TokenService? = null

    /**
     * Get department tree list
     */
    @GetMapping("/deptTree")
    fun deptTree(dept: SysDept?): AjaxResult {
        val depts = deptService!!.selectDeptList(dept)
        return success(deptService.buildDeptTreeSelect(depts))
    }

    /**
     * Get user list
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/list")
    fun list(user: SysUser?): TableDataInfo {
        val page = userService!!.selectUserList(user)
        return getDataTable(page!!)
    }

    @Log(title = "User Management", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:user:export')")
    @GetMapping("/export")
    fun export(user: SysUser?): AjaxResult {
        val page = userService!!.selectUserList(user)
        val util = ExcelUtil<SysUser?>(SysUser::class.java)
        return util.exportExcel(page!!.getContent(), "User Data")
    }

    @Log(title = "User Management", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasPermi('system:user:import')")
    @PostMapping("/importData")
    @Throws(Exception::class)
    fun importData(file: MultipartFile, updateSupport: Boolean): AjaxResult {
        val util = ExcelUtil<SysUser?>(SysUser::class.java)
        val userList = util.importExcel(file.getInputStream())
        val loginUser = tokenService!!.getLoginUser(request)
        val operName = loginUser!!.getUsername()
        val message = userService!!.importUser(userList, updateSupport, operName)
        return AjaxResult.success(message)
    }

    @GetMapping("/importTemplate")
    fun importTemplate(): AjaxResult {
        val util = ExcelUtil<SysUser?>(SysUser::class.java)
        return util.importTemplateExcel("User Data")
    }

    /**
     * Get user details by ID
     */
    @PreAuthorize("@ss.hasPermi('system:user:query')")
    @GetMapping(value = ["/", "/{userId}"])
    fun getInfo(@PathVariable(value = "userId", required = false) userId: Long?): AjaxResult {
        val ajax = success()
        val roles = roleService!!.selectRoleAll()
        ajax.put(
            "roles",
            if (isAdmin(userId)) roles else roles!!.stream().filter { r: SysRole? -> !r!!.isAdmin }
                .collect(Collectors.toList()))
        ajax.put("posts", postService!!.selectPostAll())
        if (isNotNull(userId)) {
            ajax.put(AjaxResult.MsgCode.DATA_TAG.code, userService!!.selectUserById(userId))
            ajax.put("postIds", postService.selectPostListByUserId(userId))
            ajax.put("roleIds", roleService.selectRoleListByUserId(userId))
        }
        return ajax
    }

    /**
     * Add user
     */
    @PreAuthorize("@ss.hasPermi('system:user:add')")
    @Log(title = "User Management", businessType = BusinessType.INSERT)
    @PostMapping
    fun add(@Validated @RequestBody user: SysUser): AjaxResult {
        if (UserConstants.NOT_UNIQUE == userService!!.checkUserNameUnique(user.userName)) {
            return error("Failed to add user '" + user.userName + "', username already exists")
        } else if (UserConstants.NOT_UNIQUE == userService.checkPhoneUnique(user)) {
            return error("Failed to add user '" + user.userName + "', phone number already exists")
        } else if (UserConstants.NOT_UNIQUE == userService.checkEmailUnique(user)) {
            return error("Failed to add user '" + user.userName + "', email already exists")
        }
        user.createBy = username
        user.password = encryptPassword(user.password)
        return toAjax(userService.insertUser(user))
    }

    /**
     * Edit user
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @Log(title = "User Management", businessType = BusinessType.UPDATE)
    @PutMapping
    fun edit(@Validated @RequestBody user: SysUser): AjaxResult {
        userService!!.checkUserAllowed(user)
        if (UserConstants.NOT_UNIQUE == userService.checkPhoneUnique(user)) {
            return error("Failed to edit user '" + user.userName + "', phone number already exists")
        } else if (UserConstants.NOT_UNIQUE == userService.checkEmailUnique(user)) {
            return error("Failed to edit user '" + user.userName + "', email already exists")
        }
        user.updateBy = username
        return toAjax(userService.updateUser(user))
    }

    /**
     * Delete user
     */
    @PreAuthorize("@ss.hasPermi('system:user:remove')")
    @Log(title = "User Management", businessType = BusinessType.DELETE)
    @DeleteMapping("/{userIds}")
    fun remove(@PathVariable userIds: Array<Long?>): AjaxResult {
        return toAjax(userService!!.deleteUserByIds(userIds))
    }

    /**
     * Reset password
     */
    @PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
    @Log(title = "User Management", businessType = BusinessType.UPDATE)
    @PutMapping("/resetPwd")
    fun resetPwd(@RequestBody user: SysUser): AjaxResult {
        userService!!.checkUserAllowed(user)
        user.password = encryptPassword(user.password)
        user.updateBy = username
        return toAjax(userService.resetPwd(user))
    }

    /**
     * Change status
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @Log(title = "User Management", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    fun changeStatus(@RequestBody user: SysUser): AjaxResult {
        userService!!.checkUserAllowed(user)
        user.updateBy = username
        val flag = userService.updateUserStatus(user)
        return toAjax(flag)
    }
}
