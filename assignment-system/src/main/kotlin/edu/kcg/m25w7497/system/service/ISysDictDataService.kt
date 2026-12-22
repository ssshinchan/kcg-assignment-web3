package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.common.core.domain.entity.SysDictData
import org.springframework.data.domain.Page

/**
 * Dictionary service layer
 *
 */
interface ISysDictDataService {
    /**
     * Query dictionary data by condition with pagination
     *
     * @param dictData Dictionary data information
     * @return Dictionary data collection information
     */
    fun selectDictDataList(dictData: SysDictData?): Page<SysDictData?>?

    /**
     * Query dictionary data information by dictionary type and key value
     *
     * @param dictType  Dictionary type
     * @param dictValue Dictionary key value
     * @return Dictionary label
     */
    fun selectDictLabel(dictType: String?, dictValue: String?): String?

    /**
     * Query information by dictionary data ID
     *
     * @param dictCode Dictionary data ID
     * @return Dictionary data
     */
    fun selectDictDataById(dictCode: Long?): SysDictData?

    /**
     * Batch delete dictionary data information
     *
     * @param dictCodes Dictionary data IDs to delete
     * @return Result
     */
    fun deleteDictDataByIds(dictCodes: Array<Long?>?): Int

    /**
     * Add and save dictionary data information
     *
     * @param dictData Dictionary data information
     * @return Result
     */
    fun insertDictData(dictData: SysDictData?): Int

    /**
     * Update and save dictionary data information
     *
     * @param dictData Dictionary data information
     * @return Result
     */
    fun updateDictData(dictData: SysDictData?): Int
}
