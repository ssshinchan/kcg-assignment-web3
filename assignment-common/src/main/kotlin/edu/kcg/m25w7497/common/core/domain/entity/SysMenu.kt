package edu.kcg.m25w7497.common.core.domain.entity

import com.fasterxml.jackson.annotation.JsonFormat
import edu.kcg.m25w7497.common.core.domain.BaseEntity
import java.util.*
import javax.persistence.*
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

/**
 * Menu permission table sys_menu
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_menu")
class SysMenu : BaseEntity() {
    /**
     * Menu ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "menu_id")
    var menuId: Long? = null

    /**
     * Menu name
     */
    @NotBlank(message = "Menu name cannot be empty")
    @Size(min = 0, max = 50, message = "Menu name length cannot exceed 50 characters")
    @Column(name = "menu_name")
    var menuName: String? = null

    /**
     * Parent menu name
     */
    @Transient
    var parentName: String? = null

    /**
     * Parent menu ID
     */
    @Column(name = "parent_id")
    var parentId: Long? = null

    /**
     * Display order
     */
    @NotNull(message = "Display order cannot be empty")
    @Column(name = "order_num")
    var orderNum: Int? = null

    /**
     * Route address
     */
    @Size(min = 0, max = 200, message = "Route address cannot exceed 200 characters")
    @Column(name = "path")
    var path: String? = null

    /**
     * Component path
     */
    @Size(min = 0, max = 200, message = "Component path cannot exceed 255 characters")
    @Column(name = "component")
    var component: String? = null

    /**
     * Is external link (0 yes, 1 no)
     */
    @Column(name = "is_frame")
    var isFrame: Int? = null

    /**
     * Is cache (0 cache, 1 no cache)
     */
    @Column(name = "is_cache")
    var isCache: Int? = null

    /**
     * Type (M directory, C menu, F button)
     */
    @NotBlank(message = "Menu type cannot be empty")
    @Column(name = "menu_type")
    var menuType: String? = null

    /**
     * Visible status (0 show, 1 hide)
     */
    @Column(name = "visible")
    var visible: String? = null

    /**
     * Menu status (0 show, 1 hide)
     */
    @Column(name = "status")
    var status: String? = null

    /**
     * Permission string
     */
    @Size(min = 0, max = 100, message = "Permission identifier length cannot exceed 100 characters")
    @Column(name = "perms")
    var perms: String? = null

    /**
     * Menu icon
     */
    @Column(name = "icon")
    var icon: String? = null

    /**
     * Created by
     */
    @Column(name = "create_by")
    var createBy: String? = null

    /**
     * Created time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "create_time")
    var createTime: Date? = null

    /**
     * Updated by
     */
    @Column(name = "update_by")
    var updateBy: String? = null

    /**
     * Updated time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "update_time")
    var updateTime: Date? = null

    /**
     * Remark
     */
    @Column(name = "remark")
    var remark: String? = null

    /**
     * Child menus
     */
    @Transient
    var children: MutableList<SysMenu> = mutableListOf()

    companion object {
        private const val serialVersionUID = 1L
    }
}
