package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.common.core.page.TableSupport.buildPageRequest
import edu.kcg.m25w7497.common.utils.DateUtils.parseDate
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode
import edu.kcg.m25w7497.common.utils.sql.SqlUtil.escapeOrderBySql
import edu.kcg.m25w7497.system.dao.SysOperLogDao
import edu.kcg.m25w7497.system.domain.SysOperLog
import edu.kcg.m25w7497.system.service.ISysOperLogService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*
import java.util.function.Consumer
import javax.persistence.criteria.CriteriaBuilder
import javax.persistence.criteria.CriteriaQuery
import javax.persistence.criteria.Predicate
import javax.persistence.criteria.Root

/**
 * Operation log service layer processing
 *
 * @since 1.0  2020-12-12
 */
@Transactional(readOnly = true)
@Service
class SysOperLogServiceImpl : ISysOperLogService {
    @Autowired
    private val operLogDao: SysOperLogDao? = null

    /**
     * Add operation log
     *
     * @param operLog Operation log object
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun insertOperlog(operLog: SysOperLog?) {
        operLog?.operTime = Date()
        operLogDao!!.save<SysOperLog?>(operLog)
    }

    /**
     * Query system operation log collection
     *
     * @param req Operation log object
     * @return Operation log collection
     */
    override fun selectOperLogList(req: SysOperLog?): Page<SysOperLog?>? {
        val pageDomain = buildPageRequest()
        if (isNotNull(pageDomain.pageNum) && isNotNull(pageDomain.pageSize)) {
            val orderBy = escapeOrderBySql(pageDomain.orderBy)
        }
        val example: Specification<SysOperLog?> = object : Specification<SysOperLog?> {
            private val serialVersionUID = 1L

            override fun toPredicate(
                root: Root<SysOperLog?>,
                query: CriteriaQuery<*>, cb: CriteriaBuilder
            ): Predicate? {
                val list: MutableList<Predicate?> = ArrayList<Predicate?>()
                if (StringUtils.isNoneBlank(req!!.title)) {
                    val pre =
                        cb.like(root.get<Any?>("title").`as`<String?>(String::class.java), "%" + req.title + "%")
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.operName)) {
                    val pre = cb.like(
                        root.get<Any?>("operName").`as`<String?>(String::class.java),
                        "%" + req.operName + "%"
                    )
                    list.add(pre)
                }
                if (null != req.businessType) {
                    val pre = cb.equal(root.get<Any?>("businessType").`as`<Int?>(Int::class.java), req.businessType)
                    list.add(pre)
                }
                if (null != req.businessTypes && req.businessTypes!!.size > 0) {
                    val `in` = cb.`in`<Int?>(root.get<Int?>("businessType"))
                    req.businessTypes!!.forEach { value: Int? -> `in`.value(value) }
                    list.add(`in`)
                }
                if (null != req.status) {
                    val pre = cb.equal(root.get<Any?>("status").`as`<Int?>(Int::class.java), req.status)
                    list.add(pre)
                }
                if (null != req.params!!.get("beginTime")) {
                    val pre = cb.greaterThanOrEqualTo<Date?>(
                        root.get<Any?>("operTime").`as`<Date?>(Date::class.java),
                        parseDate(req.params!!.get("beginTime"))
                    )
                    list.add(pre)
                }
                if (null != req.params!!.get("endTime")) {
                    val pre = cb.lessThanOrEqualTo<Date?>(
                        root.get<Any?>("operTime").`as`<Date?>(Date::class.java),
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
            Optional.ofNullable<String?>(pageDomain.orderByColumn).orElse("operTime")
        )
        val page = operLogDao!!.findAll(example, pageable)
        return page
    }

    /**
     * Batch delete system operation logs
     *
     * @param operIds Operation log IDs to delete
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deleteOperLogByIds(operIds: Array<Long?>?): Int {
        if (operIds == null) return BusinessBizCode.OPTION_SUCCESS.code
        operLogDao!!.deleteByOperIdIn(ArrayList(operIds.toList()))
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Query operation log details
     *
     * @param operId Operation ID
     * @return Operation log object
     */
    override fun selectOperLogById(operId: Long?): SysOperLog? {
        return operLogDao!!.findById(operId).orElse(SysOperLog())
    }

    /**
     * Clear operation logs
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun cleanOperLog() {
        operLogDao!!.cleanOperLog()
    }
}
