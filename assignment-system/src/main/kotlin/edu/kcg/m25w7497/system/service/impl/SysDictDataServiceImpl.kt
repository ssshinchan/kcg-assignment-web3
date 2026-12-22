package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.common.core.domain.entity.SysDictData
import edu.kcg.m25w7497.common.core.page.TableSupport.buildPageRequest
import edu.kcg.m25w7497.common.utils.DictUtils.clearDictCache
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode
import edu.kcg.m25w7497.common.utils.sql.SqlUtil.escapeOrderBySql
import edu.kcg.m25w7497.system.dao.SysDictDataDao
import edu.kcg.m25w7497.system.service.ISysDictDataService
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
 * Dictionary service layer processing
 *
 * @since 1.0  2020-12-11
 */
@Transactional(readOnly = true)
@Service
class SysDictDataServiceImpl : ISysDictDataService {
    @Autowired
    private val dictDataDao: SysDictDataDao? = null

    /**
     * Query dictionary data by condition with pagination
     *
     * @param req Dictionary data information
     * @return Dictionary data collection information
     */
    override fun selectDictDataList(req: SysDictData?): Page<SysDictData?>? {
        val pageDomain = buildPageRequest()
        if (isNotNull(pageDomain.pageNum) && isNotNull(pageDomain.pageSize)) {
            val orderBy = escapeOrderBySql(pageDomain.orderBy)
        }
        val example: Specification<SysDictData?> = object : Specification<SysDictData?> {
            private val serialVersionUID = 1L

            override fun toPredicate(
                root: Root<SysDictData?>,
                query: CriteriaQuery<*>, cb: CriteriaBuilder
            ): Predicate? {
                val list: MutableList<Predicate?> = ArrayList<Predicate?>()
                if (StringUtils.isNoneBlank(req!!.dictLabel)) {
                    val pre = cb.like(
                        root.get<Any?>("dictLabel").`as`<String?>(String::class.java),
                        "%" + req.dictLabel + "%"
                    )
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.dictType)) {
                    val pre = cb.equal(root.get<Any?>("dictType").`as`<String?>(String::class.java), req.dictType)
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
        val pageable: Pageable = PageRequest.of(
            pageDomain.pageNo,
            pageDomain.pageSize!!,
            Sort.Direction.DESC,
            Optional.ofNullable<String?>(pageDomain.orderByColumn).orElse("createTime")
        )
        val page = dictDataDao!!.findAll(example, pageable)
        return page
    }

    /**
     * Query dictionary data information by dictionary type and key value
     *
     * @param dictType  Dictionary type
     * @param dictValue Dictionary key value
     * @return Dictionary label
     */
    override fun selectDictLabel(dictType: String?, dictValue: String?): String? {
        val sysDictData = dictDataDao!!.findByDictTypeAndDictValue(dictType, dictValue).orElse(SysDictData())
        return sysDictData.dictLabel
    }

    /**
     * Query information by dictionary data ID
     *
     * @param dictCode Dictionary data ID
     * @return Dictionary data
     */
    override fun selectDictDataById(dictCode: Long?): SysDictData? {
        val sysDictData: SysDictData = dictDataDao!!.findById(dictCode).orElse(SysDictData())!!
        return sysDictData
    }

    /**
     * Batch delete dictionary data information
     *
     * @param dictCodes Dictionary data IDs to delete
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deleteDictDataByIds(dictCodes: Array<Long?>?): Int {
        if (dictCodes == null) return BusinessBizCode.OPTION_SUCCESS.code
        val sysDictDataList = dictDataDao!!.findByDictCodeIn(dictCodes.toMutableList())
        dictDataDao.deleteAll(sysDictDataList)
        clearDictCache()
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Add and save dictionary data information
     *
     * @param dictData Dictionary data information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun insertDictData(dictData: SysDictData?): Int {
        dictData?.createTime = Date()
        val save = dictDataDao!!.save<SysDictData?>(dictData)
        if (null != save) {
            clearDictCache()
        }
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update and save dictionary data information
     *
     * @param dictData Dictionary data information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun updateDictData(dictData: SysDictData?): Int {
        val save = dictDataDao!!.save<SysDictData?>(dictData)
        if (null != save) {
            clearDictCache()
        }
        return BusinessBizCode.OPTION_SUCCESS.code
    }
}
