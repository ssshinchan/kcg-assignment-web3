package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.system.dao.SysNoticeReadDao
import edu.kcg.m25w7497.system.domain.SysNotice
import edu.kcg.m25w7497.system.service.ISysNoticeReadService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Notice read record service implementation
 */
@Service
class SysNoticeReadServiceImpl : ISysNoticeReadService {

    @Autowired
    private lateinit var noticeReadDao: SysNoticeReadDao

    /**
     * Mark notice as read
     */
    @Transactional
    override fun markRead(noticeId: Long, userId: Long) {
        noticeReadDao.insertNoticeRead(noticeId, userId)
    }

    /**
     * Query unread count for a user
     */
    override fun selectUnreadCount(userId: Long): Int {
        return noticeReadDao.selectUnreadCount(userId)
    }

    /**
     * Query notice list with read status
     */
    override fun selectNoticeListWithReadStatus(userId: Long, limit: Int): List<SysNotice> {
        val notices = noticeReadDao.selectNoticeListWithReadStatus(userId, PageRequest.of(0, limit))
        // Check read status for each notice
        notices.forEach { notice ->
            notice.isRead = noticeReadDao.existsByNoticeIdAndUserId(notice.noticeId!!, userId)
        }
        return notices.filterNotNull()
    }

    /**
     * Batch mark notices as read
     */
    @Transactional
    override fun markReadBatch(userId: Long, noticeIds: List<Long>) {
        if (noticeIds.isEmpty()) return
        noticeIds.forEach { noticeId ->
            noticeReadDao.insertNoticeRead(noticeId, userId)
        }
    }

    /**
     * Delete read records when notices are deleted
     */
    @Transactional
    override fun deleteByNoticeIds(noticeIds: List<Long>) {
        if (noticeIds.isEmpty()) return
        noticeReadDao.deleteByNoticeIds(noticeIds)
    }
}
