package edu.kcg.m25w7497.web.controller.system

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.domain.entity.SysDictType
import edu.kcg.m25w7497.common.core.page.TableDataInfo
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.SecurityUtils.username
import edu.kcg.m25w7497.common.utils.poi.ExcelUtil
import edu.kcg.m25w7497.system.service.ISysDictTypeService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

/**
 * Dictionary type information
 *
 */
@RestController
@RequestMapping("/system/dict/type")
class SysDictTypeController : BaseController() {
    @Autowired
    private val dictTypeService: ISysDictTypeService? = null

    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @GetMapping("/list")
    fun list(dictType: SysDictType?): TableDataInfo {
        val page = dictTypeService!!.selectDictTypeList(dictType)
        return getDataTable(page!!)
    }

    @Log(title = "Dictionary Type", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:dict:export')")
    @GetMapping("/export")
    fun export(dictType: SysDictType?): AjaxResult {
        val page = dictTypeService!!.selectDictTypeList(dictType)
        val util = ExcelUtil<SysDictType>(SysDictType::class.java)
        return util.exportExcel(page!!.getContent(), "Dictionary Type")
    }

    /**
     * Get dictionary type details
     */
    @PreAuthorize("@ss.hasPermi('system:dict:query')")
    @GetMapping(value = ["/{dictId}"])
    fun getInfo(@PathVariable dictId: Long): AjaxResult {
        return success(dictTypeService!!.selectDictTypeById(dictId))
    }

    /**
     * Add dictionary type
     */
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @Log(title = "Dictionary Type", businessType = BusinessType.INSERT)
    @PostMapping
    fun add(@Validated @RequestBody dict: SysDictType): AjaxResult {
        if (UserConstants.NOT_UNIQUE == dictTypeService!!.checkDictTypeUnique(dict)) {
            return error("Failed to add dictionary '" + dict.dictName + "', dictionary type already exists")
        }
        dict.createBy = username
        return toAjax(dictTypeService.insertDictType(dict))
    }

    /**
     * Edit dictionary type
     */
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @Log(title = "Dictionary Type", businessType = BusinessType.UPDATE)
    @PutMapping
    fun edit(@Validated @RequestBody dict: SysDictType): AjaxResult {
        if (UserConstants.NOT_UNIQUE == dictTypeService!!.checkDictTypeUnique(dict)) {
            return error("Failed to edit dictionary '" + dict.dictName + "', dictionary type already exists")
        }
        dict.updateBy = username
        return toAjax(dictTypeService.updateDictType(dict))
    }

    /**
     * Delete dictionary type
     */
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @Log(title = "Dictionary Type", businessType = BusinessType.DELETE)
    @DeleteMapping("/{dictIds}")
    fun remove(@PathVariable dictIds: Array<Long?>): AjaxResult {
        return toAjax(dictTypeService!!.deleteDictTypeByIds(dictIds))
    }

    /**
     * Clear cache
     */
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @Log(title = "Dictionary Type", businessType = BusinessType.CLEAN)
    @DeleteMapping("/clearCache")
    fun clearCache(): AjaxResult {
        dictTypeService!!.clearCache()
        return success()
    }

    /**
     * Get dictionary selection list
     */
    @GetMapping("/optionselect")
    fun optionselect(): AjaxResult {
        val dictTypes = dictTypeService!!.selectDictTypeAll()
        return success(dictTypes)
    }
}