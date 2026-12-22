package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.system.domain.SysOperLog
import org.springframework.data.domain.Page

/**
 * Operation log service layer
 *
 */
interface ISysOperLogService {
    /**
     * Add operation log
     *
     * @param operLog Operation log object
     */
    fun insertOperlog(operLog: SysOperLog?)

    /**
     * Query system operation log collection
     *
     * @param operLog Operation log object
     * @return Operation log collection
     */
    fun selectOperLogList(operLog: SysOperLog?): Page<SysOperLog?>?

    /**
     * Batch delete system operation logs
     *
     * @param operIds Operation log IDs to delete
     * @return Result
     */
    fun deleteOperLogByIds(operIds: Array<Long?>?): Int

    /**
     * Query operation log details
     *
     * @param operId Operation ID
     * @return Operation log object
     */
    fun selectOperLogById(operId: Long?): SysOperLog?

    /**
     * Clear operation logs
     */
    fun cleanOperLog()
}
