package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.domain.entity.SysDictData
import edu.kcg.m25w7497.common.core.domain.entity.SysDictType
import edu.kcg.m25w7497.common.core.page.PageDomain
import edu.kcg.m25w7497.common.core.page.TableSupport.buildPageRequest
import edu.kcg.m25w7497.common.exception.CustomException
import edu.kcg.m25w7497.common.utils.DictUtils.clearDictCache
import edu.kcg.m25w7497.common.utils.DictUtils.getDictCache
import edu.kcg.m25w7497.common.utils.DictUtils.setDictCache
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.isNotEmpty
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode
import edu.kcg.m25w7497.common.utils.sql.SqlUtil.escapeOrderBySql
import edu.kcg.m25w7497.system.dao.SysDictDataDao
import edu.kcg.m25w7497.system.dao.SysDictTypeDao
import edu.kcg.m25w7497.system.service.ISysDictTypeService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*
import javax.annotation.PostConstruct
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
class SysDictTypeServiceImpl : ISysDictTypeService {
    @Autowired
    private val dictTypeDao: SysDictTypeDao? = null

    @Autowired
    private val dictDataDao: SysDictDataDao? = null

    /**
     * Initialize dictionary to cache on project startup
     */
    @PostConstruct
    fun init() {
        @Suppress("UNCHECKED_CAST")
        val dictTypeList: MutableList<SysDictType?> = dictTypeDao!!.findAll() as? MutableList<SysDictType?> ?: mutableListOf()
        for (dictType in dictTypeList) {
            val dictDatas = dictDataDao!!.findByDictTypeAndStatusOrderByDictSortAsc(dictType?.dictType, "0")
            setDictCache(dictType?.dictType, dictDatas?.filterNotNull()?.toMutableList())
        }
    }

