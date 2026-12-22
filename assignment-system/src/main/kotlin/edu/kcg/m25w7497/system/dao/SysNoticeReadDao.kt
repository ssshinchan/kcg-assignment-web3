package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.system.domain.SysNotice
import edu.kcg.m25w7497.system.domain.SysNoticeRead
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

/**
 * Notice read record data layer
 */
@Repository
interface SysNoticeReadDao : JpaRepository<SysNoticeRead, Long> {

    /**
     * Insert read record (ignore duplicate)
     */
    @Modifying
    @Query(value = "INSERT IGNORE INTO sys_notice_read (notice_id, user_id, read_time) VALUES (:noticeId, :userId, NOW())", nativeQuery = true)
    fun insertNoticeRead(@Param("noticeId") noticeId: Long, @Param("userId") userId: Long): Int

    /**
     * Query unread count for a user
     */
    @Query("""
        SELECT COUNT(*) FROM SysNotice n
        WHERE n.status = '0' AND NOT EXISTS (
            SELECT 1 FROM SysNoticeRead r WHERE r.noticeId = n.noticeId AND r.userId = :userId
        )
    """)
    fun selectUnreadCount(@Param("userId") userId: Long): Int

    /**
     * Query notice list with read status for a user
     */
    @Query("""
        SELECT n FROM SysNotice n
        LEFT JOIN SysNoticeRead r ON r.noticeId = n.noticeId AND r.userId = :userId
        WHERE n.status = '0'
        ORDER BY n.noticeId DESC
    """)
    fun selectNoticeListWithReadStatus(@Param("userId") userId: Long, pageable: Pageable): List<SysNotice>

    /**
     * Delete read records by notice IDs
     */
    @Modifying
    @Query("DELETE FROM SysNoticeRead r WHERE r.noticeId IN :noticeIds")
    fun deleteByNoticeIds(@Param("noticeIds") noticeIds: List<Long>): Int

    /**
     * Check if a notice is read by a user
     */
    fun existsByNoticeIdAndUserId(noticeId: Long, userId: Long): Boolean
}
