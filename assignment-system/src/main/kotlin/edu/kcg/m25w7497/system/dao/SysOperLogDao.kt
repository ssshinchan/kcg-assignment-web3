package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.system.domain.SysOperLog
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

/**
 * Operation log data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysOperLogDao : JpaRepository<SysOperLog?, Long?>, JpaSpecificationExecutor<SysOperLog?>, SysMenuDaoCustom {
    fun deleteByOperIdIn(ids: MutableList<Long?>?)

    @Modifying
    @Query(value = "truncate table sys_oper_log", nativeQuery = true)
    fun cleanOperLog()
}
