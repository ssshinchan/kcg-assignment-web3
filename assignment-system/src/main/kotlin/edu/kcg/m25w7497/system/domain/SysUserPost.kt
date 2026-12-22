package edu.kcg.m25w7497.system.domain

import edu.kcg.m25w7497.system.domain.groupkey.SysUserPostKey
import java.io.Serializable
import javax.persistence.*

/**
 * User and post association sys_user_post
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_user_post")
@IdClass(SysUserPostKey::class)
class SysUserPost : Serializable {
    /**
     * User ID
     */
    @Id
    @Column(name = "user_id")
    var userId: Long? = null

    /**
     * Post ID
     */
    @Id
    @Column(name = "post_id")
    var postId: Long? = null

    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysUserPost) return false

        return userId == other.userId && postId == other.postId
    }

    override fun hashCode(): Int {
        var result = userId?.hashCode() ?: 0
        result = 31 * result + (postId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysUserPost(userId=$userId, postId=$postId)"
    }
}
