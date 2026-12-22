package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.common.core.domain.entity.SysDictType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository

/**
 * Dictionary table data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysDictTypeDao : JpaRepository<SysDictType?, Long?>, JpaSpecificationExecutor<SysDictType?> {
    fun findByDictType(dictType: String?): MutableList<SysDictType?>?
}
