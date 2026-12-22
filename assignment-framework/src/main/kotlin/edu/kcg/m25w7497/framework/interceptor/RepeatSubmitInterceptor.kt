package edu.kcg.m25w7497.framework.interceptor

import com.alibaba.fastjson.JSONObject
import edu.kcg.m25w7497.common.annotation.RepeatSubmit
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.utils.ServletUtils.renderString
import org.springframework.stereotype.Component
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse

/**
 * Prevent duplicate submission interceptor
 *
 */
@Component
abstract class RepeatSubmitInterceptor : HandlerInterceptorAdapter() {
    @Throws(Exception::class)
    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        if (handler is HandlerMethod) {
            val handlerMethod = handler
            val method = handlerMethod.getMethod()
            val annotation = method.getAnnotation<RepeatSubmit?>(RepeatSubmit::class.java)
            if (annotation != null) {
                if (this.isRepeatSubmit(request)) {
                    val ajaxResult = error("Duplicate submission not allowed, please try again later")
                    renderString(response, JSONObject.toJSONString(ajaxResult))
                    return false
                }
            }
            return true
        } else {
            return super.preHandle(request, response, handler)
        }
    }

    /**
     * Verify duplicate submission implemented by subclass for specific anti-duplicate submission rules
     *
     * @param request
     * @return
     * @throws Exception
     */
    abstract fun isRepeatSubmit(request: HttpServletRequest?): Boolean
}
