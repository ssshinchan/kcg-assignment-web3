package edu.kcg.m25w7497.common.utils.html

import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.isEmpty

/**
 * Escape and unescape utility class
 *
 */
object EscapeUtil {
    const val RE_HTML_MARK: String = "(<[^<]*?>)|(<[\\s]*?/[^<]*?>)|(<[^<]*?/[\\s]*?>)"

    private val TEXT = arrayOfNulls<CharArray>(64)

    init {
        for (i in 0..63) {
            TEXT[i] = charArrayOf(i.toChar())
        }

        // special HTML characters
        TEXT['\''.code] = "&#039;".toCharArray() // Single quote
        TEXT['"'.code] = "&#34;".toCharArray() // Double quote
        TEXT['&'.code] = "&#38;".toCharArray() // Ampersand
        TEXT['<'.code] = "&#60;".toCharArray() // Less than
        TEXT['>'.code] = "&#62;".toCharArray() // Greater than
    }

    /**
     * Escape HTML characters in text to safe characters
     *
     * @param text Text to be escaped
     * @return Escaped text
     */
    fun escape(text: String?): String {
        return encode(text)
    }

    /**
     * Restore escaped HTML special characters
     *
     * @param content HTML content containing escape characters
     * @return Converted string
     */
    fun unescape(content: String): String? {
        return decode(content)
    }

    /**
     * Clean all HTML tags, but do not delete content within tags
     *
     * @param content Text
     * @return Text with tags removed
     */
    @JvmStatic
    fun clean(content: String?): String? {
        return HTMLFilter().filter(content)
    }

    /**
     * Escape encoding
     *
     * @param text Text to be encoded
     * @return Encoded characters
     */
    private fun encode(text: String?): String {
        if (text == null || text.isEmpty()) {
            return ""
        }
        val len = text.length
        val buffer = StringBuilder(len + (len shr 2))
        var c: Char
        for (i in 0..<len) {
            c = text[i]
            if (c.code < 64) {
                buffer.append(TEXT[c.code])
            } else {
                buffer.append(c)
            }
        }
        return buffer.toString()
    }

    /**
     * Escape decoding
     *
     * @param content Content to be unescaped
     * @return Decoded string
     */
    fun decode(content: String): String? {
        if (isEmpty(content)) {
            return content
        }

        val tmp = StringBuilder(content.length)
        var lastPos = 0
        var pos = 0
        var ch: Char
        while (lastPos < content.length) {
            pos = content.indexOf("%", lastPos)
            if (pos == lastPos) {
                if (content[pos + 1] == 'u') {
                    ch = content.substring(pos + 2, pos + 6).toInt(16).toChar()
                    tmp.append(ch)
                    lastPos = pos + 6
                } else {
                    ch = content.substring(pos + 1, pos + 3).toInt(16).toChar()
                    tmp.append(ch)
                    lastPos = pos + 3
                }
            } else {
                if (pos == -1) {
                    tmp.append(content.substring(lastPos))
                    lastPos = content.length
                } else {
                    tmp.append(content.substring(lastPos, pos))
                    lastPos = pos
                }
            }
        }
        return tmp.toString()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val html = "<script>alert(1);</script>"
        // String html = "<scr<script>ipt>alert(\"XSS\")</scr<script>ipt>";
        // String html = "<123";
        // String html = "123>";
        println(clean(html))
        println(escape(html))
        println(unescape(html))
    }
}
