package edu.kcg.m25w7497.framework.aspectj

import com.alibaba.fastjson.JSON
import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.core.domain.model.LoginUser
import edu.kcg.m25w7497.common.enums.BusinessStatus
import edu.kcg.m25w7497.common.enums.HttpMethod
import edu.kcg.m25w7497.common.utils.ServletUtils.request
import edu.kcg.m25w7497.common.utils.StringUtils.substring
import edu.kcg.m25w7497.common.utils.ip.IpUtils.getIpAddr
import edu.kcg.m25w7497.common.utils.spring.SpringUtils
import edu.kcg.m25w7497.framework.manager.AsyncManager
import edu.kcg.m25w7497.framework.manager.factory.AsyncFactory
import edu.kcg.m25w7497.framework.web.service.TokenService
import edu.kcg.m25w7497.system.domain.SysOperLog
import org.aspectj.lang.JoinPoint
import org.aspectj.lang.annotation.AfterReturning
import org.aspectj.lang.annotation.AfterThrowing
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Pointcut
import org.aspectj.lang.reflect.MethodSignature
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.servlet.HandlerMapping
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse

/**
 * Operation log recording processing
 *
 */
@Aspect
@Component
class LogAspect {
    // Configure weave point
    @Pointcut("@annotation(edu.kcg.m25w7497.common.annotation.Log)")
    fun logPointCut() {
    }

    /**
     * Execute after request processing completes
     *
     * @param joinPoint Join point
     */
    @AfterReturning(pointcut = "logPointCut()", returning = "jsonResult")
    fun doAfterReturning(joinPoint: JoinPoint, jsonResult: Any?) {
        handleLog(joinPoint, null, jsonResult)
    }

    /**
     * Intercept exception operations
     *
     * @param joinPoint Join point
     * @param e Exception
     */
    @AfterThrowing(value = "logPointCut()", throwing = "e")
    fun doAfterThrowing(joinPoint: JoinPoint, e: Exception?) {
        handleLog(joinPoint, e, null)
    }

    protected fun handleLog(joinPoint: JoinPoint, e: Exception?, jsonResult: Any?) {
        try {
            // Get annotation
            val controllerLog = getAnnotationLog(joinPoint)
            if (controllerLog == null) {
                return
            }

            // Get current user
            val loginUser: LoginUser? = SpringUtils.getBean(TokenService::class.java).getLoginUser(request)

            // *========Database log=========*//
            val operLog = SysOperLog()
            operLog.status = BusinessStatus.SUCCESS.ordinal
            // Request address
            val ip = getIpAddr(request)
            operLog.operIp = ip
            // Return parameter
            operLog.jsonResult = JSON.toJSONString(jsonResult)

            operLog.operUrl = request.getRequestURI()
            if (loginUser != null) {
                operLog.operName = loginUser.getUsername()
                // Set department name from logged-in user's department
                if (loginUser.user?.dept != null) {
                    operLog.deptName = loginUser.user!!.dept!!.deptName
                }
            }

            if (e != null) {
                operLog.status = BusinessStatus.FAIL.ordinal
                operLog.errorMsg = substring(e.message, 0, 2000)
            }
            // Set method name
            val className = joinPoint.getTarget().javaClass.getName()
            val methodName = joinPoint.getSignature().getName()
            operLog.method = className + "." + methodName + "()"
            // Set request method
            operLog.requestMethod = request.getMethod()
            // Process annotation parameters
            getControllerMethodDescription(joinPoint, controllerLog, operLog)
            // Save to database
            AsyncManager.me().execute(AsyncFactory.recordOper(operLog))
        } catch (exp: Exception) {
            // Record local exception log
            log.error("==Before advice exception==")
            log.error("Exception info:{}", exp.message)
            exp.printStackTrace()
        }
    }

    /**
     * Get method description from annotation for Controller layer annotation
     *
     * @param log Log
     * @param operLog Operation log
     * @throws Exception
     */
    @Throws(Exception::class)
    fun getControllerMethodDescription(joinPoint: JoinPoint, log: Log, operLog: SysOperLog) {
        // Set action
        operLog.businessType = log.businessType.code
        // Set title
        operLog.title = log.title
        // Set operator type
        operLog.operatorType = log.operatorType.ordinal
        // Whether to save request parameters and values
        if (log.isSaveRequestData) {
            // Get parameter information and save to database
            setRequestValue(joinPoint, operLog)
        }
    }

    /**
     * Get request parameters and put into log
     *
     * @param operLog Operation log
     * @throws Exception Exception
     */
    @Throws(Exception::class)
    private fun setRequestValue(joinPoint: JoinPoint, operLog: SysOperLog) {
        val requestMethod = operLog.requestMethod
        if (HttpMethod.PUT.name == requestMethod || HttpMethod.POST.name == requestMethod) {
            val params = argsArrayToString(joinPoint.getArgs())
            operLog.operParam = substring(params, 0, 2000)
        } else {
            val paramsMap = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE) as MutableMap<*, *>
            operLog.operParam = substring(paramsMap.toString(), 0, 2000)
        }
    }

    /**
     * Check if annotation exists, get it if exists
     */
    @Throws(Exception::class)
    private fun getAnnotationLog(joinPoint: JoinPoint): Log? {
        val signature = joinPoint.getSignature()
        val methodSignature = signature as MethodSignature
        val method = methodSignature.getMethod()

        if (method != null) {
            return method.getAnnotation<Log?>(Log::class.java)
        }
        return null
    }

    /**
     * Parameter assembly
     */
    private fun argsArrayToString(paramsArray: Array<Any?>?): String {
        var params = ""
        if (paramsArray != null && paramsArray.size > 0) {
            for (i in paramsArray.indices) {
                if (!isFilterObject(paramsArray[i])) {
                    val jsonObj = JSON.toJSON(paramsArray[i])
                    params += jsonObj.toString() + " "
                }
            }
        }
        return params.trim { it <= ' ' }
    }

    /**
     * Determine if object needs to be filtered.
     *
     * @param o Object information.
     * @return Returns true if object needs to be filtered; otherwise returns false.
     */
    fun isFilterObject(o: Any?): Boolean {
        return o is MultipartFile || o is HttpServletRequest || o is HttpServletResponse
    }

    companion object {
        private val log: Logger = LoggerFactory.getLogger(LogAspect::class.java)
    }
}
