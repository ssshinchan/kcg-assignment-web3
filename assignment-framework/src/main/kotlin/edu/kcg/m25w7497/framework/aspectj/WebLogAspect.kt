package edu.kcg.m25w7497.framework.aspectj

import com.alibaba.fastjson.JSON
import edu.kcg.m25w7497.common.annotation.WebLog
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Pointcut
import org.aspectj.lang.reflect.MethodSignature
import org.slf4j.LoggerFactory
import org.springframework.core.annotation.AnnotationUtils
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes

/**
 * Web log aspect class
 *
 * @since 1.0, 2019-01-16
 */
@Aspect
@Component
class WebLogAspect {

    companion object {
        private val log = LoggerFactory.getLogger(WebLogAspect::class.java)
    }
    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    fun pointcut() {
    }

    @Around("pointcut()")
    @Throws(Throwable::class)
    fun doAround(joinPoint: ProceedingJoinPoint): Any? {
        val methodSign = joinPoint.getSignature() as MethodSignature
        val method = methodSign.getMethod()
        val logAnno = AnnotationUtils.getAnnotation<WebLog?>(method, WebLog::class.java)
        if (logAnno != null && logAnno.ignore) {
            return joinPoint.proceed()
        }

        val beginTime = System.currentTimeMillis()
        val requestAttr = RequestContextHolder.currentRequestAttributes() as ServletRequestAttributes
        val ip = requestAttr.getRequest().getRemoteAddr()
        val uri = requestAttr.getRequest().getRequestURI()
        log.info(
            "Begin===> Request IP: {}, URI: {}, Request method: {}, Request params: {}",
            ip, uri,
            joinPoint.getSignature().toShortString(),
            joinPoint.getArgs().contentToString()
        )

        val `object` = joinPoint.proceed()

        if (logAnno != null && logAnno.logReturn) {
            log.info(
                "End===> Request IP: {}, URI: {}, Request method: {}, Request params: {}, Return params: {}, Time (ms): {}",
                ip, uri,
                joinPoint.getSignature().getName(),
                joinPoint.getArgs().contentToString(),
                JSON.toJSONString(`object`),
                System.currentTimeMillis() - beginTime
            )
        } else {
            log.info(
                "End===> Request IP: {}, URI: {}, Request method: {}, Request params: {}, Time (ms): {}",
                ip, uri,
                joinPoint.getSignature().getName(),
                joinPoint.getArgs().contentToString(),
                System.currentTimeMillis() - beginTime
            )
        }
        return `object`
    }
}
