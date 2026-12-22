package edu.kcg.m25w7497.common.exception.file

import edu.kcg.m25w7497.common.exception.BaseException

/**
 * File information exception class
 *
 */
open class FileException(code: String?, args: Array<Any?>?) : BaseException("file", code, args, null) {
    companion object {
        private const val serialVersionUID = 1L
    }
}
