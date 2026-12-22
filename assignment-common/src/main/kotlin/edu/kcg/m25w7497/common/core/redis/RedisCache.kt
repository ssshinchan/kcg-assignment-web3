package edu.kcg.m25w7497.common.core.redis

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit

/**
 * Spring Redis utility class
 *
 */
@Component
class RedisCache {
    @Autowired
    var redisTemplate: RedisTemplate<String, Any>? = null

    /**
     * Cache basic objects: Integer, String, entity classes, etc.
     *
     * @param key Cache key
     * @param value Cache value
     */
    fun <T : Any> setCacheObject(key: String, value: T) {
        redisTemplate!!.opsForValue()[key] = value
    }

    /**
     * Cache basic objects: Integer, String, entity classes, etc.
     *
     * @param key Cache key
     * @param value Cache value
     * @param timeout Time
     * @param timeUnit Time granularity
     */
    fun <T : Any> setCacheObject(key: String, value: T, timeout: Int, timeUnit: TimeUnit) {
        redisTemplate!!.opsForValue()[key] = value
        redisTemplate!!.expire(key, timeout.toLong(), timeUnit)
    }

    /**
     * Set expiration time
     *
     * @param key Redis key
     * @param timeout Timeout
     * @param unit Time unit
     * @return true=success; false=failure
     */
    @JvmOverloads
    fun expire(key: String, timeout: Long, unit: TimeUnit = TimeUnit.SECONDS): Boolean {
        return redisTemplate!!.expire(key, timeout, unit) ?: false
    }

    /**
     * Get cached basic object.
     *
     * @param key Cache key
     * @return Data corresponding to cache key
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : Any> getCacheObject(key: String): T? {
        return redisTemplate!!.opsForValue()[key] as? T?
    }

    /**
     * Delete single object
     *
     * @param key
     */
    fun deleteObject(key: String): Boolean {
        return redisTemplate!!.delete(key) ?: false
    }

    /**
     * Delete collection objects
     *
     * @param collection Multiple objects
     * @return
     */
    fun deleteObject(collection: MutableCollection<String>): Long {
        return redisTemplate!!.delete(collection) ?: 0L
    }

    /**
     * Cache List data
     *
     * @param key Cache key
     * @param dataList List data to cache
     * @return Cached object
     */
    fun setCacheList(key: String, dataList: List<Any>): Long {
        val count = redisTemplate!!.opsForList().rightPushAll(key, dataList)
        return count ?: 0L
    }

    /**
     * Get cached list object
     *
     * @param key Cache key
     * @return Data corresponding to cache key
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : Any> getCacheList(key: String): MutableList<T>? {
        return redisTemplate!!.opsForList().range(key, 0, -1) as? MutableList<T>?
    }

    /**
     * Cache Set
     *
     * @param key Cache key
     * @param dataSet Data to cache
     * @return Cached data object
     */
    fun setCacheSet(key: String, dataSet: Set<Any>): Long {
        val count = redisTemplate!!.opsForSet().add(key, dataSet)
        return count ?: 0L
    }

    /**
     * Get cached set
     *
     * @param key
     * @return
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : Any> getCacheSet(key: String): MutableSet<T>? {
        return redisTemplate!!.opsForSet().members(key) as? MutableSet<T>?
    }

    /**
     * Cache Map
     *
     * @param key
     * @param dataMap
     */
    fun <T : Any> setCacheMap(key: String, dataMap: MutableMap<String, T>) {
        redisTemplate!!.opsForHash<String, T>().putAll(key, dataMap)
    }

    /**
     * Get cached Map
     *
     * @param key
     * @return
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : Any> getCacheMap(key: String): MutableMap<String, T> {
        return redisTemplate!!.opsForHash<String, T>().entries(key) as MutableMap<String, T>
    }

    /**
     * Store data in Hash
     *
     * @param key Redis key
     * @param hKey Hash key
     * @param value Value
     */
    fun <T : Any> setCacheMapValue(key: String, hKey: String, value: T) {
        redisTemplate!!.opsForHash<String, T>().put(key, hKey, value)
    }

    /**
     * Get data from Hash
     *
     * @param key Redis key
     * @param hKey Hash key
     * @return Object in Hash
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : Any> getCacheMapValue(key: String, hKey: String): T? {
        return redisTemplate!!.opsForHash<String, T>()[key, hKey]
    }

    /**
     * Get multiple data from Hash
     *
     * @param key Redis key
     * @param hKeys Hash key collection
     * @return Hash object collection
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : Any> getMultiCacheMapValue(key: String, hKeys: MutableCollection<String>): MutableList<T> {
        return redisTemplate!!.opsForHash<String, T>().multiGet(key, hKeys) as MutableList<T>
    }

    /**
     * Get cached basic object list
     *
     * @param pattern String prefix
     * @return Object list
     */
    fun keys(pattern: String): MutableCollection<String> {
        @Suppress("UNCHECKED_CAST")
        return redisTemplate!!.keys(pattern) as? MutableCollection<String> ?: mutableSetOf()
    }

    companion object {
        private const val serialVersionUID = 1L
    }
}
