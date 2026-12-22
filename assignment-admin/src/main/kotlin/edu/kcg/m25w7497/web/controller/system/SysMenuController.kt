package edu.kcg.m25w7497.web.controller.system

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.domain.entity.SysMenu
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.SecurityUtils.username
import edu.kcg.m25w7497.common.utils.ServletUtils.request
import edu.kcg.m25w7497.framework.web.service.TokenService
import edu.kcg.m25w7497.system.service.ISysMenuService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import java.lang.String
import kotlin.Long
import kotlin.arrayOf

/**
 * Menu information
 *
 */
@RestController
@RequestMapping("/system/menu")
class SysMenuController : BaseController() {
    @Autowired
    private val menuService: ISysMenuService? = null

    @Autowired
    private val tokenService: TokenService? = null

    /**
     * Get menu list
     */
    @PreAuthorize("@ss.hasPermi('system:menu:list')")
    @GetMapping("/list")
    fun list(menu: SysMenu?): AjaxResult {
        val loginUser = tokenService!!.getLoginUser(request)
        val userId = loginUser!!.user!!.userId
        val menus = menuService!!.selectMenuList(menu, userId)
        return success(menus)
    }

    /**
     * Get menu details by ID
     */
    @PreAuthorize("@ss.hasPermi('system:menu:query')")
    @GetMapping(value = ["/{menuId}"])
    fun getInfo(@PathVariable menuId: Long): AjaxResult {
        return success(menuService!!.selectMenuById(menuId))
    }

    /**
     * Get menu dropdown tree list
     */
    @GetMapping("/treeselect")
    fun treeselect(menu: SysMenu?): AjaxResult {
        val loginUser = tokenService!!.getLoginUser(request)
        val userId = loginUser!!.user!!.userId
        val menus = menuService!!.selectMenuList(menu, userId)
        return success(menuService.buildMenuTreeSelect(menus))
    }

    /**
     * Load menu tree list for role
     */
    @GetMapping(value = ["/roleMenuTreeselect/{roleId}"])
    fun roleMenuTreeselect(@PathVariable("roleId") roleId: Long): AjaxResult {
        val loginUser = tokenService!!.getLoginUser(request)
        val menus = menuService!!.selectMenuList(loginUser!!.user!!.userId)
        val ajax = success()
        ajax.put("checkedKeys", menuService.selectMenuListByRoleId(roleId))
        ajax.put("menus", menuService.buildMenuTreeSelect(menus))
        return ajax
    }

    /**
     * Add menu
     */
    @PreAuthorize("@ss.hasPermi('system:menu:add')")
    @Log(title = "Menu Management", businessType = BusinessType.INSERT)
    @PostMapping
    fun add(@Validated @RequestBody menu: SysMenu): AjaxResult {
        if (UserConstants.NOT_UNIQUE == menuService!!.checkMenuNameUnique(menu)) {
            return error("Failed to add menu '" + menu.menuName + "', menu name already exists")
        } else if (UserConstants.YES_FRAME == menu.isFrame.toString()
            && !(menu.path!!.startsWith(Constants.HTTP) || menu.path!!.startsWith(Constants.HTTPS))
        ) {
            return error("Failed to add menu '" + menu.menuName + "', URL must start with http(s)://")
        }
        menu.createBy = username
        return toAjax(menuService.insertMenu(menu))
    }

    /**
     * Edit menu
     */
    @PreAuthorize("@ss.hasPermi('system:menu:edit')")
    @Log(title = "Menu Management", businessType = BusinessType.UPDATE)
    @PutMapping
    fun edit(@Validated @RequestBody menu: SysMenu): AjaxResult {
        if (UserConstants.NOT_UNIQUE == menuService!!.checkMenuNameUnique(menu)) {
            return error("Failed to edit menu '" + menu.menuName + "', menu name already exists")
        } else if (UserConstants.YES_FRAME == menu.isFrame.toString()
            && !(menu.path!!.startsWith(Constants.HTTP) || menu.path!!.startsWith(Constants.HTTPS))
        ) {
            return error("Failed to edit menu '" + menu.menuName + "', URL must start with http(s)://")
        } else if (menu.menuId == menu.parentId) {
            return error("Failed to edit menu '" + menu.menuName + "', parent menu cannot be itself")
        }
        menu.updateBy = username
        return toAjax(menuService.updateMenu(menu))
    }

    /**
     * Delete menu
     */
    @PreAuthorize("@ss.hasPermi('system:menu:remove')")
    @Log(title = "Menu Management", businessType = BusinessType.DELETE)
    @DeleteMapping("/{menuId}")
    fun remove(@PathVariable("menuId") menuId: Long): AjaxResult {
        if (menuService!!.hasChildByMenuId(menuId)) {
            return error("Child menus exist, deletion not allowed")
        }
        if (menuService.checkMenuExistRole(menuId)) {
            return error("Menu already assigned, deletion not allowed")
        }
        return toAjax(menuService.deleteMenuById(menuId))
    }
}