package edu.kcg.m25w7497.business.controller

import edu.kcg.m25w7497.business.domain.TestTree
import edu.kcg.m25w7497.business.service.ITestTreeService
import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.poi.ExcelUtil
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.util.*

/**
 * test_tree Controller
 *
 * @since 1.0 2025-01-09
 */
@RestController
@RequestMapping("/business/tree")
class TestTreeController : BaseController() {
    @Autowired
    private val testTreeService: ITestTreeService? = null

    /**
     * Query test_tree list
     */
    @PreAuthorize("@ss.hasPermi('business:tree:list')")
    @GetMapping("/list")
    fun list(testTree: TestTree?): AjaxResult {
        val list = testTreeService!!.findTestTreeList(testTree)
        return success(list)
    }

    /**
     * Export test_tree list
     */
    @PreAuthorize("@ss.hasPermi('business:tree:export')")
    @Log(title = "test_tree", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    fun export(testTree: TestTree?): AjaxResult {
        val list = testTreeService!!.findTestTreeList(testTree)
        val util = ExcelUtil<TestTree>(TestTree::class.java)
        return util.exportExcel(list, "tree")
    }

    /**
     * Get test_tree details
     */
    @PreAuthorize("@ss.hasPermi('business:tree:query')")
    @GetMapping(value = ["/{id}"])
    fun getInfo(@PathVariable("id") id: Long): AjaxResult {
        return success(testTreeService!!.findById(id))
    }

    /**
     * Add test_tree
     */
    @PreAuthorize("@ss.hasPermi('business:tree:add')")
    @Log(title = "test_tree", businessType = BusinessType.INSERT)
    @PostMapping
    fun add(@RequestBody testTree: TestTree): AjaxResult {
        testTreeService!!.save(testTree)
        return success()
    }

    /**
     * Update test_tree
     */
    @PreAuthorize("@ss.hasPermi('business:tree:edit')")
    @Log(title = "test_tree", businessType = BusinessType.UPDATE)
    @PutMapping
    fun edit(@RequestBody testTree: TestTree): AjaxResult {
        testTreeService!!.save(testTree)
        return success()
    }

    /**
     * Delete test_tree
     */
    @PreAuthorize("@ss.hasPermi('business:tree:remove')")
    @Log(title = "test_tree", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    fun remove(@PathVariable ids: Array<Long?>): AjaxResult {
        testTreeService!!.deleteByIds(Arrays.asList<Long?>(*ids))
        return success()
    }
}