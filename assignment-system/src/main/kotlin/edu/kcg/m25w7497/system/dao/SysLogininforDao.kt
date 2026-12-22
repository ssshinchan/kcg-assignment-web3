package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.system.domain.SysLogininfor
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

/**
 * System access log information data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysLogininforDao : JpaRepository<SysLogininfor?, Long?>, JpaSpecificationExecutor<SysLogininfor?> {
    fun deleteAllByInfoIdIn(ids: MutableList<Long?>?)

    @Modifying
    @Query(value = "truncate table sys_logininfor", nativeQuery = true)
    fun truncateTable()
}
