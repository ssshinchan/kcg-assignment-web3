package edu.kcg.m25w7497.common.utils.file

import org.apache.commons.lang3.StringUtils
import java.io.File
import java.util.*

/**
 * File type utility class
 *
 */
object FileTypeUtils {
    /**
     * Get file type
     *
     *
     * For example: example.txt, returns: txt
     *
     * @param file File name
     * @return Suffix (without ".")
     */
    fun getFileType(file: File?): String {
        if (null == file) {
            return StringUtils.EMPTY
        }
        return getFileType(file.getName())
    }

    /**
     * Get file type
     *
     *
     * For example: example.txt, returns: txt
     *
     * @param fileName File name
     * @return Suffix (without ".")
     */
    fun getFileType(fileName: String): String {
        val separatorIndex = fileName.lastIndexOf(".")
        if (separatorIndex < 0) {
            return ""
        }
        return fileName.substring(separatorIndex + 1).lowercase(Locale.getDefault())
    }
}