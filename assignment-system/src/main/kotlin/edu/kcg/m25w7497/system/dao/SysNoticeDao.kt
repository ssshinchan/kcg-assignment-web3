package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.system.domain.SysNotice
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository


/**
 * Notice announcement table data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysNoticeDao : JpaRepository<SysNotice?, Long?>, JpaSpecificationExecutor<SysNotice?>, SysMenuDaoCustom {
    fun deleteByNoticeIdIn(ids: MutableList<Long?>?)
}
