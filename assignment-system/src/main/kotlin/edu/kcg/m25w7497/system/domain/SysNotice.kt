package edu.kcg.m25w7497.system.domain

import com.fasterxml.jackson.annotation.JsonFormat
import edu.kcg.m25w7497.common.core.domain.BaseEntity
import java.util.*
import javax.persistence.*
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

/**
 * Notice announcement table sys_notice
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_notice")
class SysNotice : BaseEntity() {
    /**
     * Is read (not a column, used for read status)
     */
    @Transient
    var isRead: Boolean = false
    /**
     * Notice ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notice_id")
    var noticeId: Long? = null

    /**
     * Notice title
     */
    @NotBlank(message = "Notice title cannot be empty")
    @Size(min = 0, max = 255, message = "Notice title cannot exceed 255 characters")
    @Column(name = "notice_title")
    var noticeTitle: String? = null

    /**
     * Notice type (1 Notice 2 Announcement)
     */
    @Column(name = "notice_type")
    var noticeType: String? = null

    /**
     * Notice content
     */
    @Column(name = "notice_content")
    var noticeContent: String? = null

    /**
     * Notice status (0 Normal 1 Closed)
     */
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

    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysNotice) return false
        if (!super.equals(other)) return false

        return noticeId == other.noticeId
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + (noticeId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysNotice(noticeId=$noticeId, noticeTitle=$noticeTitle, noticeType=$noticeType, status=$status)"
    }
}
