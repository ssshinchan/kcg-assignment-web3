package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.common.annotation.DataSource
import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.page.TableSupport.buildPageRequest
import edu.kcg.m25w7497.common.core.redis.RedisCache
import edu.kcg.m25w7497.common.core.text.Convert.toStr
import edu.kcg.m25w7497.common.enums.DataSourceType
import edu.kcg.m25w7497.common.exception.CustomException
import edu.kcg.m25w7497.common.utils.DateUtils.parseDate
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.isNotEmpty
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode
import edu.kcg.m25w7497.common.utils.sql.SqlUtil.escapeOrderBySql
import edu.kcg.m25w7497.system.dao.SysConfigDao
import edu.kcg.m25w7497.system.domain.SysConfig
import edu.kcg.m25w7497.system.service.ISysConfigService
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
 * Parameter configuration service layer implementation
 *
 * @since 1.0  2020-12-11
 */
@Transactional(readOnly = true)
@Service
class SysConfigServiceImpl : ISysConfigService {
    @Autowired
    private val configDao: SysConfigDao? = null

    @Autowired
    private val redisCache: RedisCache? = null

    /**
     * Initialize parameters to cache on project startup
     */
    @PostConstruct
    fun init() {
        @Suppress("UNCHECKED_CAST")
        val configsList: MutableList<SysConfig?> = configDao!!.findAll() as? MutableList<SysConfig?> ?: mutableListOf()
        for (config in configsList) {
            val key = config?.configKey?.let { getCacheKey(it) }
            val value = config?.configValue
            if (key != null && value != null) {
                redisCache!!.setCacheObject(key, value)
            }
        }
    }

    /**
     * Query parameter configuration information
     *
     * @param configId Parameter configuration ID
     * @return Parameter configuration information
     */
    @DataSource(DataSourceType.MASTER)
    override fun selectConfigById(configId: Long?): SysConfig? {
        val config = SysConfig()
        config.configId = configId
        val sysConfig: SysConfig = configDao!!.findById(configId).orElse(SysConfig())!!
        return sysConfig
    }

    /**
     * Query parameter configuration information
     *
     * @param configKey Parameter key
     * @return Parameter key value
     */
    override fun selectConfigByKey(configKey: String?): String? {
        val cacheKey = getCacheKey(configKey) ?: return StringUtils.EMPTY
        val configValue = toStr(redisCache!!.getCacheObject<Any>(cacheKey))
        if (isNotEmpty(configValue)) {
            return configValue
        }
        val byConfigKey = configDao!!.findByConfigKey(configKey)
        if (!byConfigKey.isNullOrEmpty() && isNotNull(byConfigKey[0])) {
            val value = byConfigKey[0]!!.configValue
            if (value != null) {
                redisCache.setCacheObject(getCacheKey(configKey)!!, value)
            }
            return value
        }
        return StringUtils.EMPTY
    }

