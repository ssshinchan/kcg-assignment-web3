package edu.kcg.m25w7497.web.controller.system

import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.domain.model.LoginBody
import edu.kcg.m25w7497.common.utils.ServletUtils.request
import edu.kcg.m25w7497.framework.web.service.SysLoginService
import edu.kcg.m25w7497.framework.web.service.SysPermissionService
import edu.kcg.m25w7497.framework.web.service.TokenService
import edu.kcg.m25w7497.system.service.ISysMenuService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

/**
 * Login authentication
 *
 */
@RestController
class SysLoginController {
    @Autowired
    private val loginService: SysLoginService? = null

    @Autowired
    private val menuService: ISysMenuService? = null

    @Autowired
    private val permissionService: SysPermissionService? = null

    @Autowired
    private val tokenService: TokenService? = null

    /**
     * Login method
     *
     * @param loginBody Login information
     * @return Result
     */
    @PostMapping("/login")
    fun login(@RequestBody loginBody: LoginBody): AjaxResult {
        val ajax = success()
        // Generate token
        val token = loginService!!.login(
            loginBody.username, loginBody.password, loginBody.code,
            loginBody.uuid
        )
        ajax.put(Constants.TOKEN, token)
        return ajax
    }

    @get:GetMapping("getInfo")
    val info: AjaxResult
        /**
         * Get user information
         *
         * @return User information
         */
        get() {
            val loginUser = tokenService!!.getLoginUser(request)
            val user = loginUser!!.user
            // Role set
            val roles = permissionService!!.getRolePermission(user!!)
            // Permission set
            val permissions = permissionService.getMenuPermission(user)
            val ajax = success()
            ajax.put("user", user)
            ajax.put("roles", roles)
            ajax.put("permissions", permissions)
            return ajax
        }

    @get:GetMapping("getRouters")
    val routers: AjaxResult
        /**
         * Get router information
         *
         * @return Router information
         */
        get() {
            val loginUser = tokenService!!.getLoginUser(request)
            // User information
            val user = loginUser!!.user
            val menus = menuService!!.selectMenuTreeByUserId(user!!.userId)
            val routerVos = menuService.buildMenus(menus)
            return success(routerVos)
        }
}