    /**
     * Query dictionary types by condition with pagination
     *
     * @param req Dictionary type information
     * @return Dictionary type collection information
     */
    override fun selectDictTypeList(req: SysDictType?): Page<SysDictType?>? {
        val pageDomain = buildPageRequest()
        if (isNotNull(pageDomain.pageNum) && isNotNull(pageDomain.pageSize)) {
            val orderBy = escapeOrderBySql(pageDomain.orderBy)
        }
        val example: Specification<SysDictType?> = object : Specification<SysDictType?> {
            private val serialVersionUID = 1L

            override fun toPredicate(
                root: Root<SysDictType?>,
                query: CriteriaQuery<*>, cb: CriteriaBuilder
            ): Predicate? {
                val list: MutableList<Predicate?> = ArrayList<Predicate?>()
                if (StringUtils.isNoneBlank(req!!.dictName)) {
                    val pre = cb.like(
                        root.get<Any?>("dictName").`as`<String?>(String::class.java),
                        "%" + req.dictName + "%"
                    )
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.dictType)) {
                    val pre = cb.like(
                        root.get<Any?>("dictType").`as`<String?>(String::class.java),
                        "%" + req.dictType + "%"
                    )
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.status)) {
                    val pre = cb.equal(root.get<Any?>("status").`as`<String?>(String::class.java), req.status)
                    list.add(pre)
                }
                if (null != req.params!!.get("beginTime")) {
                    val pre = cb.greaterThanOrEqualTo<Date?>(
                        root.get<Any?>("createTime").`as`<Date?>(Date::class.java),
                        req.params!!.get("beginTime") as Date?
                    )
                    list.add(pre)
                }
                if (null != req.params!!.get("endTime")) {
                    val pre = cb.lessThanOrEqualTo<Date?>(
                        root.get<Any?>("createTime").`as`<Date?>(Date::class.java),
                        req.params!!.get("endTime") as Date?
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
            Optional.ofNullable<Int?>(pageDomain.pageSize).orElse(PageDomain.DEFAULT_PAGE_SIZE),
            Sort.Direction.DESC,
            Optional.ofNullable<String?>(pageDomain.orderByColumn).orElse("createTime")
        )
        val page = dictTypeDao!!.findAll(example, pageable)
        return page
    }

    /**
     * Query all dictionary types
     *
     * @return Dictionary type collection information
     */
    override fun selectDictTypeAll(): MutableList<SysDictType?>? {
        return dictTypeDao!!.findAll()
    }

    /**
     * Query dictionary data by dictionary type
     *
     * @param dictType Dictionary type
     * @return Dictionary data collection information
     */
    override fun selectDictDataByType(dictType: String?): MutableList<SysDictData?>? {
        var dictDatas: MutableList<SysDictData>? = getDictCache(dictType)
        if (isNotEmpty(dictDatas)) {
            return dictDatas?.map { it }?.toMutableList()
        }
        dictDatas = dictDataDao!!.findByDictTypeAndStatusOrderByDictSortAsc(dictType, "0")?.filterNotNull()?.toMutableList()
        if (isNotEmpty(dictDatas)) {
            setDictCache(dictType, dictDatas!!)
            return dictDatas.map { it }?.toMutableList()
        }
        return null
    }

    /**
     * Query information by dictionary type ID
     *
     * @param dictId Dictionary type ID
     * @return Dictionary type
     */
    override fun selectDictTypeById(dictId: Long?): SysDictType? {
        return dictTypeDao!!.findById(dictId).orElse(SysDictType())
    }

    /**
     * Query information by dictionary type
     *
     * @param dictType Dictionary type
     * @return Dictionary type
     */
    override fun selectDictTypeByType(dictType: String?): SysDictType? {
        val sysDictType = dictTypeDao!!.findByDictType(dictType)!!.get(0)
        return sysDictType
    }

    /**
     * Batch delete dictionary type information
     *
     * @param dictIds Dictionary IDs to delete
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deleteDictTypeByIds(dictIds: Array<Long?>?): Int {
        if (dictIds == null) return BusinessBizCode.OPTION_SUCCESS.code
        for (dictId in dictIds) {
            val dictType = selectDictTypeById(dictId)
            val size = dictDataDao!!.findByDictType(dictType?.dictType)?.size ?: 0
            if (size > 0) {
                throw CustomException(String.format("%1\$s has been assigned, cannot be deleted", dictType?.dictName))
            }
        }
        val allById = dictTypeDao!!.findAllById(dictIds.toList())
        dictTypeDao.deleteInBatch(allById)
        clearDictCache()
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Clear cache data
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun clearCache() {
        clearDictCache()
    }

    /**
     * Add and save dictionary type information
     *
     * @param dictType Dictionary type information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun insertDictType(dictType: SysDictType?): Int {
        dictType?.createTime = Date()
        val save = dictTypeDao!!.save<SysDictType?>(dictType)
        if (null != save) {
            clearDictCache()
        }
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update and save dictionary type information
     *
     * @param dictType Dictionary type information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun updateDictType(dictType: SysDictType?): Int {
        val oldDict: SysDictType = dictTypeDao!!.findById(dictType?.dictId).orElse(SysDictType())!!
        dictDataDao!!.updateType(oldDict.dictType, dictType?.dictType)
        val save = dictTypeDao.save<SysDictType?>(dictType)
        if (null != save) {
            clearDictCache()
        }
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Verify if dictionary type name is unique
     *
     * @param dict Dictionary type
     * @return Result
     */
    override fun checkDictTypeUnique(dict: SysDictType?): String? {
        if (dict == null) return UserConstants.UNIQUE
        val dictId = if (isNull(dict.dictId)) -1L else dict.dictId
        val sysDictTypes = dictTypeDao!!.findByDictType(dict.dictType)
        if (!sysDictTypes.isNullOrEmpty() && sysDictTypes[0]?.dictId != dictId) {
            return UserConstants.NOT_UNIQUE
        }
        return UserConstants.UNIQUE
    }
}
