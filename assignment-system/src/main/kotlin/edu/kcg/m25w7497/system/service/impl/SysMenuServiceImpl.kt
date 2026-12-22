package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.domain.TreeSelect
import edu.kcg.m25w7497.common.core.domain.entity.SysMenu
import edu.kcg.m25w7497.common.core.domain.entity.SysUser
import edu.kcg.m25w7497.common.utils.SecurityUtils
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.isEmpty
import edu.kcg.m25w7497.common.utils.StringUtils.isNotEmpty
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode
import edu.kcg.m25w7497.system.dao.SysMenuDao
import edu.kcg.m25w7497.system.dao.SysRoleDao
import edu.kcg.m25w7497.system.dao.SysRoleMenuDao
import edu.kcg.m25w7497.system.dto.MetaVo
import edu.kcg.m25w7497.system.dto.RouterVo
import edu.kcg.m25w7497.system.service.ISysMenuService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*
import java.util.stream.Collectors
import javax.persistence.criteria.CriteriaBuilder
import javax.persistence.criteria.CriteriaQuery
import javax.persistence.criteria.Predicate
import javax.persistence.criteria.Root

/**
 * Menu service layer processing
 *
 * @since 1.0  2020-12-12
 */
@Transactional(readOnly = true)
@Service
class SysMenuServiceImpl : ISysMenuService {
    @Autowired
    private val menuDao: SysMenuDao? = null

    @Autowired
    private val roleDao: SysRoleDao? = null

    @Autowired
    private val roleMenuDao: SysRoleMenuDao? = null

    /**
     * Query system menu list by user
     *
     * @param userId User ID
     * @return Menu list
     */
    override fun selectMenuList(userId: Long?): MutableList<SysMenu?>? {
        return selectMenuList(SysMenu(), userId)
    }

    /**
     * Query system menu list
     *
     * @param menu Menu information
     * @return Menu list
     */
    override fun selectMenuList(menu: SysMenu?, userId: Long?): MutableList<SysMenu?>? {
        val menuList: MutableList<SysMenu?>?
        // Administrator displays all menu information
        if (SysUser.isAdmin(userId)) {
            val example: Specification<SysMenu?> = object : Specification<SysMenu?> {
                private val serialVersionUID = 1L

                override fun toPredicate(
                    root: Root<SysMenu?>,
                    query: CriteriaQuery<*>,
                    cb: CriteriaBuilder
                ): Predicate? {
                    val list: MutableList<Predicate?> = ArrayList<Predicate?>()
                    if (StringUtils.isNoneBlank(menu!!.menuName)) {
                        val pre = cb.like(
                            root.get<Any?>("menuName").`as`<String?>(String::class.java),
                            "%" + menu.menuName + "%"
                        )
                        list.add(pre)
                    }
                    if (StringUtils.isNoneBlank(menu.visible)) {
                        val pre = cb.equal(root.get<Any?>("visible").`as`<String?>(String::class.java), menu.visible)
                        list.add(pre)
                    }
                    if (StringUtils.isNoneBlank(menu.status)) {
                        val pre = cb.like(root.get<Any?>("status").`as`<String?>(String::class.java), menu.status)
                        list.add(pre)
                    }
                    if (list.isEmpty()) {
                        return null
                    }
                    return cb.and(*list.toTypedArray<Predicate?>())
                }
            }
            menuList = menuDao!!.findAll(example)
        } else {
            menu!!.params!!.put("userId", userId)
            menuList = menuDao!!.findMenuListByUserId(menu)
        }
        return menuList
    }

    /**
     * Query permissions by user ID
     *
     * @param userId User ID
     * @return Permission list
     */
    override fun selectMenuPermsByUserId(userId: Long?): MutableSet<String?>? {
        val perms: MutableList<String?>? = menuDao!!.findMenuPermsByUserId(userId)
        val permsSet: MutableSet<String?> = HashSet<String?>()
        if (perms != null) {
            for (perm in perms) {
                if (isNotEmpty(perm)) {
                    permsSet.addAll(
                        Arrays.asList<String?>(
                        *perm!!.trim { it <= ' ' }.split(",".toRegex())
                        .dropLastWhile { it.isEmpty() }.toTypedArray()
                    )
                    )
                }
            }
        }
        return permsSet
    }

    /**
     * Query menus by user ID
     *
     * @param userId User name
     * @return Menu list
     */
    override fun selectMenuTreeByUserId(userId: Long?): MutableList<SysMenu?>? {
        val menus: MutableList<SysMenu?>?
        if (SecurityUtils.isAdmin(userId)) {
            menus = menuDao!!.findMenuTreeAll()
        } else {
            menus = menuDao!!.findMenuTreeByUserId(userId)
        }
        return getChildPerms(menus, 0)
    }

