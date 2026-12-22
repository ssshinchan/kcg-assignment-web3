package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.system.domain.SysUserPost
import edu.kcg.m25w7497.system.domain.groupkey.SysUserPostKey
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

/**
 * User and post association table data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysUserPostDao : JpaRepository<SysUserPost?, SysUserPostKey?>, JpaSpecificationExecutor<SysUserPost?>,
    SysMenuDaoCustom {
    @Query(value = "select count(1) from sys_user_post where post_id=?1 ", nativeQuery = true)
    fun countUserPostById(postId: Long?): Int?

    fun deleteByUserId(userId: Long?)

    fun deleteByUserIdIn(userId: MutableList<Long?>?): Int?

    fun findByUserId(userId: Long?): MutableList<SysUserPost?>?
}
