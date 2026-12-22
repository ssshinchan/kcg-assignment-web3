package edu.kcg.m25w7497.system.domain

import com.fasterxml.jackson.annotation.JsonFormat
import java.util.*
import javax.persistence.*

/**
 * Notice read record table sys_notice_read
 */
@Entity
@Table(name = "sys_notice_read")
class SysNoticeRead {
    /**
     * Read record ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "read_id")
    var readId: Long? = null

    /**
     * Notice ID
     */
    @Column(name = "notice_id")
    var noticeId: Long? = null

    /**
     * User ID
     */
    @Column(name = "user_id")
    var userId: Long? = null

    /**
     * Read time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "read_time")
    var readTime: Date? = null

    companion object {
        private const val serialVersionUID = 1L
    }
}
