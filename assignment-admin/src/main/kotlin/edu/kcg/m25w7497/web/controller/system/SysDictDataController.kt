package edu.kcg.m25w7497.web.controller.system

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.domain.entity.SysDictData
import edu.kcg.m25w7497.common.core.page.TableDataInfo
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.SecurityUtils.username
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.common.utils.poi.ExcelUtil
import edu.kcg.m25w7497.system.service.ISysDictDataService
import edu.kcg.m25w7497.system.service.ISysDictTypeService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

/**
 * Dictionary data information
 *
 */
@RestController
@RequestMapping("/system/dict/data")
class SysDictDataController : BaseController() {
    @Autowired
    private val dictDataService: ISysDictDataService? = null

    @Autowired
    private val dictTypeService: ISysDictTypeService? = null

    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @GetMapping("/list")
    fun list(dictData: SysDictData?): TableDataInfo {
        val page = dictDataService!!.selectDictDataList(dictData)
        return getDataTable(page!!)
    }

    @Log(title = "Dictionary Data", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:dict:export')")
    @GetMapping("/export")
    fun export(dictData: SysDictData?): AjaxResult {
        val page = dictDataService!!.selectDictDataList(dictData)
        val list = page!!.getContent()
        val util = ExcelUtil<SysDictData>(SysDictData::class.java)
        return util.exportExcel(list, "Dictionary Data")
    }

    /**
     * Get dictionary data details
     */
    @PreAuthorize("@ss.hasPermi('system:dict:query')")
    @GetMapping(value = ["/{dictCode}"])
    fun getInfo(@PathVariable dictCode: Long): AjaxResult {
        return success(dictDataService!!.selectDictDataById(dictCode))
    }

    /**
     * Get dictionary data by type
     */
    @GetMapping(value = ["/type/{dictType}"])
    fun dictType(@PathVariable dictType: String): AjaxResult {
        var data = dictTypeService!!.selectDictDataByType(dictType)
        if (isNull(data)) {
            data = ArrayList<SysDictData?>()
        }
        return success(data)
    }

    /**
     * Add dictionary data
     */
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @Log(title = "Dictionary Data", businessType = BusinessType.INSERT)
    @PostMapping
    fun add(@Validated @RequestBody dict: SysDictData): AjaxResult {
        dict.createBy = username
        return toAjax(dictDataService!!.insertDictData(dict))
    }

    /**
     * Edit and save dictionary data
     */
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @Log(title = "Dictionary Data", businessType = BusinessType.UPDATE)
    @PutMapping
    fun edit(@Validated @RequestBody dict: SysDictData): AjaxResult {
        dict.updateBy = username
        return toAjax(dictDataService!!.updateDictData(dict))
    }

    /**
     * Delete dictionary data
     */
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @Log(title = "Dictionary Data", businessType = BusinessType.DELETE)
    @DeleteMapping("/{dictCodes}")
    fun remove(@PathVariable dictCodes: Array<Long?>): AjaxResult {
        return toAjax(dictDataService!!.deleteDictDataByIds(dictCodes))
    }
}