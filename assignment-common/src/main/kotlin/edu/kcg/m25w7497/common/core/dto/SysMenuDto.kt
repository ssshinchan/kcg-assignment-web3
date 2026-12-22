package edu.kcg.m25w7497.common.core.dto

import java.math.BigInteger
import java.util.*

/**
 * Menu permission table sys_menu
 *
 * @since 1.0  2020-12-11
 */
class SysMenuDto {
    /**
     * Menu ID
     */
    var menuId: BigInteger? = null

    /**
     * Menu name
     */
    var menuName: String? = null


    /**
     * Parent menu ID
     */
    var parentId: BigInteger? = null

    /**
     * Display order
     */
    var orderNum: Int? = null

    /**
     * Route address
     */
    var path: String? = null

    /**
     * Component path
     */
    var component: String? = null

    /**
     * Is external link (0 yes, 1 no)
     */
    var isFrame: Int? = null

    /**
     * Is cache (0 cache, 1 no cache)
     */
    var isCache: Int? = null

    /**
     * Type (M directory, C menu, F button)
     */
    var menuType: Char? = null

    /**
     * Visible status (0 show, 1 hide)
     */
    var visible: Char? = null

    /**
     * Menu status (0 show, 1 hide)
     */
    var status: Char? = null

    /**
     * Permission string
     */
    var perms: String? = null

    /**
     * Menu icon
     */
    var icon: String? = null

    /**
     * Created by
     */
    var createBy: String? = null

    /**
     * Created time
     */
    var createTime: Date? = null

    /**
     * Updated by
     */
    var updateBy: String? = null

    /**
     * Updated time
     */
    var updateTime: Date? = null

    /**
     * Remark
     */
    var remark: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysMenuDto) return false

        return menuId == other.menuId
    }

    override fun hashCode(): Int {
        return menuId?.hashCode() ?: 0
    }

    override fun toString(): String {
        return "SysMenuDto(menuId=$menuId, menuName=$menuName, parentId=$parentId, path=$path)"
    }
}
