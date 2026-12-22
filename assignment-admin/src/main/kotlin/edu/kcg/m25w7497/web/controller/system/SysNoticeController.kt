package edu.kcg.m25w7497.web.controller.system

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.page.TableDataInfo
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.SecurityUtils.username
import edu.kcg.m25w7497.system.domain.SysNotice
import edu.kcg.m25w7497.system.service.ISysNoticeReadService
import edu.kcg.m25w7497.system.service.ISysNoticeService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

/**
 * Notice announcement operation handler
 *
 */
@RestController
@RequestMapping("/system/notice")
class SysNoticeController : BaseController() {
    @Autowired
    private val noticeService: ISysNoticeService? = null

    @Autowired
    private val noticeReadService: ISysNoticeReadService? = null

    /**
     * Get notice announcement list
     */
    @PreAuthorize("@ss.hasPermi('system:notice:list')")
    @GetMapping("/list")
    fun list(notice: SysNotice?): TableDataInfo {
        val page = noticeService!!.selectNoticeList(notice)
        return getDataTable(page!!)
    }

    /**
     * Get notice announcement details by ID
     */
    @PreAuthorize("@ss.hasPermi('system:notice:query')")
    @GetMapping(value = ["/{noticeId}"])
    fun getInfo(@PathVariable noticeId: Long): AjaxResult {
        return success(noticeService!!.selectNoticeById(noticeId))
    }

    /**
     * Add notice announcement
     */
    @PreAuthorize("@ss.hasPermi('system:notice:add')")
    @Log(title = "Notice Announcement", businessType = BusinessType.INSERT)
    @PostMapping
    fun add(@Validated @RequestBody notice: SysNotice): AjaxResult {
        notice.createBy = username
        return toAjax(noticeService!!.insertNotice(notice))
    }

    /**
     * Edit notice announcement
     */
    @PreAuthorize("@ss.hasPermi('system:notice:edit')")
    @Log(title = "Notice Announcement", businessType = BusinessType.UPDATE)
    @PutMapping
    fun edit(@Validated @RequestBody notice: SysNotice): AjaxResult {
        notice.updateBy = username
        return toAjax(noticeService!!.updateNotice(notice))
    }

    /**
     * Delete notice announcement
     */
    @PreAuthorize("@ss.hasPermi('system:notice:remove')")
    @Log(title = "Notice Announcement", businessType = BusinessType.DELETE)
    @DeleteMapping("/{noticeIds}")
    fun remove(@PathVariable noticeIds: Array<Long?>): AjaxResult {
        // Delete read records first
        noticeReadService?.deleteByNoticeIds(noticeIds.filterNotNull())
        return toAjax(noticeService!!.deleteNoticeByIds(noticeIds))
    }

    /**
     * Get top notice list for header (with read status, max 5)
     */
    @GetMapping("/listTop")
    fun listTop(): AjaxResult {
        val userId = getUserId()
        val list = noticeReadService!!.selectNoticeListWithReadStatus(userId, 5)
        val unreadCount = list.count { !it.isRead }
        val result = AjaxResult.success(list)
        result["unreadCount"] = unreadCount
        return result
    }

    /**
     * Mark notice as read
     */
    @PostMapping("/markRead")
    fun markRead(noticeId: Long): AjaxResult {
        val userId = getUserId()
        noticeReadService!!.markRead(noticeId, userId)
        return success()
    }

    /**
     * Batch mark notices as read
     */
    @PostMapping("/markReadAll")
    fun markReadAll(@RequestParam ids: String): AjaxResult {
        val userId = getUserId()
        val noticeIds = ids.split(",").mapNotNull { it.toLongOrNull() }
        noticeReadService!!.markReadBatch(userId, noticeIds)
        return success()
    }
}
