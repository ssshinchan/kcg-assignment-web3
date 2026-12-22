package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.system.domain.SysNotice

/**
 * Notice read record service interface
 */
interface ISysNoticeReadService {
    /**
     * Mark notice as read (idempotent)
     *
     * @param noticeId Notice ID
     * @param userId   User ID
     */
    fun markRead(noticeId: Long, userId: Long)

    /**
     * Query unread count for a user
     *
     * @param userId User ID
     * @return Unread count
     */
    fun selectUnreadCount(userId: Long): Int

    /**
     * Query notice list with read status for a user
     *
     * @param userId User ID
     * @param limit  Max results
     * @return Notice list with isRead field
     */
    fun selectNoticeListWithReadStatus(userId: Long, limit: Int): List<SysNotice>

    /**
     * Batch mark notices as read
     *
     * @param userId    User ID
     * @param noticeIds Notice IDs
     */
    fun markReadBatch(userId: Long, noticeIds: List<Long>)

    /**
     * Delete read records when notices are deleted
     *
     * @param noticeIds Notice IDs
     */
    fun deleteByNoticeIds(noticeIds: List<Long>)
}
