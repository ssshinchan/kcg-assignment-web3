package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.common.core.domain.entity.SysMenu
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository


/**
 * Menu table data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysMenuDao : JpaRepository<SysMenu?, Long?>, JpaSpecificationExecutor<SysMenu?>, SysMenuDaoCustom {
    @Query(value = " select count(1) from sys_menu where parent_id =?1   ", nativeQuery = true)
    fun hasChildByMenuId(menuId: Long?): Int?

    fun findByMenuNameAndParentId(menuName: String?, parentId: Long?): MutableList<SysMenu?>?
}
