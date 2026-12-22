package edu.kcg.m25w7497.framework.interceptor.impl

import com.alibaba.fastjson.JSONObject
import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.core.redis.RedisCache
import edu.kcg.m25w7497.common.filter.RepeatedlyRequestWrapper
import edu.kcg.m25w7497.common.utils.StringUtils.isEmpty
import edu.kcg.m25w7497.common.utils.http.HttpHelper.getBodyString
import edu.kcg.m25w7497.framework.interceptor.RepeatSubmitInterceptor
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit
import javax.servlet.http.HttpServletRequest

/**
 * Determine if request url and data are the same as last time,
 * if same as last time, then it's a duplicate form submission. Valid time is within 10 seconds.
 *
 */
@Component
class SameUrlDataInterceptor : RepeatSubmitInterceptor() {
    val REPEAT_PARAMS: String = "repeatParams"

    val REPEAT_TIME: String = "repeatTime"

    // Token custom identifier
    @Value("\${token.header}")
    private val header: String? = null

    @Autowired
    private val redisCache: RedisCache? = null

    /**
     * Interval time, in seconds, default 10 seconds
     *
     *
     * Two requests with same parameters, if interval time is greater than this parameter, system will not consider as duplicate submission data
     */
    private var intervalTime = 10

    fun setIntervalTime(intervalTime: Int) {
        this.intervalTime = intervalTime
    }

    public override fun isRepeatSubmit(request: HttpServletRequest?): Boolean {
        var nowParams = ""
        if (request is RepeatedlyRequestWrapper) {
            val repeatedlyRequest = request
            nowParams = getBodyString(repeatedlyRequest)
        }

        // Body parameters empty, get Parameter data
        if (isEmpty(nowParams)) {
            nowParams = JSONObject.toJSONString(request!!.getParameterMap())
        }
        val nowDataMap: MutableMap<String?, Any?> = HashMap<String?, Any?>()
        nowDataMap.put(REPEAT_PARAMS, nowParams)
        nowDataMap.put(REPEAT_TIME, System.currentTimeMillis())

        // Request address (as cache key value)
        val url = request!!.getRequestURI()

        // Unique value (use request address if no message header)
        var submitKey = request.getHeader(header)
        if (isEmpty(submitKey)) {
            submitKey = url
        }

        // Unique identifier (specified key + message header)
        val cache_repeat_key = Constants.REPEAT_SUBMIT_KEY + submitKey

        val sessionObj = redisCache!!.getCacheObject<Any>(cache_repeat_key)
        if (sessionObj != null) {
            val sessionMap = sessionObj as MutableMap<String?, Any?>
            if (sessionMap.containsKey(url)) {
                val preDataMap = sessionMap.get(url) as MutableMap<String?, Any?>
                if (compareParams(nowDataMap, preDataMap) && compareTime(nowDataMap, preDataMap)) {
                    return true
                }
            }
        }
        val cacheMap: MutableMap<String?, Any?> = HashMap<String?, Any?>()
        cacheMap.put(url, nowDataMap)
        redisCache!!.setCacheObject(
            cache_repeat_key,
            cacheMap,
            intervalTime,
            TimeUnit.SECONDS
        )
        return false
    }

    /**
     * Determine if parameters are the same
     */
    private fun compareParams(nowMap: MutableMap<String?, Any?>, preMap: MutableMap<String?, Any?>): Boolean {
        val nowParams = nowMap.get(REPEAT_PARAMS) as String
        val preParams = preMap.get(REPEAT_PARAMS) as String?
        return nowParams == preParams
    }

    /**
     * Determine interval time between two requests
     */
    private fun compareTime(nowMap: MutableMap<String?, Any?>, preMap: MutableMap<String?, Any?>): Boolean {
        val time1 = nowMap.get(REPEAT_TIME) as Long
        val time2 = preMap.get(REPEAT_TIME) as Long
        if ((time1 - time2) < (this.intervalTime * 1000)) {
            return true
        }
        return false
    }
}
