package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.common.core.page.TableSupport.buildPageRequest
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode
import edu.kcg.m25w7497.common.utils.sql.SqlUtil.escapeOrderBySql
import edu.kcg.m25w7497.system.dao.SysNoticeDao
import edu.kcg.m25w7497.system.domain.SysNotice
import edu.kcg.m25w7497.system.service.ISysNoticeService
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
 * Notice service layer implementation
 *
 * @since 1.0  2020-12-12
 */
@Transactional(readOnly = true)
@Service
class SysNoticeServiceImpl : ISysNoticeService {
    @Autowired
    private val noticeDao: SysNoticeDao? = null

    /**
     * Query notice information
     *
     * @param noticeId Notice ID
     * @return Notice information
     */
    override fun selectNoticeById(noticeId: Long?): SysNotice? {
        return noticeDao!!.findById(noticeId).orElse(SysNotice())
    }

    /**
     * Query notice list
     *
     * @param req Notice information
     * @return Notice collection
     */
    override fun selectNoticeList(req: SysNotice?): Page<SysNotice?>? {
        val pageDomain = buildPageRequest()
        if (isNotNull(pageDomain.pageNum) && isNotNull(pageDomain.pageSize)) {
            val orderBy = escapeOrderBySql(pageDomain.orderBy)
        }
        val example: Specification<SysNotice?> = object : Specification<SysNotice?> {
            private val serialVersionUID = 1L

            override fun toPredicate(
                root: Root<SysNotice?>,
                query: CriteriaQuery<*>, cb: CriteriaBuilder
            ): Predicate? {
                val list: MutableList<Predicate?> = ArrayList<Predicate?>()
                if (StringUtils.isNoneBlank(req!!.noticeTitle)) {
                    val pre = cb.like(
                        root.get<Any?>("noticeTitle").`as`<String?>(String::class.java),
                        "%" + req.noticeTitle + "%"
                    )
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.noticeType)) {
                    val pre = cb.equal(root.get<Any?>("noticeType").`as`<String?>(String::class.java), req.noticeType)
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.createBy)) {
                    val pre = cb.like(
                        root.get<Any?>("createBy").`as`<String?>(String::class.java),
                        "%" + req.createBy + "%"
                    )
                    list.add(pre)
                }
                if (list.isEmpty()) {
                    return null
                }
                return cb.and(*list.toTypedArray<Predicate?>())
            }
        }
        val pageable: Pageable = PageRequest.of(
            pageDomain.pageNo,
            pageDomain.pageSize!!,
            Sort.Direction.DESC,
            Optional.ofNullable<String?>(pageDomain.orderByColumn).orElse("createTime")
        )
        val page = noticeDao!!.findAll(example, pageable)
        return page
    }

    /**
     * Add notice
     *
     * @param notice Notice information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun insertNotice(notice: SysNotice?): Int {
        notice?.createTime = Date()
        noticeDao!!.save<SysNotice?>(notice)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update notice
     *
     * @param notice Notice information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun updateNotice(notice: SysNotice?): Int {
        noticeDao!!.save<SysNotice?>(notice)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Delete notice object
     *
     * @param noticeId Notice ID
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deleteNoticeById(noticeId: Long?): Int {
        noticeDao!!.deleteById(noticeId)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Batch delete notice information
     *
     * @param noticeIds Notice IDs to delete
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deleteNoticeByIds(noticeIds: Array<Long?>?): Int {
        if (noticeIds == null) return BusinessBizCode.OPTION_SUCCESS.code
        noticeDao!!.deleteByNoticeIdIn(noticeIds.toMutableList())
        return BusinessBizCode.OPTION_SUCCESS.code
    }
}
