package edu.kcg.m25w7497.web.controller.monitor

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.page.TableDataInfo
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.poi.ExcelUtil
import edu.kcg.m25w7497.system.domain.SysOperLog
import edu.kcg.m25w7497.system.service.ISysOperLogService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

/**
 * Operation log record
 *
 */
@RestController
@RequestMapping("/monitor/operlog")
class SysOperlogController : BaseController() {
    @Autowired
    private val operLogService: ISysOperLogService? = null

    @PreAuthorize("@ss.hasPermi('monitor:operlog:list')")
    @GetMapping("/list")
    fun list(operLog: SysOperLog?): TableDataInfo {
        val page = operLogService!!.selectOperLogList(operLog)
        return getDataTable(page!!)
    }

    @Log(title = "Operation Log", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:export')")
    @GetMapping("/export")
    fun export(operLog: SysOperLog?): AjaxResult {
        val page = operLogService!!.selectOperLogList(operLog)
        val util = ExcelUtil<SysOperLog>(SysOperLog::class.java)
        return util.exportExcel(page!!.getContent(), "Operation Log")
    }

    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @DeleteMapping("/{operIds}")
    fun remove(@PathVariable operIds: Array<Long?>): AjaxResult {
        return toAjax(operLogService!!.deleteOperLogByIds(operIds))
    }

    @Log(title = "Operation Log", businessType = BusinessType.CLEAN)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @DeleteMapping("/clean")
    fun clean(): AjaxResult {
        operLogService!!.cleanOperLog()
        return success()
    }
}
