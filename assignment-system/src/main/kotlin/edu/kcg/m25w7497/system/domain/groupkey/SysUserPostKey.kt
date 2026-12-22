package edu.kcg.m25w7497.system.domain.groupkey

import java.io.Serializable

/**
 * User and post association sys_user_post composite key
 *
 * @since 1.0  2020-12-11
 */
class SysUserPostKey : Serializable {
    /**
     * User ID
     */
    var userId: Long? = null

    /**
     * Post ID
     */
    var postId: Long? = null

    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysUserPostKey) return false

        return userId == other.userId && postId == other.postId
    }

    override fun hashCode(): Int {
        var result = userId?.hashCode() ?: 0
        result = 31 * result + (postId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysUserPostKey(userId=$userId, postId=$postId)"
    }
}
