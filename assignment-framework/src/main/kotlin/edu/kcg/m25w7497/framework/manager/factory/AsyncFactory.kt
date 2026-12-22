package edu.kcg.m25w7497.framework.manager.factory

import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.utils.LogUtils.getBlock
import edu.kcg.m25w7497.common.utils.ServletUtils.request
import edu.kcg.m25w7497.common.utils.ip.AddressUtils.getRealAddressByIP
import edu.kcg.m25w7497.common.utils.ip.IpUtils.getIpAddr
import edu.kcg.m25w7497.common.utils.spring.SpringUtils
import edu.kcg.m25w7497.system.domain.SysLogininfor
import edu.kcg.m25w7497.system.domain.SysOperLog
import edu.kcg.m25w7497.system.service.ISysLogininforService
import edu.kcg.m25w7497.system.service.ISysOperLogService
import eu.bitwalker.useragentutils.UserAgent
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.*

/**
 * Async factory (for producing tasks)
 *
 */
object AsyncFactory {
    private val sys_user_logger: Logger = LoggerFactory.getLogger("sys-user")

    /**
     * Record login information
     *
     * @param username Username
     * @param status Status
     * @param message Message
     * @param args List
     * @return Task
     */
    @JvmStatic
    fun recordLogininfor(
        username: String?, status: String?, message: String?,
        vararg args: Any?
    ): TimerTask {
        val userAgent = UserAgent.parseUserAgentString(request.getHeader("User-Agent"))
        val ip = getIpAddr(request)
        return object : TimerTask() {
            override fun run() {
                val address = getRealAddressByIP(ip)
                val s = StringBuilder()
                s.append(getBlock(ip))
                s.append(address)
                s.append(getBlock(username))
                s.append(getBlock(status))
                s.append(getBlock(message))
                // Print info to log
                sys_user_logger.info(s.toString(), *args)
                // Get client operating system
                val os = userAgent.getOperatingSystem().getName()
                // Get client browser
                val browser = userAgent.getBrowser().getName()
                // Wrap object
                val logininfor = SysLogininfor()
                logininfor.userName = username
                logininfor.ipaddr = ip
                logininfor.loginLocation = address
                logininfor.browser = browser
                logininfor.os = os
                logininfor.msg = message
                // Log status
                if (Constants.LOGIN_SUCCESS == status || Constants.LOGOUT == status) {
                    logininfor.status = Constants.SUCCESS
                } else if (Constants.LOGIN_FAIL == status) {
                    logininfor.status = Constants.FAIL
                }
                // Insert data
                SpringUtils.getBean(ISysLogininforService::class.java).insertLogininfor(logininfor)
            }
        }
    }

    /**
     * Operation log record
     *
     * @param operLog Operation log information
     * @return Task
     */
    fun recordOper(operLog: SysOperLog): TimerTask {
        return object : TimerTask() {
            override fun run() {
                // Remote query operation location
                operLog.operLocation = getRealAddressByIP(operLog.operIp)
                SpringUtils.getBean(ISysOperLogService::class.java).insertOperlog(operLog)
            }
        }
    }
}
