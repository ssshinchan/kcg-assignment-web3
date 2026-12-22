package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.common.core.domain.entity.SysDictData
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.*

/**
 * Dictionary table data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysDictDataDao : JpaRepository<SysDictData?, Long?>, JpaSpecificationExecutor<SysDictData?> {
    fun findByDictTypeAndDictValue(dictType: String?, dictValue: String?): Optional<SysDictData>

    fun findByDictCodeIn(dictIds: MutableList<Long?>?): MutableList<SysDictData?>?

    fun findByDictTypeAndStatusOrderByDictSortAsc(dictType: String?, status: String?): MutableList<SysDictData?>?

    fun findByDictType(dictType: String?): MutableList<SysDictData?>?

    @Modifying
    @Query(value = "update sys_dict_data set dict_type=?1 where dict_type=?2 ", nativeQuery = true)
    fun updateType(oldDictType: String?, newDictType: String?)
}
