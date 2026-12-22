package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.common.core.domain.entity.SysDept
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

/**
 * Department management data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysDeptDao : JpaRepository<SysDept?, Long?>, JpaSpecificationExecutor<SysDept?>, SysDeptDaoCustom {
    fun findByParentIdAndDeptName(parentId: Long?, deptName: String?): MutableList<SysDept?>?

    @Query(
        value = " select count(1) from sys_dept where status = 0 and del_flag = '0' and find_in_set(?1, ancestors) ",
        nativeQuery = true
    )
    fun findNormalChildrenDeptById(deptId: Long?): Int?

    @Query(value = " select count(1) from sys_dept where del_flag = '0' and parent_id=?1 limit 1 ", nativeQuery = true)
    fun hasChildByDeptId(deptId: Long?): Int?

    @Query(value = " select count(1) from sys_user where dept_id = ?1 and del_flag = '0' ", nativeQuery = true)
    fun checkDeptExistUser(deptId: Long?): Int?

    @Query(value = " select * from sys_dept where find_in_set(?1, ancestors) ", nativeQuery = true)
    fun findChildrenDeptById(deptId: Long?): MutableList<SysDept>
}
