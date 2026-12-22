package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.system.domain.SysNotice
import org.springframework.data.domain.Page

/**
 * Notice service layer
 *
 */
interface ISysNoticeService {
    /**
     * Query notice information
     *
     * @param noticeId Notice ID
     * @return Notice information
     */
    fun selectNoticeById(noticeId: Long?): SysNotice?

    /**
     * Query notice list
     *
     * @param notice Notice information
     * @return Notice collection
     */
    fun selectNoticeList(notice: SysNotice?): Page<SysNotice?>?

    /**
     * Add notice
     *
     * @param notice Notice information
     * @return Result
     */
    fun insertNotice(notice: SysNotice?): Int

    /**
     * Update notice
     *
     * @param notice Notice information
     * @return Result
     */
    fun updateNotice(notice: SysNotice?): Int

    /**
     * Delete notice information
     *
     * @param noticeId Notice ID
     * @return Result
     */
    fun deleteNoticeById(noticeId: Long?): Int

    /**
     * Batch delete notice information
     *
     * @param noticeIds Notice IDs to delete
     * @return Result
     */
    fun deleteNoticeByIds(noticeIds: Array<Long?>?): Int
}
