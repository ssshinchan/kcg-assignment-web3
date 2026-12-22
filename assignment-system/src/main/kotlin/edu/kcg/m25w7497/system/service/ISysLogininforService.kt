package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.system.domain.SysLogininfor
import org.springframework.data.domain.Page

/**
 * System access log information service layer
 *
 */
interface ISysLogininforService {
    /**
     * Add system login log
     *
     * @param logininfor Access log object
     */
    fun insertLogininfor(logininfor: SysLogininfor?)

    /**
     * Query system login log collection
     *
     * @param logininfor Access log object
     * @return Login record collection
     */
    fun selectLogininforList(logininfor: SysLogininfor?): Page<SysLogininfor?>?

    /**
     * Batch delete system login logs
     *
     * @param infoIds Login log IDs to delete
     * @return
     */
    fun deleteLogininforByIds(infoIds: Array<Long?>?): Int

    /**
     * Clear system login logs
     */
    fun cleanLogininfor()
}