    /**
     * Query menu tree information by role ID
     *
     * @param roleId Role ID
     * @return Selected menu list
     */
    override fun selectMenuListByRoleId(roleId: Long?): MutableList<Long?>? {
        val role = roleDao!!.findByRoleId(roleId)
        val ids = menuDao!!.findMenuListByRoleId(roleId, role!!.isMenuCheckStrictly)
        return ids
    }

    /**
     * Build menus needed for frontend routing
     *
     * @param menus Menu list
     * @return Router list
     */
    override fun buildMenus(menus: MutableList<SysMenu?>?): MutableList<RouterVo?>? {
        if (menus == null) return mutableListOf()
        val routers: MutableList<RouterVo?> = LinkedList<RouterVo?>()
        for (menu in menus) {
            if (menu == null) continue
            val router = RouterVo()
            router.hidden = "1" == menu.visible
            router.name = getRouteName(menu)
            router.path = getRouterPath(menu)
            router.component = getComponent(menu)
            router.meta = MetaVo(menu.menuName, menu.icon, "1" == menu.isCache?.toString())
            val cMenus: MutableList<SysMenu>? = menu.children
            if (!cMenus.isNullOrEmpty() && UserConstants.TYPE_DIR == menu.menuType) {
                router.alwaysShow = true
                router.redirect = "noRedirect"
                router.children = buildMenus(cMenus?.map { it }?.toMutableList())
            } else if (isMeunFrame(menu)) {
                val childrenList: MutableList<RouterVo?> = ArrayList<RouterVo?>()
                val children = RouterVo()
                children.path = menu.path
                children.component = menu.component
                children.name = (menu.path ?: "").replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                children.meta = MetaVo(menu.menuName, menu.icon, "1" == menu.isCache?.toString())
                childrenList.add(children)
                router.children = childrenList
            }
            routers.add(router)
        }
        return routers
    }

    /**
     * Build tree structure needed by frontend
     *
     * @param menus Menu list
     * @return Tree structure list
     */
    override fun buildMenuTree(menus: MutableList<SysMenu?>?): MutableList<SysMenu?>? {
        if (menus == null) return mutableListOf()
        var returnList: MutableList<SysMenu?> = ArrayList<SysMenu?>()
        val tempList: MutableList<Long?> = ArrayList<Long?>()
        for (menu in menus) {
            tempList.add(menu?.menuId)
        }
        val iterator = menus.iterator()
        while (iterator.hasNext()) {
            val menu: SysMenu? = iterator.next()
            // If it is a top-level node, traverse all child nodes of the parent node
            if (menu != null && !tempList.contains(menu.parentId)) {
                recursionFn(menus, menu)
                returnList.add(menu)
            }
        }
        if (returnList.isEmpty()) {
            returnList = menus
        }
        return returnList
    }

    /**
     * Build dropdown tree structure needed by frontend
     *
     * @param menus Menu list
     * @return Dropdown tree structure list
     */
    override fun buildMenuTreeSelect(menus: MutableList<SysMenu?>?): MutableList<TreeSelect?>? {
        val menuTrees: MutableList<SysMenu?>? = buildMenuTree(menus)
        return menuTrees?.stream()?.map<TreeSelect?> { menu: SysMenu? -> TreeSelect(menu!!) }
            ?.collect(Collectors.toList())
    }

    /**
     * Query information by menu ID
     *
     * @param menuId Menu ID
     * @return Menu information
     */
    override fun selectMenuById(menuId: Long?): SysMenu? {
        return menuDao!!.findById(menuId).orElse(SysMenu())
    }

    /**
     * Check if menu child nodes exist
     *
     * @param menuId Menu ID
     * @return Result
     */
    override fun hasChildByMenuId(menuId: Long?): Boolean {
        val result: Int = menuDao!!.hasChildByMenuId(menuId)!!
        return if (result > 0) true else false
    }

    /**
     * Query menu usage count
     *
     * @param menuId Menu ID
     * @return Result
     */
    override fun checkMenuExistRole(menuId: Long?): Boolean {
        val result: Int = roleMenuDao!!.checkMenuExistRole(menuId)!!
        return if (result > 0) true else false
    }

