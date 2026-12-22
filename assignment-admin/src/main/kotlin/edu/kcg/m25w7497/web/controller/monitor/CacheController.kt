package edu.kcg.m25w7497.web.controller.monitor

import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import org.apache.commons.lang3.StringUtils
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.connection.RedisConnection
import org.springframework.data.redis.core.RedisCallback
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.*
import java.util.function.Consumer

/**
 * Cache monitoring
 *
 */
@RestController
@RequestMapping("/monitor/cache")
class CacheController {
    @Autowired
    private val redisTemplate: RedisTemplate<String?, String?>? = null

    @get:Throws(Exception::class)
    @get:GetMapping
    @get:PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    val info: AjaxResult
        get() {
            val info =
                redisTemplate!!.execute<Any?>(RedisCallback { connection: RedisConnection? -> connection!!.info() } as RedisCallback<Any?>) as Properties?
            val commandStats =
                redisTemplate.execute<Any?>(RedisCallback { connection: RedisConnection? -> connection!!.info("commandstats") } as RedisCallback<Any?>) as Properties?
            val dbSize =
                redisTemplate.execute<Any?>(RedisCallback { connection: RedisConnection? -> connection!!.dbSize() } as RedisCallback<Any?>)

            val result: MutableMap<String?, Any?> = HashMap<String?, Any?>(3)
            result.put("info", info)
            result.put("dbSize", dbSize)

            val pieList: MutableList<MutableMap<String?, String?>?> = ArrayList<MutableMap<String?, String?>?>()
            commandStats!!.stringPropertyNames().forEach(Consumer { key: String? ->
                val data: MutableMap<String?, String?> = HashMap<String?, String?>(2)
                val property = commandStats.getProperty(key)
                data.put("name", StringUtils.removeStart(key, "cmdstat_"))
                data.put("value", StringUtils.substringBetween(property, "calls=", ",usec"))
                pieList.add(data)
            })
            result.put("commandStats", pieList)
            return success(result)
        }
}
