package edu.kcg.m25w7497.common.core.domain.entity

import com.fasterxml.jackson.annotation.JsonFormat
import edu.kcg.m25w7497.common.annotation.Excel
import edu.kcg.m25w7497.common.annotation.Excel.ColumnType
import edu.kcg.m25w7497.common.core.domain.BaseEntity
import java.util.*
import javax.persistence.*
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

/**
 * Role table sys_role
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_role")
class SysRole : BaseEntity {
    /**
     * Role ID
     */
    @Excel(name = "Role ID", cellType = ColumnType.NUMERIC)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    var roleId: Long? = null

    /**
     * Role name
     */
    @get:Size(min = 0, max = 30, message = "Role name length cannot exceed 30 characters")
    @get:NotBlank(message = "Role name cannot be empty")
    @Excel(name = "Role Name")
    @Column(name = "role_name")
    var roleName: String? = null

    /**
     * Role permission
     */
    @get:Size(min = 0, max = 100, message = "Permission string length cannot exceed 100 characters")
    @get:NotBlank(message = "Permission string cannot be empty")
    @Excel(name = "Role Permission")
    @Column(name = "role_key")
    var roleKey: String? = null

    /**
     * Role sort
     */
    @get:NotBlank(message = "Display order cannot be empty")
    @Excel(name = "Role Sort")
    @Column(name = "role_sort")
    var roleSort: String? = null

    /**
     * Data scope (1: All data permission; 2: Custom data permission; 3: Department data permission; 4: Department and below data permission)
     */
    @Excel(
        name = "Data Scope",
        readConverterExp = "1=All data permission,2=Custom data permission,3=Department data permission,4=Department and below data permission"
    )
    @Column(name = "data_scope")
    var dataScope: String? = null

    /**
     * Menu tree selection item association display (0: Parent-child not associated, 1: Parent-child associated)
     */
    @Column(name = "menu_check_strictly")
    var isMenuCheckStrictly: Boolean = false

    /**
     * Department tree selection item association display (0: Parent-child not associated, 1: Parent-child associated)
     */
    @Column(name = "dept_check_strictly")
    var isDeptCheckStrictly: Boolean = false

    /**
     * Role status (0 normal, 1 disabled)
     */
    @Excel(name = "Role Status", readConverterExp = "0=Normal,1=Disabled")
    @Column(name = "status")
    var status: String? = null

    /**
     * Delete flag (0 exists, 2 deleted)
     */
    @Column(name = "del_flag")
    var delFlag: String? = null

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
     * User has this role flag, default false
     */
    @Transient
    var isFlag: Boolean = false

    /**
     * Menu group
     */
    @Transient
    var menuIds: Array<Long>? = null

    /**
     * Department group (data permission)
     */
    @Transient
    var deptIds: Array<Long>? = null

    constructor()

    constructor(roleId: Long?) {
        this.roleId = roleId
    }

    val isAdmin: Boolean
        get() = isAdmin(this.roleId)

    override fun toString(): String {
        return "SysRole{" +
                "roleId=" + roleId +
                ", roleName='" + roleName + '\'' +
                ", roleKey='" + roleKey + '\'' +
                ", roleSort='" + roleSort + '\'' +
                ", dataScope='" + dataScope + '\'' +
                ", menuCheckStrictly=" + this.isMenuCheckStrictly +
                ", deptCheckStrictly=" + this.isDeptCheckStrictly +
                ", status='" + status + '\'' +
                ", delFlag='" + delFlag + '\'' +
                ", createBy='" + createBy + '\'' +
                ", createTime=" + createTime +
                ", updateBy='" + updateBy + '\'' +
                ", updateTime=" + updateTime +
                ", remark='" + remark + '\'' +
                ", flag=" + this.isFlag +
                ", menuIds=" + menuIds.contentToString() +
                ", deptIds=" + deptIds.contentToString() +
                '}'
    }

    companion object {
        private const val serialVersionUID = 1L

        fun isAdmin(roleId: Long?): Boolean {
            return roleId != null && 1L == roleId
        }
    }
}
