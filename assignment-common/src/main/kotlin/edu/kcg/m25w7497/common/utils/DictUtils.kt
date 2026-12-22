package edu.kcg.m25w7497.common.utils

import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.core.domain.entity.SysDictData
import edu.kcg.m25w7497.common.core.redis.RedisCache
import edu.kcg.m25w7497.common.utils.spring.SpringUtils

/**
 * Dictionary utility class
 *
 */
object DictUtils {
    /**
     * Separator
     */
    const val SEPARATOR: String = ","

    /**
     * Set dictionary cache
     *
     * @param key Parameter key
     * @param dictDatas Dictionary data list
     */
    fun setDictCache(key: String?, dictDatas: MutableList<SysDictData>?) {
        val redisCache = SpringUtils.getBean(RedisCache::class.java)
        redisCache.setCacheObject(getCacheKey(key), dictDatas ?: mutableListOf())
    }

    /**
     * Get dictionary cache
     *
     * @param key Parameter key
     * @return dictDatas Dictionary data list
     */
    @JvmStatic
    fun getDictCache(key: String?): MutableList<SysDictData>? {
        val redisCache = SpringUtils.getBean(RedisCache::class.java)
        val cacheObj = redisCache.getCacheObject<Any>(getCacheKey(key))
        if (cacheObj != null) {
            @Suppress("UNCHECKED_CAST")
            return cacheObj as? MutableList<SysDictData>
        }
        return null
    }

    /**
     * Get dictionary label by dictionary type and dictionary value
     *
     * @param dictType Dictionary type
     * @param dictValue Dictionary value
     * @return Dictionary label
     */
    fun getDictLabel(dictType: String?, dictValue: String?): String? {
        return getDictLabel(dictType, dictValue, SEPARATOR)
    }

    /**
     * Get dictionary value by dictionary type and dictionary label
     *
     * @param dictType Dictionary type
     * @param dictLabel Dictionary label
     * @return Dictionary value
     */
    fun getDictValue(dictType: String?, dictLabel: String?): String? {
        return getDictValue(dictType, dictLabel, SEPARATOR)
    }

    /**
     * Get dictionary label by dictionary type and dictionary value
     *
     * @param dictType Dictionary type
     * @param dictValue Dictionary value
     * @param separator Separator
     * @return Dictionary label
     */
    @JvmStatic
    fun getDictLabel(dictType: String?, dictValue: String?, separator: String?): String? {
        val propertyString = StringBuilder()
        val datas = getDictCache(dictType)

        if (separator != null && dictValue != null && dictValue.contains(separator) && !datas.isNullOrEmpty()) {
            for (dict in datas) {
                for (value in dictValue.split(separator.toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()) {
                    if (value == dict.dictValue) {
                        propertyString.append(dict.dictLabel).append(separator)
                        break
                    }
                }
            }
            return stripEnd(propertyString.toString(), separator)
        } else if (!datas.isNullOrEmpty()) {
            for (dict in datas) {
                if (dictValue == dict.dictValue) {
                    return dict.dictLabel
                }
            }
        }
        return null
    }

    /**
     * Get dictionary value by dictionary type and dictionary label
     *
     * @param dictType Dictionary type
     * @param dictLabel Dictionary label
     * @param separator Separator
     * @return Dictionary value
     */
    @JvmStatic
    fun getDictValue(dictType: String?, dictLabel: String?, separator: String?): String? {
        val propertyString = StringBuilder()
        val datas = getDictCache(dictType)

        if (separator != null && dictLabel != null && dictLabel.contains(separator) && !datas.isNullOrEmpty()) {
            for (dict in datas) {
                for (label in dictLabel.split(separator.toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()) {
                    if (label == dict.dictLabel) {
                        propertyString.append(dict.dictValue).append(separator)
                        break
                    }
                }
            }
            return stripEnd(propertyString.toString(), separator)
        } else if (!datas.isNullOrEmpty()) {
            for (dict in datas) {
                if (dictLabel == dict.dictLabel) {
                    return dict.dictValue
                }
            }
        }
        return null
    }

    /**
     * Clear dictionary cache
     */
    @JvmStatic
    fun clearDictCache() {
        val redisCache = SpringUtils.getBean(RedisCache::class.java)
        val keys = redisCache.keys(Constants.SYS_DICT_KEY + "*")
        redisCache.deleteObject(keys.toMutableList())
    }

    /**
     * Set cache key
     *
     * @param configKey Parameter key
     * @return Cache key
     */
    fun getCacheKey(configKey: String?): String {
        return Constants.SYS_DICT_KEY + configKey
    }

    /**
     * Remove specified character from end of string
     */
    private fun stripEnd(str: String, separator: String?): String? {
        if (str.isEmpty() || separator.isNullOrEmpty()) {
            return str
        }
        return if (str.endsWith(separator)) str.substring(0, str.length - separator.length) else str
    }
}