    /**
     * Query parameter configuration list
     *
     * @param req Parameter configuration information
     * @return Parameter configuration collection
     */
    override fun selectConfigList(req: SysConfig?): Page<SysConfig?>? {
        val pageDomain = buildPageRequest()
        if (isNotNull(pageDomain.pageNum) && isNotNull(pageDomain.pageSize)) {
            val orderBy = escapeOrderBySql(pageDomain.orderBy)
        }
        val example: Specification<SysConfig?> = object : Specification<SysConfig?> {
            private val serialVersionUID = 1L

            override fun toPredicate(
                root: Root<SysConfig?>,
                query: CriteriaQuery<*>, cb: CriteriaBuilder
            ): Predicate? {
                val list: MutableList<Predicate?> = ArrayList<Predicate?>()

                if (null != req!!.configId) {
                    val pre = cb.equal(root.get<Any?>("configId").`as`<Long?>(Long::class.java), req.configId)
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.configName)) {
                    val pre = cb.like(
                        root.get<Any?>("configName").`as`<String?>(String::class.java),
                        "%" + req.configName + "%"
                    )
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.configKey)) {
                    val pre = cb.equal(root.get<Any?>("configKey").`as`<String?>(String::class.java), req.configKey)
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.configValue)) {
                    val pre =
                        cb.equal(root.get<Any?>("configValue").`as`<String?>(String::class.java), req.configValue)
                    list.add(pre)
                }
                if (StringUtils.isNoneBlank(req.configType)) {
                    val pre = cb.equal(root.get<Any?>("configType").`as`<String?>(String::class.java), req.configType)
                    list.add(pre)
                }
                if (null != req.params!!.get("beginTime")) {
                    val pre = cb.greaterThanOrEqualTo<Date?>(
                        root.get<Any?>("createTime").`as`<Date?>(Date::class.java),
                        parseDate(req.params!!.get("beginTime"))
                    )
                    list.add(pre)
                }
                if (null != req.params!!.get("endTime")) {
                    val pre = cb.lessThanOrEqualTo<Date?>(
                        root.get<Any?>("createTime").`as`<Date?>(Date::class.java),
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
            Optional.ofNullable<String?>(pageDomain.orderByColumn).orElse("createTime")
        )
        val page = configDao!!.findAll(example, pageable)
        return page
    }

    /**
     * Add parameter configuration
     *
     * @param config Parameter configuration information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun insertConfig(config: SysConfig?): Int {
        config?.createTime = Date()
        val save = configDao!!.save<SysConfig?>(config)
        if (save != null) {
            val key = config?.configKey?.let { getCacheKey(it) }
            val value = config?.configValue
            if (key != null && value != null) {
                redisCache!!.setCacheObject(key, value)
            }
        }
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update parameter configuration
     *
     * @param config Parameter configuration information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun updateConfig(config: SysConfig?): Int {
        val save = configDao!!.save<SysConfig?>(config)
        if (save != null) {
            val key = config?.configKey?.let { getCacheKey(it) }
            val value = config?.configValue
            if (key != null && value != null) {
                redisCache!!.setCacheObject(key, value)
            }
        }
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Batch delete parameter information
     *
     * @param configIds Parameter IDs to delete
     * @return Result
     */
    @Transactional(readOnly = false, rollbackFor = [Exception::class])
    override fun deleteConfigByIds(configIds: Array<Long?>?): Int {
        if (configIds == null) return BusinessBizCode.OPTION_SUCCESS.code
        for (configId in configIds) {
            val config = selectConfigById(configId)
            if (config != null && UserConstants.YES == config.configType) {
                throw CustomException(String.format("Built-in parameter [%1\$s ] cannot be deleted ", config.configKey))
            }
        }
        @Suppress("UNCHECKED_CAST")
        val sysConfigs = configDao!!.findAllById(configIds.toList()) as? MutableList<SysConfig?> ?: mutableListOf()
        configDao.deleteAll(sysConfigs)
        val keys = redisCache!!.keys(Constants.SYS_CONFIG_KEY + "*")
        redisCache.deleteObject(keys)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Clear cache data
     */
    override fun clearCache() {
        val keys = redisCache!!.keys(Constants.SYS_CONFIG_KEY + "*")
        redisCache.deleteObject(keys)
    }

    /**
     * Verify if parameter key name is unique
     *
     * @param config Parameter configuration information
     * @return Result
     */
    override fun checkConfigKeyUnique(config: SysConfig?): String? {
        if (config == null) return UserConstants.UNIQUE
        val configId = if (isNull(config.configId)) -1L else config.configId
        val byConfigKey = configDao!!.findByConfigKey(config.configKey)
        if (!byConfigKey!!.isEmpty() && isNotNull(byConfigKey[0]) && byConfigKey[0]!!.configId != configId) {
            return UserConstants.NOT_UNIQUE
        }
        return UserConstants.UNIQUE
    }

    /**
     * Set cache key
     *
     * @param configKey Parameter key
     * @return Cache key
     */
    private fun getCacheKey(configKey: String?): String {
        return Constants.SYS_CONFIG_KEY + configKey
    }
}
