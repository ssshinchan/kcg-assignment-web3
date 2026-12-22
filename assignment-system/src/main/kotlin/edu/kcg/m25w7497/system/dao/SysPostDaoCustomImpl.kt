package edu.kcg.m25w7497.system.dao

import javax.persistence.EntityManager
import javax.persistence.PersistenceContext

/**
 * Post information data layer
 *
 * @since 1.0  2020-12-11
 */
class SysPostDaoCustomImpl : SysPostDaoCustom {
    @PersistenceContext
    private val entityManager: EntityManager? = null

    override fun findPostListByUserId(userId: Long?): MutableList<Long?>? {
        val params: MutableList<Any?> = ArrayList<Any?>()
        val sql = StringBuilder()
        sql.append(" select p.post_id ")
        sql.append(" from sys_post p ")
        sql.append(" left join sys_user_post up on up.post_id = p.post_id ")
        sql.append(" left join sys_user u on u.user_id = up.user_id ")
        sql.append(" where u.user_id = ? ")
        params.add(userId)
        val contentQuery = entityManager!!.createNativeQuery(sql.toString())
        for (i in params.indices) {
            contentQuery.setParameter(i + 1, params.get(i))
        }
        @Suppress("UNCHECKED_CAST")
        val results: MutableList<Long?>? = contentQuery.resultList as? MutableList<Long?>?
        return results
    }
}
