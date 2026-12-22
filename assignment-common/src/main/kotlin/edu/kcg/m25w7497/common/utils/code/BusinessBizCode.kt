package edu.kcg.m25w7497.common.utils.code

import edu.kcg.m25w7497.common.exception.ServiceException
import java.util.*
import java.util.function.Function
import java.util.stream.Collectors
import java.util.stream.Stream

/**
 * Common service status codes
 *
 * <pre>
 * Status code range:
 * 12000 ~ 12999
 * </pre>
 *
 * @since 1.0, 2019-12-15
 */
enum class BusinessBizCode(@JvmField val code: Int, val msg: String) {
    OPTION_SUCCESS(12000, "Operation successful"),
    OPTION_ERROR(12001, "Operation failed"),
    TEMPLATE_NOT_EXISTS(12002, "Template [%s] does not exist"),
    ;

    fun exception(msg: String?): ServiceException {
        return ServiceException(this.code, if (msg == null) this.msg else msg)
    }

    fun exception(): ServiceException {
        return ServiceException(this.code, this.msg)
    }

    fun exceptionFormat(vararg args: Any?): ServiceException {
        return ServiceException(this.code, String.format(this.msg, *args))
    }

    companion object {
        private val ENUM_MAP: MutableMap<Int?, BusinessBizCode?> = HashMap<Int?, BusinessBizCode?>()

        init {
            ENUM_MAP.putAll(
                Stream.of<BusinessBizCode?>(*BusinessBizCode.entries.toTypedArray()).collect(
                    Collectors.toMap(
                        Function { obj: BusinessBizCode? -> obj!!.code },
                        Function { e: BusinessBizCode? -> e })
                )
            )
        }

        fun getMsg(code: Int): String {
            return Optional.of<BusinessBizCode?>(ENUM_MAP.get(code)!!)
                .map<String>(Function { obj: BusinessBizCode? -> obj!!.msg }).orElse("")
        }
    }
}
