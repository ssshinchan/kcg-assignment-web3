package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.common.core.domain.TreeSelect
import edu.kcg.m25w7497.common.core.domain.entity.SysMenu
import edu.kcg.m25w7497.system.dto.RouterVo

/**
 * Menu service layer
 *
 */
interface ISysMenuService {
    /**
     * Query system menu list by user
     *
     * @param userId User ID
     * @return Menu list
     */
    fun selectMenuList(userId: Long?): MutableList<SysMenu?>?

    /**
     * Query system menu list by user
     *
     * @param menu   Menu information
     * @param userId User ID
     * @return Menu list
     */
    fun selectMenuList(menu: SysMenu?, userId: Long?): MutableList<SysMenu?>?

    /**
     * Query permissions by user ID
     *
     * @param userId User ID
     * @return Permission list
     */
    fun selectMenuPermsByUserId(userId: Long?): MutableSet<String?>?

    /**
     * Query menu tree information by user ID
     *
     * @param userId User ID
     * @return Menu list
     */
    fun selectMenuTreeByUserId(userId: Long?): MutableList<SysMenu?>?

    /**
     * Query menu tree information by role ID
     *
     * @param roleId Role ID
     * @return Selected menu list
     */
    fun selectMenuListByRoleId(roleId: Long?): MutableList<Long?>?

    /**
     * Build menus needed for frontend routing
     *
     * @param menus Menu list
     * @return Router list
     */
    fun buildMenus(menus: MutableList<SysMenu?>?): MutableList<RouterVo?>?

    /**
     * Build tree structure needed by frontend
     *
     * @param menus Menu list
     * @return Tree structure list
     */
    fun buildMenuTree(menus: MutableList<SysMenu?>?): MutableList<SysMenu?>?

    /**
     * Build dropdown tree structure needed by frontend
     *
     * @param menus Menu list
     * @return Dropdown tree structure list
     */
    fun buildMenuTreeSelect(menus: MutableList<SysMenu?>?): MutableList<TreeSelect?>?

    /**
     * Query information by menu ID
     *
     * @param menuId Menu ID
     * @return Menu information
     */
    fun selectMenuById(menuId: Long?): SysMenu?

    /**
     * Check if menu child nodes exist
     *
     * @param menuId Menu ID
     * @return Result true exists false not exists
     */
    fun hasChildByMenuId(menuId: Long?): Boolean

    /**
     * Check if roles exist for menu
     *
     * @param menuId Menu ID
     * @return Result true exists false not exists
     */
    fun checkMenuExistRole(menuId: Long?): Boolean

    /**
     * Add and save menu information
     *
     * @param menu Menu information
     * @return Result
     */
    fun insertMenu(menu: SysMenu?): Int

    /**
     * Update and save menu information
     *
     * @param menu Menu information
     * @return Result
     */
    fun updateMenu(menu: SysMenu?): Int

    /**
     * Delete menu management information
     *
     * @param menuId Menu ID
     * @return Result
     */
    fun deleteMenuById(menuId: Long?): Int

    /**
     * Verify if menu name is unique
     *
     * @param menu Menu information
     * @return Result
     */
    fun checkMenuNameUnique(menu: SysMenu?): String?
}
