package edu.kcg.m25w7497.common.utils.sign

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.security.MessageDigest

/**
 * MD5 encryption method
 *
 */
object Md5Utils {
    private val log: Logger = LoggerFactory.getLogger(Md5Utils::class.java)

    private fun md5(s: String): ByteArray? {
        val algorithm: MessageDigest
        try {
            algorithm = MessageDigest.getInstance("MD5")
            algorithm.reset()
            algorithm.update(s.toByteArray(charset("UTF-8")))
            val messageDigest = algorithm.digest()
            return messageDigest
        } catch (e: Exception) {
            log.error("MD5 Error...", e)
        }
        return null
    }

    private fun toHex(hash: ByteArray?): String? {
        if (hash == null) {
            return null
        }
        val buf = StringBuffer(hash.size * 2)
        var i: Int

        i = 0
        while (i < hash.size) {
            if ((hash[i].toInt() and 0xff) < 0x10) {
                buf.append("0")
            }
            buf.append((hash[i].toInt() and 0xff).toString(16))
            i++
        }
        return buf.toString()
    }

    fun hash(s: String): String? {
        try {
            return String(toHex(md5(s))!!.toByteArray(charset("UTF-8")), charset("UTF-8"))
        } catch (e: Exception) {
            log.error("not supported charset...{}", e)
            return s
        }
    }
}
