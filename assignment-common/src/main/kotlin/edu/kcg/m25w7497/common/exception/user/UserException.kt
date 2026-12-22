package edu.kcg.m25w7497.common.exception.user

import edu.kcg.m25w7497.common.exception.BaseException

/**
 * User information exception class
 *
 */
open class UserException(code: String?, args: Array<Any?>? = null) : BaseException("user", code, args, null) {
    companion object {
        private const val serialVersionUID = 1L
    }
}
