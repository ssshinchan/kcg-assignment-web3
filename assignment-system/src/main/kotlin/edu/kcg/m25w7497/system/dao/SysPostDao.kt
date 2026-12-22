package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.system.domain.SysPost
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

/**
 * Post information data layer
 *
 * @since 1.0  2020-12-11
 */
@Repository
interface SysPostDao : JpaRepository<SysPost?, Long?>, JpaSpecificationExecutor<SysPost?>, SysPostDaoCustom {
    fun findByPostName(postName: String?): MutableList<SysPost?>?

    fun findByPostCode(postCode: String?): MutableList<SysPost?>?

    fun deleteByPostIdIn(ids: MutableList<Long?>?)

    @Query(
        value = ("select p.* from sys_post p" +
                "   left join sys_user_post up on up.post_id = p.post_id" +
                "   left join sys_user u on u.user_id = up.user_id" +
                "   where u.user_name = ?1 "), nativeQuery = true
    )
    fun findPostsByUserName(userName: String?): MutableList<SysPost>
}
