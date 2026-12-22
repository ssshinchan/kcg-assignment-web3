package edu.kcg.m25w7497.common.exception.file

/**
 * File name length limit exceeded exception class
 *
 */
class FileNameLengthLimitExceededException(defaultFileNameLength: Int) :
    FileException("upload.filename.exceed.length", arrayOf<Any?>(defaultFileNameLength)) {
    companion object {
        private const val serialVersionUID = 1L
    }
}
