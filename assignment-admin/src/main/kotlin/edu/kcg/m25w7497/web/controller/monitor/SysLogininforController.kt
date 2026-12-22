package edu.kcg.m25w7497.web.controller.monitor

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.page.TableDataInfo
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.poi.ExcelUtil
import edu.kcg.m25w7497.system.domain.SysLogininfor
import edu.kcg.m25w7497.system.service.ISysLogininforService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

/**
 * System access record
 *
 */
@RestController
@RequestMapping("/monitor/logininfor")
class SysLogininforController : BaseController() {
    @Autowired
    private val logininforService: ISysLogininforService? = null

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/list")
    fun list(logininfor: SysLogininfor?): TableDataInfo {
        val page = logininforService!!.selectLogininforList(logininfor)
        return getDataTable(page!!)
    }

    @Log(title = "Login Log", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:export')")
    @GetMapping("/export")
    fun export(logininfor: SysLogininfor?): AjaxResult {
        val page = logininforService!!.selectLogininforList(logininfor)
        val util = ExcelUtil<SysLogininfor>(SysLogininfor::class.java)
        return util.exportExcel(page!!.getContent(), "Login Log")
    }

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @Log(title = "Login Log", businessType = BusinessType.DELETE)
    @DeleteMapping("/{infoIds}")
    fun remove(@PathVariable infoIds: Array<Long?>): AjaxResult {
        return toAjax(logininforService!!.deleteLogininforByIds(infoIds))
    }

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @Log(title = "Login Log", businessType = BusinessType.CLEAN)
    @DeleteMapping("/clean")
    fun clean(): AjaxResult {
        logininforService!!.cleanLogininfor()
        return success()
    }
}