    /**
     * Add and save menu information
     *
     * @param menu Menu information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun insertMenu(menu: SysMenu?): Int {
        menuDao!!.save<SysMenu?>(menu)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update and save menu information
     *
     * @param menu Menu information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun updateMenu(menu: SysMenu?): Int {
        menuDao!!.save<SysMenu?>(menu)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Delete menu management information
     *
     * @param menuId Menu ID
     * @return Result
     */
    @Transactional(readOnly = false, rollbackFor = [Exception::class])
    override fun deleteMenuById(menuId: Long?): Int {
        menuDao!!.deleteById(menuId)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Verify if menu name is unique
     *
     * @param menu Menu information
     * @return Result
     */
    override fun checkMenuNameUnique(menu: SysMenu?): String? {
        if (menu == null) return UserConstants.UNIQUE
        val menuId = if (isNull(menu.menuId)) -1L else menu.menuId
        val sysMenus = menuDao!!.findByMenuNameAndParentId(menu.menuName, menu.parentId)
        if (!sysMenus!!.isEmpty() && sysMenus[0]!!.menuId != menuId) {
            return UserConstants.NOT_UNIQUE
        }
        return UserConstants.UNIQUE
    }

    /**
     * Get router name
     *
     * @param menu Menu information
     * @return Router name
     */
    fun getRouteName(menu: SysMenu): String? {
        var routerName: String? = menu.path?.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        // Non-external link and first-level directory (type is directory)
        if (isMeunFrame(menu)) {
            routerName = StringUtils.EMPTY
        }
        return routerName
    }

    /**
     * Get router path
     *
     * @param menu Menu information
     * @return Router path
     */
    fun getRouterPath(menu: SysMenu): String? {
        var routerPath = menu.path
        // Non-external link and first-level directory (type is directory)
        if (0 == menu.parentId!!.toInt() && UserConstants.TYPE_DIR == menu.menuType
            && UserConstants.NO_FRAME == menu.isFrame?.toString()
        ) {
            routerPath = "/" + menu.path
        } else if (isMeunFrame(menu)) {
            routerPath = "/"
        }
        return routerPath
    }

    /**
     * Get component information
     *
     * @param menu Menu information
     * @return Component information
     */
    fun getComponent(menu: SysMenu): String? {
        var component: String? = UserConstants.LAYOUT
        if (isNotEmpty(menu.component) && !isMeunFrame(menu)) {
            component = menu.component
        } else if (isEmpty(menu.component) && isParentView(menu)) {
            component = UserConstants.PARENT_VIEW
        }
        return component
    }

    /**
     * Whether it is menu internal redirect
     *
     * @param menu Menu information
     * @return Result
     */
    fun isMeunFrame(menu: SysMenu): Boolean {
        return menu.parentId!!.toInt() == 0 && UserConstants.TYPE_MENU == menu.menuType
                && menu.isFrame?.toString() == UserConstants.NO_FRAME
    }

    /**
     * Whether it is parent_view component
     *
     * @param menu Menu information
     * @return Result
     */
    fun isParentView(menu: SysMenu): Boolean {
        return menu.parentId!!.toInt() != 0 && UserConstants.TYPE_DIR == menu.menuType
    }

    /**
     * Get all child nodes by parent node ID
     *
     * @param list     Category table
     * @param parentId Passed parent node ID
     * @return String
     */
    fun getChildPerms(list: MutableList<SysMenu?>?, parentId: Int): MutableList<SysMenu?> {
        val returnList: MutableList<SysMenu?> = ArrayList<SysMenu?>()
        if (list == null) return returnList
        val iterator = list.iterator()
        while (iterator.hasNext()) {
            val t: SysMenu? = iterator.next()
            // 1. According to passed parent node ID, traverse all child nodes
            if (t != null && t.parentId == parentId.toLong()) {
                recursionFn(list, t)
                returnList.add(t)
            }
        }
        return returnList
    }

    /**
     * Recursive list
     *
     * @param list
     * @param t
     */
    private fun recursionFn(list: MutableList<SysMenu?>, t: SysMenu) {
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
    private fun getChildList(list: MutableList<SysMenu?>, t: SysMenu): MutableList<SysMenu> {
        val tlist: MutableList<SysMenu> = ArrayList<SysMenu>()
        val it = list.iterator()
        while (it.hasNext()) {
            val n: SysMenu? = it.next()
            if (n != null && n.parentId == t.menuId) {
                tlist.add(n)
            }
        }
        return tlist
    }

    /**
     * Determine if there are child nodes
     */
    private fun hasChild(list: MutableList<SysMenu?>, t: SysMenu): Boolean {
        return if (getChildList(list, t).size > 0) true else false
    }

    companion object {
        const val PREMISSION_STRING: String = "perms[\"{0}\"]"
    }
}
