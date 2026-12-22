package edu.kcg.m25w7497.common.utils.ip

import com.alibaba.fastjson.JSONObject
import edu.kcg.m25w7497.common.config.AssignmentConfig
import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.utils.StringUtils.isEmpty
import edu.kcg.m25w7497.common.utils.http.HttpUtils.sendGet
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Address utility class
 *
 */
object AddressUtils {
    private val log: Logger = LoggerFactory.getLogger(AddressUtils::class.java)

    // IP address query
    const val IP_URL: String = "http://whois.pconline.com.cn/ipJson.jsp"

    // Unknown address
    const val UNKNOWN: String = "XX XX"

    @JvmStatic
    fun getRealAddressByIP(ip: String?): String {
        var address = UNKNOWN
        // Do not query internal network
        if (ip != null && IpUtils.internalIp(ip)) {
            return "Internal IP"
        }
        if (AssignmentConfig.isAddressEnabled) {
            try {
                val rspStr = sendGet(IP_URL, "ip=" + ip + "&json=true", Constants.GBK)
                if (isEmpty(rspStr)) {
                    log.error("Failed to get geographic location {}", ip)
                    return UNKNOWN
                }
                val obj = JSONObject.parseObject(rspStr)
                val region = obj.getString("pro")
                val city = obj.getString("city")
                return String.format("%s %s", region, city)
            } catch (e: Exception) {
                log.error("Failed to get geographic location {}", ip)
            }
        }
        return address
    }
}
