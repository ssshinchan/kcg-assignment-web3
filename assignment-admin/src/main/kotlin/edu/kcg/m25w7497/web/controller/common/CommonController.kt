package edu.kcg.m25w7497.web.controller.common

import edu.kcg.m25w7497.common.config.AssignmentConfig.Companion.downloadPath
import edu.kcg.m25w7497.common.config.AssignmentConfig.Companion.profile
import edu.kcg.m25w7497.common.config.AssignmentConfig.Companion.uploadPath
import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.format
import edu.kcg.m25w7497.common.utils.file.FileUploadUtils.upload
import edu.kcg.m25w7497.common.utils.file.FileUtils.checkAllowDownload
import edu.kcg.m25w7497.common.utils.file.FileUtils.deleteFile
import edu.kcg.m25w7497.common.utils.file.FileUtils.setAttachmentResponseHeader
import edu.kcg.m25w7497.common.utils.file.FileUtils.writeBytes
import edu.kcg.m25w7497.framework.config.ServerConfig
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse

/**
 * Common request handler
 *
 */
@RestController
class CommonController {
    @Autowired
    private val serverConfig: ServerConfig? = null

    /**
     * Common download request
     *
     * @param fileName File name
     * @param delete   Whether to delete
     */
    @GetMapping("common/download")
    fun fileDownload(fileName: String, delete: Boolean, response: HttpServletResponse, request: HttpServletRequest?) {
        try {
            if (!checkAllowDownload(fileName)) {
                throw Exception(format("File name ({}) is invalid, download not allowed. ", fileName))
            }
            val realFileName = System.currentTimeMillis().toString() + fileName.substring(fileName.indexOf("_") + 1)
            val filePath = downloadPath + fileName

            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE)
            setAttachmentResponseHeader(response, realFileName)
            writeBytes(filePath, response.getOutputStream())
            if (delete) {
                deleteFile(filePath)
            }
        } catch (e: Exception) {
            log.error("File download failed", e)
        }
    }

    /**
     * Common upload request
     */
    @PostMapping("/common/upload")
    @Throws(Exception::class)
    fun uploadFile(file: MultipartFile): AjaxResult {
        try {
            // Upload file path
            val filePath = uploadPath
            // Upload and return new file name
            val fileName = upload(filePath, file)
            val url = serverConfig!!.url + fileName
            val ajax = success()
            ajax.put("fileName", fileName)
            ajax.put("url", url)
            return ajax
        } catch (e: Exception) {
            return error(e.message)
        }
    }

    /**
     * Local resource common download
     */
    @GetMapping("/common/download/resource")
    @Throws(Exception::class)
    fun resourceDownload(resource: String?, request: HttpServletRequest?, response: HttpServletResponse) {
        try {
            if (!checkAllowDownload(resource)) {
                throw Exception(format("Resource file ({}) is invalid, download not allowed. ", resource))
            }
            // Local resource path
            val localPath = profile
            // Database resource address
            val downloadPath = localPath + resource!!.substringAfter(Constants.RESOURCE_PREFIX)
            // Download name
            val downloadName: String = downloadPath.substringAfterLast("/")
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE)
            setAttachmentResponseHeader(response, downloadName)
            writeBytes(downloadPath, response.getOutputStream())
        } catch (e: Exception) {
            log.error("File download failed", e)
        }
    }

    companion object {
        private val log: Logger = LoggerFactory.getLogger(CommonController::class.java)
    }
}
