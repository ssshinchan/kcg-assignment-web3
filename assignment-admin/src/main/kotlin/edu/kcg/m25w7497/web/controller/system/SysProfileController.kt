package edu.kcg.m25w7497.web.controller.system

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.config.AssignmentConfig.Companion.avatarPath
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.domain.entity.SysUser
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.SecurityUtils.encryptPassword
import edu.kcg.m25w7497.common.utils.SecurityUtils.matchesPassword
import edu.kcg.m25w7497.common.utils.ServletUtils.request
import edu.kcg.m25w7497.common.utils.file.FileUploadUtils.upload
import edu.kcg.m25w7497.framework.web.service.TokenService
import edu.kcg.m25w7497.system.service.ISysUserService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.io.IOException

/**
 * Profile information handler
 *
 */
@RestController
@RequestMapping("/system/user/profile")
class SysProfileController : BaseController() {
    @Autowired
    private val userService: ISysUserService? = null

    @Autowired
    private val tokenService: TokenService? = null

    /**
     * Profile information
     */
    @GetMapping
    fun profile(): AjaxResult {
        val loginUser = tokenService!!.getLoginUser(request)
        // Query complete user info including department from database
        val user = userService!!.selectUserByUserName(loginUser!!.getUsername())
        val ajax = success(user)
        ajax.put("roleGroup", userService.selectUserRoleGroup(loginUser.getUsername()))
        ajax.put("postGroup", userService.selectUserPostGroup(loginUser.getUsername()))
        return ajax
    }

    /**
     * Update user profile
     */
    @Log(title = "Profile", businessType = BusinessType.UPDATE)
    @PutMapping
    fun updateProfile(@RequestBody user: SysUser): AjaxResult {
        if (userService!!.updateUserProfile(user) > 0) {
            val loginUser = tokenService!!.getLoginUser(request)
            // Update cached user information
            loginUser!!.user!!.nickName = user.nickName
            loginUser.user!!.phonenumber = user.phonenumber
            loginUser.user!!.email = user.email
            loginUser.user!!.sex = user.sex
            tokenService.setLoginUser(loginUser)
            return success()
        }
        return error("Failed to update profile, please contact administrator")
    }

    /**
     * Reset password
     */
    @Log(title = "Profile", businessType = BusinessType.UPDATE)
    @PutMapping("/updatePwd")
    fun updatePwd(oldPassword: String?, newPassword: String?): AjaxResult {
        val loginUser = tokenService!!.getLoginUser(request)
        val userName = loginUser!!.getUsername()
        val password = loginUser.getPassword()
        if (!matchesPassword(oldPassword, password)) {
            return error("Failed to change password, old password is incorrect")
        }
        if (matchesPassword(newPassword, password)) {
            return error("New password cannot be the same as old password")
        }
        if (userService!!.resetUserPwd(userName, encryptPassword(newPassword)) > 0) {
            // Update cached user password
            loginUser.user!!.password = encryptPassword(newPassword)
            tokenService.setLoginUser(loginUser)
            return success()
        }
        return error("Failed to change password, please contact administrator")
    }

    /**
     * Avatar upload
     */
    @Log(title = "User Avatar", businessType = BusinessType.UPDATE)
    @PostMapping("/avatar")
    @Throws(IOException::class)
    fun avatar(@RequestParam("avatarfile") file: MultipartFile): AjaxResult {
        if (!file.isEmpty()) {
            val loginUser = tokenService!!.getLoginUser(request)
            val avatar = upload(avatarPath, file)
            if (userService!!.updateUserAvatar(loginUser!!.getUsername(), avatar)) {
                val ajax = success()
                ajax.put("imgUrl", avatar)
                // Update cached user avatar
                loginUser.user!!.avatar = avatar
                tokenService.setLoginUser(loginUser)
                return ajax
            }
        }
        return error("Failed to upload image, please contact administrator")
    }
}