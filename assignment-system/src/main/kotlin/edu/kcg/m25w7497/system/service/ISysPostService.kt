package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.system.domain.SysPost
import org.springframework.data.domain.Page

/**
 * Post information service layer
 *
 */
interface ISysPostService {
    /**
     * Query post information collection
     *
     * @param post Post information
     * @return Post list
     */
    fun selectPostList(post: SysPost?): Page<SysPost?>?

    /**
     * Query all posts
     *
     * @return Post list
     */
    fun selectPostAll(): MutableList<SysPost?>?

    /**
     * Query post information by post ID
     *
     * @param postId Post ID
     * @return Role object information
     */
    fun selectPostById(postId: Long?): SysPost?

    /**
     * Get post selection list by user ID
     *
     * @param userId User ID
     * @return Selected post ID list
     */
    fun selectPostListByUserId(userId: Long?): MutableList<Long?>?

    /**
     * Verify post name
     *
     * @param post Post information
     * @return Result
     */
    fun checkPostNameUnique(post: SysPost?): String?

    /**
     * Verify post code
     *
     * @param post Post information
     * @return Result
     */
    fun checkPostCodeUnique(post: SysPost?): String?

    /**
     * Query post usage count by post ID
     *
     * @param postId Post ID
     * @return Result
     */
    fun countUserPostById(postId: Long?): Int

    /**
     * Delete post information
     *
     * @param postId Post ID
     * @return Result
     */
    fun deletePostById(postId: Long?): Int

    /**
     * Batch delete post information
     *
     * @param postIds Post IDs to delete
     * @return Result
     * @throws Exception Exception
     */
    fun deletePostByIds(postIds: Array<Long?>?): Int

    /**
     * Add and save post information
     *
     * @param post Post information
     * @return Result
     */
    fun insertPost(post: SysPost?): Int

    /**
     * Update and save post information
     *
     * @param post Post information
     * @return Result
     */
    fun updatePost(post: SysPost?): Int
}
