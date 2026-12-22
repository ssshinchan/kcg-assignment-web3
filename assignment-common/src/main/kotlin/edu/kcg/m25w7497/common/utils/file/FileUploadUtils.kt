package edu.kcg.m25w7497.common.utils.file

import edu.kcg.m25w7497.common.config.AssignmentConfig
import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.exception.file.FileNameLengthLimitExceededException
import edu.kcg.m25w7497.common.exception.file.FileSizeLimitExceededException
import edu.kcg.m25w7497.common.exception.file.InvalidExtensionException
import edu.kcg.m25w7497.common.exception.file.InvalidExtensionException.*
import edu.kcg.m25w7497.common.utils.DateUtils
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.uuid.IdUtils
import org.apache.commons.io.FilenameUtils
import org.springframework.web.multipart.MultipartFile
import java.io.File
import java.io.IOException

/**
 * File upload utility class
 *
 */
object FileUploadUtils {
    /**
     * Default size 50M
     */
    val DEFAULT_MAX_SIZE: Long = (50 * 1024 * 1024).toLong()

    /**
     * Default file name max length 100
     */
    const val DEFAULT_FILE_NAME_LENGTH: Int = 100

    /**
     * Default upload path
     */
    val defaultBaseDir: String?
        get() = AssignmentConfig.profile

    /**
     * File upload with default configuration
     *
     * @param file Uploaded file
     * @return File name
     * @throws Exception
     */
    @Throws(IOException::class)
    fun upload(file: MultipartFile): String {
        try {
            return upload(defaultBaseDir, file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION)
        } catch (e: Exception) {
            throw IOException(e.message, e)
        }
    }

    /**
     * Upload according to file path
     *
     * @param baseDir Relative base directory
     * @param file Uploaded file
     * @return File name
     * @throws IOException
     */
    @JvmStatic
    @Throws(IOException::class)
    fun upload(baseDir: String?, file: MultipartFile): String {
        try {
            return upload(baseDir, file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION)
        } catch (e: Exception) {
            throw IOException(e.message, e)
        }
    }

    /**
     * File upload
     *
     * @param baseDir Relative base directory
     * @param file Uploaded file
     * @param allowedExtension Upload file type
     * @return Successfully uploaded file name
     * @throws FileSizeLimitExceededException If exceeds maximum size
     * @throws FileNameLengthLimitExceededException File name too long
     * @throws IOException For example when reading/writing file error
     * @throws InvalidExtensionException File validation exception
     */
    @Throws(
        FileSizeLimitExceededException::class,
        IOException::class,
        FileNameLengthLimitExceededException::class,
        InvalidExtensionException::class
    )
    fun upload(baseDir: String?, file: MultipartFile, allowedExtension: Array<String?>?): String {
        val fileNamelength = file.originalFilename?.length ?: 0
        if (fileNamelength > DEFAULT_FILE_NAME_LENGTH) {
            throw FileNameLengthLimitExceededException(DEFAULT_FILE_NAME_LENGTH)
        }

        assertAllowed(file, allowedExtension)

        val fileName = extractFilename(file)

        val desc = getAbsoluteFile(baseDir, fileName)
        file.transferTo(desc)
        val pathFileName = getPathFileName(baseDir, fileName)
        return pathFileName
    }

    /**
     * Encode file name
     */
    fun extractFilename(file: MultipartFile): String {
        var fileName = file.originalFilename
        val extension = getExtension(file)
        fileName = DateUtils.datePath() + "/" + IdUtils.fastUUID() + "." + extension
        return fileName
    }

    @Throws(IOException::class)
    private fun getAbsoluteFile(uploadDir: String?, fileName: String): File {
        val desc = File(uploadDir + File.separator + fileName)

        if (!desc.parentFile.exists()) {
            desc.parentFile.mkdirs()
        }
        if (!desc.exists()) {
            desc.createNewFile()
        }
        return desc
    }

    @Throws(IOException::class)
    private fun getPathFileName(uploadDir: String?, fileName: String): String {
        val dirLastIndex = AssignmentConfig.profile?.length ?: 0 + 1
        val currentDir = StringUtils.substring(uploadDir, dirLastIndex)
        val pathFileName = Constants.RESOURCE_PREFIX + "/" + currentDir + "/" + fileName
        return pathFileName
    }

    /**
     * File size validation
     *
     * @param file Uploaded file
     * @return
     * @throws FileSizeLimitExceededException If exceeds maximum size
     * @throws InvalidExtensionException
     */
    @Throws(FileSizeLimitExceededException::class, InvalidExtensionException::class)
    fun assertAllowed(file: MultipartFile, allowedExtension: Array<String?>?) {
        val size = file.size
        if (DEFAULT_MAX_SIZE != -1L && size > DEFAULT_MAX_SIZE) {
            throw FileSizeLimitExceededException(DEFAULT_MAX_SIZE / 1024 / 1024)
        }

        val fileName = file.originalFilename
        val extension = getExtension(file)
        if (allowedExtension != null && !isAllowedExtension(extension, allowedExtension)) {
            if (allowedExtension.contentEquals(MimeTypeUtils.IMAGE_EXTENSION)) {
                throw InvalidImageExtensionException(
                    allowedExtension, extension,
                    fileName
                )
            } else if (allowedExtension.contentEquals(MimeTypeUtils.FLASH_EXTENSION)) {
                throw InvalidFlashExtensionException(
                    allowedExtension, extension,
                    fileName
                )
            } else if (allowedExtension.contentEquals(MimeTypeUtils.MEDIA_EXTENSION)) {
                throw InvalidMediaExtensionException(
                    allowedExtension, extension,
                    fileName
                )
            } else {
                throw InvalidExtensionException(allowedExtension, extension, fileName)
            }
        }
    }

    /**
     * Determine if MIME type is allowed MIME type
     *
     * @param extension
     * @param allowedExtension
     * @return
     */
    fun isAllowedExtension(extension: String?, allowedExtension: Array<String?>): Boolean {
        for (str in allowedExtension) {
            if (str.equals(extension, ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    /**
     * Get file name suffix
     *
     * @param file Form file
     * @return Suffix name
     */
    fun getExtension(file: MultipartFile): String? {
        var extension = FilenameUtils.getExtension(file.originalFilename)
        if (StringUtils.isEmpty(extension)) {
            extension = MimeTypeUtils.getExtension(file.contentType)
        }
        return extension
    }
}
