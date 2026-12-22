package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.common.core.domain.entity.SysDictData
import edu.kcg.m25w7497.common.core.domain.entity.SysDictType
import org.springframework.data.domain.Page

/**
 * Dictionary service layer
 *
 */
interface ISysDictTypeService {
    /**
     * Query dictionary types by condition with pagination
     *
     * @param dictType Dictionary type information
     * @return Dictionary type collection information
     */
    fun selectDictTypeList(dictType: SysDictType?): Page<SysDictType?>?

    /**
     * Query all dictionary types
     *
     * @return Dictionary type collection information
     */
    fun selectDictTypeAll(): MutableList<SysDictType?>?

    /**
     * Query dictionary data by dictionary type
     *
     * @param dictType Dictionary type
     * @return Dictionary data collection information
     */
    fun selectDictDataByType(dictType: String?): MutableList<SysDictData?>?

    /**
     * Query information by dictionary type ID
     *
     * @param dictId Dictionary type ID
     * @return Dictionary type
     */
    fun selectDictTypeById(dictId: Long?): SysDictType?

    /**
     * Query information by dictionary type
     *
     * @param dictType Dictionary type
     * @return Dictionary type
     */
    fun selectDictTypeByType(dictType: String?): SysDictType?

    /**
     * Batch delete dictionary information
     *
     * @param dictIds Dictionary IDs to delete
     * @return Result
     */
    fun deleteDictTypeByIds(dictIds: Array<Long?>?): Int

    /**
     * Clear cache data
     */
    fun clearCache()

    /**
     * Add and save dictionary type information
     *
     * @param dictType Dictionary type information
     * @return Result
     */
    fun insertDictType(dictType: SysDictType?): Int

    /**
     * Update and save dictionary type information
     *
     * @param dictType Dictionary type information
     * @return Result
     */
    fun updateDictType(dictType: SysDictType?): Int

    /**
     * Verify if dictionary type name is unique
     *
     * @param dictType Dictionary type
     * @return Result
     */
    fun checkDictTypeUnique(dictType: SysDictType?): String?
}
