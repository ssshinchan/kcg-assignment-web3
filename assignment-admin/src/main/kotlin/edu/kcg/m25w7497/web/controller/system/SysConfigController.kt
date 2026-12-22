package edu.kcg.m25w7497.web.controller.system

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.annotation.RepeatSubmit
import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.page.TableDataInfo
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.SecurityUtils.username
import edu.kcg.m25w7497.common.utils.poi.ExcelUtil
import edu.kcg.m25w7497.system.domain.SysConfig
import edu.kcg.m25w7497.system.service.ISysConfigService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

/**
 * Parameter configuration information operation handler
 *
 */
@RestController
@RequestMapping("/system/config")
class SysConfigController : BaseController() {
    @Autowired
    private val configService: ISysConfigService? = null

    /**
     * Get parameter configuration list
     */
    @PreAuthorize("@ss.hasPermi('system:config:list')")
    @GetMapping("/list")
    fun list(config: SysConfig?): TableDataInfo {
        val page = configService!!.selectConfigList(config)
        return getDataTable(page!!)
    }

    @Log(title = "Parameter Management", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:config:export')")
    @GetMapping("/export")
    fun export(config: SysConfig?): AjaxResult {
        val page = configService!!.selectConfigList(config)
        val list = page!!.getContent()
        val util = ExcelUtil<SysConfig>(SysConfig::class.java)
        return util.exportExcel(list, "Parameter Data")
    }

    /**
     * Get details by parameter ID
     */
    @PreAuthorize("@ss.hasPermi('system:config:query')")
    @GetMapping(value = ["/{configId}"])
    fun getInfo(@PathVariable configId: Long): AjaxResult {
        return success(configService!!.selectConfigById(configId))
    }

    /**
     * Get parameter value by key name
     */
    @GetMapping(value = ["/configKey/{configKey}"])
    fun getConfigKey(@PathVariable configKey: String): AjaxResult {
        return AjaxResult.success(configService!!.selectConfigByKey(configKey))
    }

    /**
     * Add parameter configuration
     */
    @PreAuthorize("@ss.hasPermi('system:config:add')")
    @Log(title = "Parameter Management", businessType = BusinessType.INSERT)
    @PostMapping
    @RepeatSubmit
    fun add(@Validated @RequestBody config: SysConfig): AjaxResult {
        if (UserConstants.NOT_UNIQUE == configService!!.checkConfigKeyUnique(config)) {
            return error("Failed to add parameter '" + config.configName + "', key already exists")
        }
        config.createBy = username
        return toAjax(configService.insertConfig(config))
    }

    /**
     * Edit parameter configuration
     */
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @Log(title = "Parameter Management", businessType = BusinessType.UPDATE)
    @PutMapping
    fun edit(@Validated @RequestBody config: SysConfig): AjaxResult {
        if (UserConstants.NOT_UNIQUE == configService!!.checkConfigKeyUnique(config)) {
            return error("Failed to edit parameter '" + config.configName + "', key already exists")
        }
        config.updateBy = username
        return toAjax(configService.updateConfig(config))
    }

    /**
     * Delete parameter configuration
     */
    @PreAuthorize("@ss.hasPermi('system:config:remove')")
    @Log(title = "Parameter Management", businessType = BusinessType.DELETE)
    @DeleteMapping("/{configIds}")
    fun remove(@PathVariable configIds: Array<Long?>): AjaxResult {
        return toAjax(configService!!.deleteConfigByIds(configIds))
    }

    /**
     * Clear cache
     */
    @PreAuthorize("@ss.hasPermi('system:config:remove')")
    @Log(title = "Parameter Management", businessType = BusinessType.CLEAN)
    @DeleteMapping("/clearCache")
    fun clearCache(): AjaxResult {
        configService!!.clearCache()
        return success()
    }
}
