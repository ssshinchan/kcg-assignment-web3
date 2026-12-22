package edu.kcg.m25w7497.common.core.domain.entity

import com.fasterxml.jackson.annotation.JsonFormat
import edu.kcg.m25w7497.common.core.domain.BaseEntity
import java.util.*
import javax.persistence.*
import javax.validation.constraints.Email
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

/**
 * Department table sys_dept
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_dept")
class SysDept : BaseEntity() {
    /**
     * Department ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dept_id")
    var deptId: Long? = null

    /**
     * Parent department ID
     */
    @Column(name = "parent_id")
    var parentId: Long? = null

    /**
     * Ancestor list
     */
    @Column(name = "ancestors")
    var ancestors: String? = null

    /**
     * Department name
     */
    @NotBlank(message = "Department name cannot be empty")
    @Size(min = 0, max = 30, message = "Department name length cannot exceed 30 characters")
    @Column(name = "dept_name")
    var deptName: String? = null

    /**
     * Display order
     */
    @NotNull(message = "Display order cannot be empty")
    @Column(name = "order_num")
    var orderNum: Int? = null

    /**
     * Leader
     */
    @Column(name = "leader")
    var leader: String? = null

    /**
     * Phone number
     */
    @Size(min = 0, max = 11, message = "Phone number length cannot exceed 11 characters")
    @Column(name = "phone")
    var phone: String? = null

    /**
     * Email
     */
    @Email(message = "Incorrect email format")
    @Size(min = 0, max = 50, message = "Email length cannot exceed 50 characters")
    @Column(name = "email")
    var email: String? = null

    /**
     * Department status: 0 normal, 1 disabled
     */
    @Column(name = "status")
    var status: String? = null

    /**
     * Delete flag (0 exists, 2 deleted)
     */
    @Column(name = "del_flag")
    var delFlag: String? = null

    /**
     * Parent department name
     */
    @Transient
    var parentName: String? = null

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
     * Child departments
     */
    @Transient
    var children: MutableList<SysDept> = mutableListOf()

    companion object {
        private const val serialVersionUID = 1L
    }
}
