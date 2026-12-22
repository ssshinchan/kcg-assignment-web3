package edu.kcg.m25w7497.common.exception.file

/**
 * File size limit exceeded exception class
 *
 */
class FileSizeLimitExceededException(defaultMaxSize: Long) :
    FileException("upload.exceed.maxSize", arrayOf<Any?>(defaultMaxSize)) {
    companion object {
        private const val serialVersionUID = 1L
    }
}
