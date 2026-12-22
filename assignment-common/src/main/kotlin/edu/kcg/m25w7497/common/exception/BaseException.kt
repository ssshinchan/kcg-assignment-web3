package edu.kcg.m25w7497.common.exception

import edu.kcg.m25w7497.common.utils.MessageUtils
import edu.kcg.m25w7497.common.utils.StringUtils

/**
 * Base exception
 *
 */
open class BaseException(
    /**
     * Module
     */
    val module: String?,
    /**
     * Error code
     */
    val code: String?,
    /**
     * Error code parameters
     */
    val args: Array<Any?>?,
    /**
     * Error message
     */
    val defaultMessage: String?
) : RuntimeException() {
    constructor(module: String?, code: String?, args: Array<Any?>?) : this(module, code, args, null)

    constructor(module: String?, defaultMessage: String?) : this(module, null, null, defaultMessage)

    constructor(code: String?, args: Array<Any?>?) : this(null, code, args, null)

    constructor(defaultMessage: String?) : this(null, null, null, defaultMessage)

    override val message: String?
        get() {
            var message: String? = null
            if (!StringUtils.isEmpty(code)) {
                message = MessageUtils.message(code ?: "", *(args ?: emptyArray()))
            }
            if (message == null) {
                message = defaultMessage
            }
            return message
        }

    companion object {
        private const val serialVersionUID = 1L
    }
}
