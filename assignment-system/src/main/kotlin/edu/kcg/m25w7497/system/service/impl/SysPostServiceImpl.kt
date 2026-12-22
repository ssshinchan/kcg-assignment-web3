package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.page.TableSupport.buildPageRequest
import edu.kcg.m25w7497.common.exception.CustomException
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode
import edu.kcg.m25w7497.common.utils.sql.SqlUtil.escapeOrderBySql
import edu.kcg.m25w7497.system.dao.SysPostDao
import edu.kcg.m25w7497.system.dao.SysUserPostDao
import edu.kcg.m25w7497.system.domain.SysPost
import edu.kcg.m25w7497.system.service.ISysPostService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*
import javax.persistence.criteria.CriteriaBuilder
import javax.persistence.criteria.CriteriaQuery
import javax.persistence.criteria.Predicate
import javax.persistence.criteria.Root

/**
 * Post information service layer processing
 *
 * @since 1.0  2020-12-12
 */
@Transactional(readOnly = true)
@Service
class SysPostServiceImpl : ISysPostService {
    @Autowired
    private val postDao: SysPostDao? = null

    @Autowired
    private val userPostDao: SysUserPostDao? = null

    /**
     * Query post information collection
     *
     * @param req Post information
     * @return Post information collection
     */
    override fun selectPostList(req: SysPost?): Page<SysPost?>? {
        val example: Specification<SysPost?> = object : Specification<SysPost?> {
            private val serialVersionUID = 1L

            override fun toPredicate(root: Root<SysPost?>, query: CriteriaQuery<*>, cb: CriteriaBuilder): Predicate? {
                val list: MutableList<Predicate?> = ArrayList<Predicate?>()
                if (StringUtils.isNoneBlank(req!!.postCode)) {
                    val pre = cb.like(
                        root.get<Any?>("postCode").`as`<String?>(String::class.java),
                        "%" + req.postCode + "%"
                    )
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.postName)) {
                    val pre = cb.like(
                        root.get<Any?>("postName").`as`<String?>(String::class.java),
                        "%" + req.postName + "%"
                    )
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.status)) {
                    val pre = cb.equal(root.get<Any?>("status").`as`<String?>(String::class.java), req.status)
                    list.add(pre)
                }
                if (list.isEmpty()) {
                    return null
                }
                return cb.and(*list.toTypedArray<Predicate?>())
            }
        }
        val pageDomain = buildPageRequest()
        if (isNotNull(pageDomain.pageNum) && isNotNull(pageDomain.pageSize)) {
            val orderBy = escapeOrderBySql(pageDomain.orderBy)
        }
        val pageable: Pageable = PageRequest.of(
            pageDomain.pageNo,
            pageDomain.pageSize!!,
            Sort.Direction.ASC,
            Optional.ofNullable<String?>(pageDomain.orderByColumn).orElse("postSort")
        )
        val page = postDao!!.findAll(example, pageable)
        return page
    }

    /**
     * Query all posts
     *
     * @return Post list
     */
    override fun selectPostAll(): MutableList<SysPost?>? {
        return postDao!!.findAll()
    }

    /**
     * Query post information by post ID
     *
     * @param postId Post ID
     * @return Role object information
     */
    override fun selectPostById(postId: Long?): SysPost? {
        return postDao!!.findById(postId).orElse(SysPost())
    }

    /**
     * Get post selection list by user ID
     *
     * @param userId User ID
     * @return Selected post ID list
     */
    override fun selectPostListByUserId(userId: Long?): MutableList<Long?>? {
        val ids = postDao!!.findPostListByUserId(userId)
        return ids
    }

    /**
     * Verify post name is unique
     *
     * @param post Post information
     * @return Result
     */
    override fun checkPostNameUnique(post: SysPost?): String? {
        if (post == null) return UserConstants.UNIQUE
        val postId = if (isNull(post.postId)) -1L else post.postId
        val posts = postDao!!.findByPostName(post.postName)
        if (!posts.isNullOrEmpty() && posts[0]?.postId != postId) {
            return UserConstants.NOT_UNIQUE
        }
        return UserConstants.UNIQUE
    }

    /**
     * Verify post code is unique
     *
     * @param post Post information
     * @return Result
     */
    override fun checkPostCodeUnique(post: SysPost?): String? {
        if (post == null) return UserConstants.UNIQUE
        val postId = if (isNull(post.postId)) -1L else post.postId
        val posts = postDao!!.findByPostCode(post.postName)
        if (!posts.isNullOrEmpty() && posts[0]?.postId != postId) {
            return UserConstants.NOT_UNIQUE
        }
        return UserConstants.UNIQUE
    }

    /**
     * Query post usage count by post ID
     *
     * @param postId Post ID
     * @return Result
     */
    override fun countUserPostById(postId: Long?): Int {
        return userPostDao!!.countUserPostById(postId)!!
    }

    /**
     * Delete post information
     *
     * @param postId Post ID
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deletePostById(postId: Long?): Int {
        postDao!!.deleteById(postId)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Batch delete post information
     *
     * @param postIds Post IDs to delete
     * @return Result
     * @throws Exception Exception
     */
    @Transactional(readOnly = false, rollbackFor = [Exception::class])
    override fun deletePostByIds(postIds: Array<Long?>?): Int {
        if (postIds == null) return BusinessBizCode.OPTION_SUCCESS.code
        for (postId in postIds) {
            val post = selectPostById(postId)
            if (countUserPostById(postId) > 0) {
                throw CustomException(String.format("%1\$s has been assigned, cannot be deleted", post?.postName))
            }
        }
        postDao!!.deleteByPostIdIn(postIds.toMutableList())
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Add and save post information
     *
     * @param post Post information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun insertPost(post: SysPost?): Int {
        post?.createTime = Date()
        postDao!!.save<SysPost?>(post)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update and save post information
     *
     * @param post Post information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun updatePost(post: SysPost?): Int {
        postDao!!.save<SysPost?>(post)
        return BusinessBizCode.OPTION_SUCCESS.code
    }
}
