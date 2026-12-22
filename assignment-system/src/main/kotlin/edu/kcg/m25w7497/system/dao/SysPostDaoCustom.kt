package edu.kcg.m25w7497.system.dao

/**
 * Post information data layer
 *
 * @since 1.0  2020-12-11
 */
interface SysPostDaoCustom {
    fun findPostListByUserId(userId: Long?): MutableList<Long?>?
}
