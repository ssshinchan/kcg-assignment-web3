package edu.kcg.m25w7497.framework.web.service

import edu.kcg.m25w7497.common.core.domain.entity.SysUser
import edu.kcg.m25w7497.system.service.ISysMenuService
import edu.kcg.m25w7497.system.service.ISysRoleService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

/**
 * User permission handling
 *
 */
@Component
class SysPermissionService {
    @Autowired
    private val roleService: ISysRoleService? = null

    @Autowired
    private val menuService: ISysMenuService? = null

    /**
     * Get role data permission
     *
     * @param user User information
     * @return Role permission information
     */
    fun getRolePermission(user: SysUser): MutableSet<String?> {
        val roles: MutableSet<String?> = HashSet<String?>()
        // Administrator has all permissions
        if (user.isAdmin) {
            roles.add("admin")
        } else {
            roles.addAll(roleService!!.selectRolePermissionByUserId(user.userId)!!)
        }
        return roles
    }

    /**
     * Get menu data permission
     *
     * @param user User information
     * @return Menu permission information
     */
    fun getMenuPermission(user: SysUser): MutableSet<String?> {
        val perms: MutableSet<String?> = HashSet<String?>()
        // Administrator has all permissions
        if (user.isAdmin) {
            perms.add("*:*:*")
        } else {
            perms.addAll(menuService!!.selectMenuPermsByUserId(user.userId)!!)
        }
        return perms
    }
}
