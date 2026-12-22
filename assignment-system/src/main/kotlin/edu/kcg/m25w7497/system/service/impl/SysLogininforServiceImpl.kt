package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.common.core.page.TableSupport.buildPageRequest
import edu.kcg.m25w7497.common.utils.DateUtils.parseDate
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode
import edu.kcg.m25w7497.common.utils.sql.SqlUtil.escapeOrderBySql
import edu.kcg.m25w7497.system.dao.SysLogininforDao
import edu.kcg.m25w7497.system.domain.SysLogininfor
import edu.kcg.m25w7497.system.service.ISysLogininforService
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
 * System access log information service layer processing
 *
 * @since 1.0  2020-12-12
 */
@Transactional(readOnly = true)
@Service
class SysLogininforServiceImpl : ISysLogininforService {
    @Autowired
    private val logininforDao: SysLogininforDao? = null

    /**
     * Add system login log
     *
     * @param logininfor Access log object
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun insertLogininfor(logininfor: SysLogininfor?) {
        logininfor?.loginTime = Date()
        logininforDao!!.save<SysLogininfor?>(logininfor)
    }

    /**
     * Query system login log collection
     *
     * @param req Access log object
     * @return Login record collection
     */
    override fun selectLogininforList(req: SysLogininfor?): Page<SysLogininfor?>? {
        val pageDomain = buildPageRequest()
        if (isNotNull(pageDomain.pageNum) && isNotNull(pageDomain.pageSize)) {
            val orderBy = escapeOrderBySql(pageDomain.orderBy)
        }
        val example: Specification<SysLogininfor?> = object : Specification<SysLogininfor?> {
            private val serialVersionUID = 1L

            override fun toPredicate(
                root: Root<SysLogininfor?>,
                query: CriteriaQuery<*>,
                cb: CriteriaBuilder
            ): Predicate? {
                val list: MutableList<Predicate?> = ArrayList<Predicate?>()
                if (StringUtils.isNoneBlank(req!!.ipaddr)) {
                    val pre =
                        cb.like(root.get<Any?>("ipaddr").`as`<String?>(String::class.java), "%" + req.ipaddr + "%")
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.status)) {
                    val pre = cb.equal(root.get<Any?>("status").`as`<String?>(String::class.java), req.status)
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.userName)) {
                    val pre = cb.like(
                        root.get<Any?>("userName").`as`<String?>(String::class.java),
                        "%" + req.userName + "%"
                    )
                    list.add(pre)
                }
                if (null != req.params!!.get("beginTime")) {
                    val pre = cb.greaterThanOrEqualTo<Date?>(
                        root.get<Any?>("loginTime").`as`<Date?>(Date::class.java),
                        parseDate(req.params!!.get("beginTime"))
                    )
                    list.add(pre)
                }
                if (null != req.params!!.get("endTime")) {
                    val pre = cb.lessThanOrEqualTo<Date?>(
                        root.get<Any?>("loginTime").`as`<Date?>(Date::class.java),
                        parseDate(req.params!!.get("endTime"))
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
            Optional.ofNullable<String?>(pageDomain.orderByColumn).orElse("loginTime")
        )
        val page = logininforDao!!.findAll(example, pageable)
        return page
    }

    /**
     * Batch delete system login logs
     *
     * @param infoIds Login log IDs to delete
     * @return
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deleteLogininforByIds(infoIds: Array<Long?>?): Int {
        if (infoIds == null) return BusinessBizCode.OPTION_SUCCESS.code
        logininforDao!!.deleteAllByInfoIdIn(infoIds.toMutableList())
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Clear system login logs
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun cleanLogininfor() {
        logininforDao!!.truncateTable()
    }
}
