package edu.kcg.m25w7497.common.utils.file

import edu.kcg.m25w7497.common.utils.StringUtils
import org.apache.commons.io.FileUtils
import org.apache.commons.lang3.ArrayUtils
import java.io.*
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse

/**
 * File processing utility class
 *
 */
object FileUtils : FileUtils() {
    var FILENAME_PATTERN: String = "[a-zA-Z0-9_\\-\\|\\.\\u4e00-\\u9fa5]+"

    /**
     * Output byte array of specified file
     *
     * @param filePath File path
     * @param os Output stream
     * @return
     */
    @JvmStatic
    @Throws(IOException::class)
    fun writeBytes(filePath: String, os: OutputStream?) {
        var fis: FileInputStream? = null
        try {
            val file = File(filePath)
            if (!file.exists()) {
                throw FileNotFoundException(filePath)
            }
            fis = FileInputStream(file)
            val b = ByteArray(1024)
            var length: Int
            while ((fis.read(b).also { length = it }) > 0) {
                os!!.write(b, 0, length)
            }
        } catch (e: IOException) {
            throw e
        } finally {
            if (os != null) {
                try {
                    os.close()
                } catch (e1: IOException) {
                    e1.printStackTrace()
                }
            }
            if (fis != null) {
                try {
                    fis.close()
                } catch (e1: IOException) {
                    e1.printStackTrace()
                }
            }
        }
    }

    /**
     * Delete file
     *
     * @param filePath File
     * @return
     */
    @JvmStatic
    fun deleteFile(filePath: String): Boolean {
        var flag = false
        val file = File(filePath)
        // If path is a file and not empty, then delete
        if (file.isFile() && file.exists()) {
            file.delete()
            flag = true
        }
        return flag
    }

    /**
     * File name validation
     *
     * @param filename File name
     * @return true normal false illegal
     */
    fun isValidFilename(filename: String): Boolean {
        return filename.matches(FILENAME_PATTERN.toRegex())
    }

    /**
     * Check if file is downloadable
     *
     * @param resource File to download
     * @return true normal false illegal
     */
    @JvmStatic
    fun checkAllowDownload(resource: String?): Boolean {
        // Prohibit directory level traversal
        if (resource != null && resource.contains("..")) {
            return false
        }

        // Check allowed download file rules
        if (resource != null && ArrayUtils.contains(MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION, FileTypeUtils.getFileType(resource))) {
            return true
        }

        // Not in allowed download file rules
        return false
    }

    /**
     * Download file name re-encoding
     *
     * @param request Request object
     * @param fileName File name
     * @return Encoded file name
     */
    @Throws(UnsupportedEncodingException::class)
    fun setFileDownloadHeader(request: HttpServletRequest, fileName: String): String? {
        val agent = request.getHeader("USER-AGENT")
        var filename = fileName
        if (agent.contains("MSIE")) {
            // IE browser
            filename = URLEncoder.encode(filename, "utf-8")
            filename = filename.replace("+", " ")
        } else if (agent.contains("Firefox")) {
            // Firefox browser
            filename = String(fileName.toByteArray(), charset("ISO8859-1"))
        } else if (agent.contains("Chrome")) {
            // Google browser
            filename = URLEncoder.encode(filename, "utf-8")
        } else {
            // Other browsers
            filename = URLEncoder.encode(filename, "utf-8")
        }
        return filename
    }

    /**
     * Download file name re-encoding
     *
     * @param response Response object
     * @param realFileName Real file name
     * @return
     */
    @JvmStatic
    @Throws(UnsupportedEncodingException::class)
    fun setAttachmentResponseHeader(response: HttpServletResponse, realFileName: String) {
        val percentEncodedFileName = percentEncode(realFileName)

        val contentDispositionValue = StringBuilder()
        contentDispositionValue.append("attachment; filename=")
            .append(percentEncodedFileName)
            .append(";")
            .append("filename*=")
            .append("utf-8''")
            .append(percentEncodedFileName)

        response.setHeader("Content-disposition", contentDispositionValue.toString())
    }

    /**
     * Percent encoding utility method
     *
     * @param s String to be percent encoded
     * @return Percent encoded string
     */
    @Throws(UnsupportedEncodingException::class)
    fun percentEncode(s: String): String {
        val encode = URLEncoder.encode(s, StandardCharsets.UTF_8.toString())
        return encode.replace("\\+".toRegex(), "%20")
    }
}
