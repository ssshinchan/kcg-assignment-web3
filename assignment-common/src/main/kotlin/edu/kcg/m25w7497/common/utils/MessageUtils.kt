package edu.kcg.m25w7497.common.utils

import edu.kcg.m25w7497.common.utils.spring.SpringUtils
import org.springframework.context.MessageSource
import org.springframework.context.i18n.LocaleContextHolder

/**
 * Get i18n resource files
 *
 */
object MessageUtils {
    /**
     * Get message based on message key and parameters, delegated to spring messageSource
     *
     * @param code Message key
     * @param args Parameters
     * @return Internationalized translation value
     */
    @JvmStatic
    fun message(code: String, vararg args: Any?): String {
        val messageSource = SpringUtils.getBean<MessageSource>(MessageSource::class.java)
        return messageSource.getMessage(code, args, LocaleContextHolder.getLocale())
    }
}
