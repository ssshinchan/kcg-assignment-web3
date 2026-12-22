package edu.kcg.m25w7497.common.utils.ip

import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.common.utils.html.EscapeUtil.clean
import java.net.InetAddress
import java.net.UnknownHostException
import javax.servlet.http.HttpServletRequest

/**
 * IP address utility methods
 *
 */
object IpUtils {
    @JvmStatic
    fun getIpAddr(request: HttpServletRequest?): String? {
        if (request == null) {
            return "unknown"
        }
        var ip = request.getHeader("x-forwarded-for")
        if (ip == null || ip.length == 0 || "unknown".equals(ip, ignoreCase = true)) {
            ip = request.getHeader("Proxy-Client-IP")
        }
        if (ip == null || ip.length == 0 || "unknown".equals(ip, ignoreCase = true)) {
            ip = request.getHeader("X-Forwarded-For")
        }
        if (ip == null || ip.length == 0 || "unknown".equals(ip, ignoreCase = true)) {
            ip = request.getHeader("WL-Proxy-Client-IP")
        }
        if (ip == null || ip.length == 0 || "unknown".equals(ip, ignoreCase = true)) {
            ip = request.getHeader("X-Real-IP")
        }

        if (ip == null || ip.length == 0 || "unknown".equals(ip, ignoreCase = true)) {
            ip = request.getRemoteAddr()
        }
        return if ("0:0:0:0:0:0:0:1" == ip) "127.0.0.1" else clean(ip)
    }

    fun internalIp(ip: String): Boolean {
        val addr = textToNumericFormatV4(ip)
        return internalIp(addr) || "127.0.0.1" == ip
    }

    private fun internalIp(addr: ByteArray?): Boolean {
        if (isNull(addr) || addr!!.size < 2) {
            return true
        }
        val b0 = addr[0]
        val b1 = addr[1]
        // 10.x.x.x/8
        val SECTION_1: Byte = 0x0A
        // 172.16.x.x/12
        val SECTION_2 = 0xAC.toByte()
        val SECTION_3 = 0x10.toByte()
        val SECTION_4 = 0x1F.toByte()
        // 192.168.x.x/16
        val SECTION_5 = 0xC0.toByte()
        val SECTION_6 = 0xA8.toByte()
        when (b0) {
            SECTION_1 -> return true
            SECTION_2 -> {
                if (b1 >= SECTION_3 && b1 <= SECTION_4) {
                    return true
                }
                when (b1) {
                    SECTION_6 -> return true
                }
                return false
            }

            SECTION_5 -> {
                when (b1) {
                    SECTION_6 -> return true
                }
                return false
            }

            else -> return false
        }
    }

    /**
     * Convert IPv4 address to bytes
     *
     * @param text IPv4 address
     * @return byte array
     */
    fun textToNumericFormatV4(text: String): ByteArray? {
        if (text.length == 0) {
            return null
        }

        val bytes = ByteArray(4)
        val elements: Array<String?> = text.split("\\.".toRegex()).toTypedArray()
        try {
            var l: Long
            var i: Int
            when (elements.size) {
                1 -> {
                    l = elements[0]!!.toLong()
                    if ((l < 0L) || (l > 4294967295L)) {
                        return null
                    }
                    bytes[0] = (l shr 24 and 0xFFL).toInt().toByte()
                    bytes[1] = ((l and 0xFFFFFFL) shr 16 and 0xFFL).toInt().toByte()
                    bytes[2] = ((l and 0xFFFFL) shr 8 and 0xFFL).toInt().toByte()
                    bytes[3] = (l and 0xFFL).toInt().toByte()
                }

                2 -> {
                    l = elements[0]!!.toInt().toLong()
                    if ((l < 0L) || (l > 255L)) {
                        return null
                    }
                    bytes[0] = (l and 0xFFL).toInt().toByte()
                    l = elements[1]!!.toInt().toLong()
                    if ((l < 0L) || (l > 16777215L)) {
                        return null
                    }
                    bytes[1] = (l shr 16 and 0xFFL).toInt().toByte()
                    bytes[2] = ((l and 0xFFFFL) shr 8 and 0xFFL).toInt().toByte()
                    bytes[3] = (l and 0xFFL).toInt().toByte()
                }

                3 -> {
                    i = 0
                    while (i < 2) {
                        l = elements[i]!!.toInt().toLong()
                        if ((l < 0L) || (l > 255L)) {
                            return null
                        }
                        bytes[i] = (l and 0xFFL).toInt().toByte()
                        ++i
                    }
                    l = elements[2]!!.toInt().toLong()
                    if ((l < 0L) || (l > 65535L)) {
                        return null
                    }
                    bytes[2] = (l shr 8 and 0xFFL).toInt().toByte()
                    bytes[3] = (l and 0xFFL).toInt().toByte()
                }

                4 -> {
                    i = 0
                    while (i < 4) {
                        l = elements[i]!!.toInt().toLong()
                        if ((l < 0L) || (l > 255L)) {
                            return null
                        }
                        bytes[i] = (l and 0xFFL).toInt().toByte()
                        ++i
                    }
                }

                else -> return null
            }
        } catch (e: NumberFormatException) {
            return null
        }
        return bytes
    }

    @JvmStatic
    val hostIp: String?
        get() {
            try {
                return InetAddress.getLocalHost().getHostAddress()
            } catch (e: UnknownHostException) {
            }
            return "127.0.0.1"
        }

    @JvmStatic
    val hostName: String?
        get() {
            try {
                return InetAddress.getLocalHost().getHostName()
            } catch (e: UnknownHostException) {
            }
            return "Unknown"
        }
}