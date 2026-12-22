package edu.kcg.m25w7497.common.core.text

import edu.kcg.m25w7497.common.utils.StringUtils
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

/**
 * Character set utility class
 *
 */
object CharsetKit {
    /**
     * ISO-8859-1
     */
    const val ISO_8859_1: String = "ISO-8859-1"

    /**
     * UTF-8
     */
    const val UTF_8: String = "UTF-8"

    /**
     * GBK
     */
    const val GBK: String = "GBK"

    /**
     * ISO-8859-1
     */
    val CHARSET_ISO_8859_1: Charset = Charset.forName(ISO_8859_1)

    /**
     * UTF-8
     */
    val CHARSET_UTF_8: Charset = Charset.forName(UTF_8)

    /**
     * GBK
     */
    val CHARSET_GBK: Charset = Charset.forName(GBK)

    /**
     * Convert to Charset object
     *
     * @param charset Character set, returns default character set if empty
     * @return Charset
     */
    fun charset(charset: String): Charset {
        return if (StringUtils.isEmpty(charset)) Charset.defaultCharset() else Charset.forName(charset)
    }

    /**
     * Convert character set encoding of string
     *
     * @param source String
     * @param srcCharset Source character set, default ISO-8859-1
     * @param destCharset Target character set, default UTF-8
     * @return Converted character set
     */
    fun convert(source: String, srcCharset: String, destCharset: String): String? {
        return convert(source, Charset.forName(srcCharset), Charset.forName(destCharset))
    }

    /**
     * Convert character set encoding of string
     *
     * @param source String
     * @param srcCharset Source character set, default ISO-8859-1
     * @param destCharset Target character set, default UTF-8
     * @return Converted character set
     */
    fun convert(source: String, srcCharset: Charset?, destCharset: Charset?): String? {
        var srcCharset = srcCharset
        var destCharset = destCharset
        if (null == srcCharset) {
            srcCharset = StandardCharsets.ISO_8859_1
        }

        if (null == destCharset) {
            destCharset = StandardCharsets.UTF_8
        }

        if (StringUtils.isEmpty(source) || srcCharset == destCharset) {
            return source
        }
        return String(source.toByteArray(srcCharset), destCharset)
    }

    /**
     * @return System character set encoding
     */
    fun systemCharset(): String {
        return Charset.defaultCharset().name()
    }
}
