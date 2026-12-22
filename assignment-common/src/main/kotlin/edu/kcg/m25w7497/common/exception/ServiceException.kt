package edu.kcg.m25w7497.common.exception

import java.util.*

/**
 * Service exception
 *
 */
class ServiceException : RuntimeException {
    var code: Optional<Int>? = null
        private set

    var msg: String? = null
        private set

    constructor(code: Int, msg: String?) : super(msg) {
        this.code = Optional.of<Int?>(code)
        this.msg = msg
    }

    constructor(message: String?) : super(message) {
        this.code = Optional.empty<Int?>()
    }

    constructor(cause: Throwable?) : super(cause)

    constructor(message: String?, cause: Throwable?) : super(message, cause)

    constructor(
        message: String?, cause: Throwable?,
        enableSuppression: Boolean, writableStackTrace: Boolean
    ) : super(message, cause, enableSuppression, writableStackTrace)

    companion object {
        private const val serialVersionUID = 1L
    }
}
