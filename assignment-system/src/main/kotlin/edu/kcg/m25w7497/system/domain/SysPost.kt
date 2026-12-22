package edu.kcg.m25w7497.system.domain

import com.fasterxml.jackson.annotation.JsonFormat
import edu.kcg.m25w7497.common.annotation.Excel
import edu.kcg.m25w7497.common.annotation.Excel.ColumnType
import edu.kcg.m25w7497.common.core.domain.BaseEntity
import java.util.*
import javax.persistence.*
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

/**
 * Post table sys_post
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_post")
class SysPost : BaseEntity() {
    /**
     * Post serial number
     */
    @Excel(name = "Post ID", cellType = ColumnType.NUMERIC)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "post_id")
    var postId: Long? = null

    /**
     * Post code
     */
    @Excel(name = "Post Code")
    @NotBlank(message = "Post code cannot be empty")
    @Size(min = 0, max = 64, message = "Post code length cannot exceed 64 characters")
    @Column(name = "post_code")
    var postCode: String? = null

    /**
     * Post name
     */
    @Excel(name = "Post Name")
    @NotBlank(message = "Post name cannot be empty")
    @Size(min = 0, max = 50, message = "Post name length cannot exceed 50 characters")
    @Column(name = "post_name")
    var postName: String? = null

    /**
     * Post sort
     */
    @Excel(name = "Post Sort")
    @NotBlank(message = "Display order cannot be empty")
    @Column(name = "post_sort")
    var postSort: String? = null

    /**
     * Status (0 Normal 1 Disabled)
     */
    @Excel(name = "Status", readConverterExp = "0=Normal,1=Disabled")
    @Column(name = "status")
    var status: String? = null

    /**
     * Creator
     */
    @Column(name = "create_by")
    var createBy: String? = null

    /**
     * Create time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "create_time")
    var createTime: Date? = null

    /**
     * Updater
     */
    @Column(name = "update_by")
    var updateBy: String? = null

    /**
     * Update time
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
     * Flag indicating whether user has this post, default false
     */
    @Transient
    var flag: Boolean = false


    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysPost) return false
        if (!super.equals(other)) return false

        return postId == other.postId
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + (postId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysPost(postId=$postId, postCode=$postCode, postName=$postName, status=$status)"
    }
}
