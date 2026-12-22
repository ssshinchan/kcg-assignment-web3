package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.system.domain.SysConfig
import org.springframework.data.domain.Page

/**
 * Parameter configuration service layer
 *
 */
interface ISysConfigService {
    /**
     * Query parameter configuration information
     *
     * @param configId Parameter configuration ID
     * @return Parameter configuration information
     */
    fun selectConfigById(configId: Long?): SysConfig?

    /**
     * Query parameter configuration information by key name
     *
     * @param configKey Parameter key name
     * @return Parameter key value
     */
    fun selectConfigByKey(configKey: String?): String?

    /**
     * Query parameter configuration list
     *
     * @param config Parameter configuration information
     * @return Parameter configuration collection
     */
    fun selectConfigList(config: SysConfig?): Page<SysConfig?>?

    /**
     * Add parameter configuration
     *
     * @param config Parameter configuration information
     * @return Result
     */
    fun insertConfig(config: SysConfig?): Int

    /**
     * Update parameter configuration
     *
     * @param config Parameter configuration information
     * @return Result
     */
    fun updateConfig(config: SysConfig?): Int

    /**
     * Batch delete parameter information
     *
     * @param configIds Parameter IDs to delete
     * @return Result
     */
    fun deleteConfigByIds(configIds: Array<Long?>?): Int

    /**
     * Clear cache data
     */
    fun clearCache()

    /**
     * Verify if parameter key name is unique
     *
     * @param config Parameter information
     * @return Result
     */
    fun checkConfigKeyUnique(config: SysConfig?): String?
}
