package edu.kcg.m25w7497.web.controller.system

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.page.TableDataInfo
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.SecurityUtils.username
import edu.kcg.m25w7497.common.utils.poi.ExcelUtil
import edu.kcg.m25w7497.system.domain.SysPost
import edu.kcg.m25w7497.system.service.ISysPostService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

/**
 * Position information operation handler
 *
 */
@RestController
@RequestMapping("/system/post")
class SysPostController : BaseController() {
    @Autowired
    private val postService: ISysPostService? = null

    /**
     * Get position list
     */
    @PreAuthorize("@ss.hasPermi('system:post:list')")
    @GetMapping("/list")
    fun list(post: SysPost?): TableDataInfo {
        val page = postService!!.selectPostList(post)
        return getDataTable(page!!)
    }

    @Log(title = "Position Management", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:post:export')")
    @GetMapping("/export")
    fun export(post: SysPost?): AjaxResult {
        val page = postService!!.selectPostList(post)
        val util = ExcelUtil<SysPost>(SysPost::class.java)
        return util.exportExcel(page!!.getContent(), "Position Data")
    }

    /**
     * Get position details by ID
     */
    @PreAuthorize("@ss.hasPermi('system:post:query')")
    @GetMapping(value = ["/{postId}"])
    fun getInfo(@PathVariable postId: Long): AjaxResult {
        return success(postService!!.selectPostById(postId))
    }

    /**
     * Add position
     */
    @PreAuthorize("@ss.hasPermi('system:post:add')")
    @Log(title = "Position Management", businessType = BusinessType.INSERT)
    @PostMapping
    fun add(@Validated @RequestBody post: SysPost): AjaxResult {
        if (UserConstants.NOT_UNIQUE == postService!!.checkPostNameUnique(post)) {
            return error("Failed to add position '" + post.postName + "', position name already exists")
        } else if (UserConstants.NOT_UNIQUE == postService.checkPostCodeUnique(post)) {
            return error("Failed to add position '" + post.postName + "', position code already exists")
        }
        post.createBy = username
        return toAjax(postService.insertPost(post))
    }

    /**
     * Edit position
     */
    @PreAuthorize("@ss.hasPermi('system:post:edit')")
    @Log(title = "Position Management", businessType = BusinessType.UPDATE)
    @PutMapping
    fun edit(@Validated @RequestBody post: SysPost): AjaxResult {
        if (UserConstants.NOT_UNIQUE == postService!!.checkPostNameUnique(post)) {
            return error("Failed to edit position '" + post.postName + "', position name already exists")
        } else if (UserConstants.NOT_UNIQUE == postService.checkPostCodeUnique(post)) {
            return error("Failed to edit position '" + post.postName + "', position code already exists")
        }
        post.updateBy = username
        return toAjax(postService.updatePost(post))
    }

    /**
     * Delete position
     */
    @PreAuthorize("@ss.hasPermi('system:post:remove')")
    @Log(title = "Position Management", businessType = BusinessType.DELETE)
    @DeleteMapping("/{postIds}")
    fun remove(@PathVariable postIds: Array<Long?>): AjaxResult {
        return toAjax(postService!!.deletePostByIds(postIds))
    }

    /**
     * Get position selection list
     */
    @GetMapping("/optionselect")
    fun optionselect(): AjaxResult {
        val posts = postService!!.selectPostAll()
        return success(posts)
    }
}
