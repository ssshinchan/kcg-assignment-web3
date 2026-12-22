package edu.kcg.m25w7497.common.core.domain.entity

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import edu.kcg.m25w7497.common.annotation.Excel
import edu.kcg.m25w7497.common.annotation.Excel.ColumnType
import edu.kcg.m25w7497.common.annotation.Excels
import edu.kcg.m25w7497.common.core.domain.BaseEntity
import org.hibernate.annotations.DynamicInsert
import org.hibernate.annotations.DynamicUpdate
import java.util.*
import javax.persistence.*
import javax.validation.constraints.Email
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

/**
 * User object sys_user
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_user")
@DynamicInsert(true)
@DynamicUpdate(true)
class SysUser : BaseEntity {
    /**
     * User ID
     */
    @Excel(name = "User ID", cellType = ColumnType.NUMERIC, prompt = "User ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    var userId: Long? = null

    /**
     * Department ID
     */
    @Excel(name = "Department ID", type = Excel.Type.IMPORT)
    @Column(name = "dept_id")
    var deptId: Long? = null

    /**
     * User account
     */
    @get:Size(min = 0, max = 30, message = "User account length cannot exceed 30 characters")
    @get:NotBlank(message = "User account cannot be empty")
    @Excel(name = "Username")
    @Column(name = "user_name")
    var userName: String? = null

    /**
     * User nickname
     */
    @get:Size(min = 0, max = 30, message = "User nickname length cannot exceed 30 characters")
    @Excel(name = "User Name")
    @Column(name = "nick_name")
    var nickName: String? = null

    /**
     * User email
     */
    @get:Size(min = 0, max = 50, message = "Email length cannot exceed 50 characters")
    @get:Email(message = "Incorrect email format")
    @Excel(name = "User Email")
    @Column(name = "email")
    var email: String? = null

    /**
     * Phone number
     */
    @get:Size(min = 0, max = 11, message = "Phone number length cannot exceed 11 characters")
    @Excel(name = "Phone Number")
    @Column(name = "phonenumber")
    var phonenumber: String? = null

    /**
     * User gender
     */
    @Excel(name = "User Gender", readConverterExp = "0=Male,1=Female,2=Unknown")
    @Column(name = "sex")
    var sex: String? = null

    /**
     * User avatar
     */
    @Column(name = "avatar")
    var avatar: String? = null

    /**
     * Password
     */
    @get:JsonProperty
    @get:JsonIgnore
    @Column(name = "password")
    var password: String? = null

    /**
     * Account status (0 normal, 1 disabled)
     */
    @Excel(name = "Account Status", readConverterExp = "0=Normal,1=Disabled")
    @Column(name = "status")
    var status: String? = null

    /**
     * Delete flag (0 exists, 2 deleted)
     */
    @Column(name = "del_flag")
    var delFlag: String? = null

    /**
     * Last login IP
     */
    @Excel(name = "Last Login IP", type = Excel.Type.EXPORT)
    @Column(name = "login_ip")
    var loginIp: String? = null

    /**
     * Last login time
     */
    @Excel(name = "Last Login Time", width = 30.0, dateFormat = "yyyy-MM-dd HH:mm:ss", type = Excel.Type.EXPORT)
    @Column(name = "login_date")
    var loginDate: Date? = null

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
     * Department object
     */
    @field:Excels(
        Excel(name = "Department Name", targetAttr = "deptName", type = Excel.Type.EXPORT),
        Excel(name = "Department Leader", targetAttr = "leader", type = Excel.Type.EXPORT)
    )
    @Transient
    var dept: SysDept? = null


    /**
     * Role objects
     */
    @Transient
    var roles: MutableList<SysRole> = mutableListOf()

    /**
     * Salt encryption
     */
    @Transient
    var salt: String? = null

    /**
     * Role group
     */
    @Transient
    var roleIds: Array<Long>? = null

    /**
     * Post group
     */
    @Transient
    var postIds: Array<Long>? = null


    constructor()

    constructor(userId: Long?) {
        this.userId = userId
    }

    val isAdmin: Boolean
        get() = isAdmin(this.userId)


    override fun toString(): String {
        return "SysUser{" +
                "userId=" + userId +
                ", deptId=" + deptId +
                ", userName='" + userName + '\'' +
                ", nickName='" + nickName + '\'' +
                ", email='" + email + '\'' +
                ", phonenumber='" + phonenumber + '\'' +
                ", sex='" + sex + '\'' +
                ", avatar='" + avatar + '\'' +
                ", password='" + password + '\'' +
                ", salt='" + salt + '\'' +
                ", status='" + status + '\'' +
                ", delFlag='" + delFlag + '\'' +
                ", loginIp='" + loginIp + '\'' +
                ", loginDate=" + loginDate +
                ", createBy='" + createBy + '\'' +
                ", createTime=" + createTime +
                ", updateBy='" + updateBy + '\'' +
                ", updateTime=" + updateTime +
                ", remark='" + remark + '\'' +
                ", dept=" + dept +
                ", roles=" + roles +
                ", roleIds=" + roleIds.contentToString() +
                ", postIds=" + postIds.contentToString() +
                '}'
    }

    companion object {
        private const val serialVersionUID = 1L

        @JvmStatic
        fun isAdmin(userId: Long?): Boolean {
            return userId != null && 1L == userId
        }
    }
}
