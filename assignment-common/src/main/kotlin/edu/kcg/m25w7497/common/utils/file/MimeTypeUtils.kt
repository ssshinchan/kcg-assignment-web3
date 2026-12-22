package edu.kcg.m25w7497.common.utils.file

/**
 * Media type utility class
 *
 */
object MimeTypeUtils {
    const val IMAGE_PNG: String = "image/png"

    const val IMAGE_JPG: String = "image/jpg"

    const val IMAGE_JPEG: String = "image/jpeg"

    const val IMAGE_BMP: String = "image/bmp"

    const val IMAGE_GIF: String = "image/gif"

    val IMAGE_EXTENSION: Array<String?> = arrayOf<String?>("bmp", "gif", "jpg", "jpeg", "png")

    val FLASH_EXTENSION: Array<String?> = arrayOf<String?>("swf", "flv")

    val MEDIA_EXTENSION: Array<String?> = arrayOf<String?>(
        "swf", "flv", "mp3", "wav", "wma", "wmv", "mid", "avi", "mpg",
        "asf", "rm", "rmvb"
    )

    val DEFAULT_ALLOWED_EXTENSION: Array<String?> = arrayOf<String?>( // Image
        "bmp", "gif", "jpg", "jpeg", "png",  // word excel powerpoint
        "doc", "docx", "xls", "xlsx", "ppt", "pptx", "html", "htm", "txt",  // Compressed files
        "rar", "zip", "gz", "bz2",  // pdf
        "pdf"
    )

    fun getExtension(prefix: String): String {
        when (prefix) {
            IMAGE_PNG -> return "png"
            IMAGE_JPG -> return "jpg"
            IMAGE_JPEG -> return "jpeg"
            IMAGE_BMP -> return "bmp"
            IMAGE_GIF -> return "gif"
            else -> return ""
        }
    }
}
