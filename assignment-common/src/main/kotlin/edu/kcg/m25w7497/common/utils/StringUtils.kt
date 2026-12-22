package edu.kcg.m25w7497.common.utils

import edu.kcg.m25w7497.common.core.text.StrFormatter
import java.util.*

/**
 * String utility class
 *
 */
object StringUtils {
    /** Empty string  */
    const val EMPTY: String = ""

    /** Underscore  */
    private const val SEPARATOR = '_'

    /**
     * Get non-null parameter value
     *
     * @param value defaultValue The value to check
     * @return value Return value
     */
    fun <T> nvl(value: T?, defaultValue: T?): T? {
        return value ?: defaultValue
    }

    /**
     * * Check if a Collection is empty, including List, Set, Queue
     *
     * @param coll Collection to check
     * @return true: empty false: not empty
     */
    fun isEmpty(coll: MutableCollection<*>?): Boolean {
        return coll == null || coll.isEmpty()
    }

    /**
     * * Check if a Collection is not empty, including List, Set, Queue
     *
     * @param coll Collection to check
     * @return true: not empty false: empty
     */
    fun isNotEmpty(coll: MutableCollection<*>?): Boolean {
        return !isEmpty(coll)
    }

    /**
     * * Check if an object array is empty
     *
     * @param objects Object array to check
     * @return true: empty false: not empty
     */
    fun isEmpty(objects: Array<*>?): Boolean {
        return objects == null || objects.isEmpty()
    }

    /**
     * * Check if an object array is not empty
     *
     * @param objects Object array to check
     * @return true: not empty false: empty
     */
    fun isNotEmpty(objects: Array<*>?): Boolean {
        return !isEmpty(objects)
    }

    /**
     * * Check if a Map is empty
     *
     * @param map Map to check
     * @return true: empty false: not empty
     */
    fun isEmpty(map: Map<*, *>?): Boolean {
        return map == null || map.isEmpty()
    }

    /**
     * * Check if a Map is not empty
     *
     * @param map Map to check
     * @return true: not empty false: empty
     */
    fun isNotEmpty(map: Map<*, *>?): Boolean {
        return !isEmpty(map)
    }

    /**
     * * Check if a string is an empty string
     *
     * @param str String
     * @return true: empty false: not empty
     */
    @JvmStatic
    fun isEmpty(str: String?): Boolean {
        return str == null || str.trim().isEmpty()
    }

    /**
     * * Check if a string is a non-empty string
     *
     * @param str String
     * @return true: non-empty string false: empty string
     */
    @JvmStatic
    fun isNotEmpty(str: String?): Boolean {
        return !isEmpty(str)
    }

    /**
     * * Check if an object is null
     *
     * @param object Object
     * @return true: null false: not null
     */
    @JvmStatic
    fun isNull(`object`: Any?): Boolean {
        return `object` == null
    }

    /**
     * * Check if an object is not null
     *
     * @param object Object
     * @return true: not null false: null
     */
    @JvmStatic
    fun isNotNull(`object`: Any?): Boolean {
        return !isNull(`object`)
    }

    /**
     * * Check if an object is an array type (Java primitive array)
     *
     * @param object Object
     * @return true: is array false: is not array
     */
    fun isArray(`object`: Any?): Boolean {
        return `object` != null && `object`.javaClass.isArray
    }

    /**
     * Remove whitespace
     */
    @JvmStatic
    fun trim(str: String?): String {
        return str?.trim() ?: ""
    }

    /**
     * Substring
     *
     * @param str String
     * @param start Start
     * @return Result
     */
    @JvmStatic
    fun substring(str: String?, start: Int): String {
        if (str == null) {
            return EMPTY
        }
        var startIdx = start
        if (startIdx < 0) {
            startIdx = str.length + startIdx
        }
        if (startIdx < 0) {
            startIdx = 0
        }
        return if (startIdx > str.length) EMPTY else str.substring(startIdx)
    }

    /**
     * Substring
     *
     * @param str String
     * @param start Start
     * @param end End
     * @return Result
     */
    @JvmStatic
    fun substring(str: String?, start: Int, end: Int): String {
        if (str == null) {
            return EMPTY
        }
        var startIdx = start
        var endIdx = end
        if (endIdx < 0) {
            endIdx = str.length + endIdx
        }
        if (startIdx < 0) {
            startIdx = str.length + startIdx
        }
        if (endIdx > str.length) {
            endIdx = str.length
        }
        if (startIdx > endIdx) {
            return EMPTY
        }
        if (startIdx < 0) {
            startIdx = 0
        }
        if (endIdx < 0) {
            endIdx = 0
        }
        return str.substring(startIdx, endIdx)
    }

    /**
     * Format text, {} represents placeholder<br></br>
     * This method simply replaces placeholders {} with parameters in order<br></br>
     * To output {}, use \\ to escape {, to output \\ before {}, use double escape \\\\<br></br>
     * Examples:<br></br>
     * Normal use: format("this is {} for {}", "a", "b") -> this is a for b<br></br>
     * Escape {}: format("this is \\{} for {}", "a", "b") -> this is \{} for a<br></br>
     * Escape \\: format("this is \\\\{} for {}", "a", "b") -> this is \a for b<br></br>
     *
     * @param template Text template, parts to be replaced are represented by {}
     * @param params Parameter values
     * @return Formatted text
     */
    @JvmStatic
    fun format(template: String, vararg params: Any?): String {
        if (params.isEmpty() || isEmpty(template)) {
            return template
        }
        return StrFormatter.format(template, *params)
    }

    /**
     * Convert string to set
     *
     * @param str String
     * @param sep Separator
     * @return Set collection
     */
    fun str2Set(str: String, sep: String): MutableSet<String?> {
        return HashSet(str2List(str, sep, true, false))
    }

    /**
     * Convert string to list
     *
     * @param str String
     * @param sep Separator
     * @param filterBlank Filter pure whitespace
     * @param trim Remove leading and trailing whitespace
     * @return List collection
     */
    fun str2List(str: String, sep: String, filterBlank: Boolean, trim: Boolean): MutableList<String?> {
        val list: MutableList<String?> = ArrayList()
        if (isEmpty(str)) {
            return list
        }

        // Filter whitespace strings
        if (filterBlank && str.isBlank()) {
            return list
        }
        val split = str.split(sep.toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        for (s in split) {
            var string = s
            if (filterBlank && string.isBlank()) {
                continue
            }
            if (trim) {
                string = string.trim()
            }
            list.add(string)
        }
        return list
    }

    /**
     * CamelCase to underscore naming
     */
    fun toUnderScoreCase(str: String?): String? {
        if (str == null) {
            return null
        }
        val sb = StringBuilder()
        // Whether previous character is uppercase
        var preCharIsUpperCase = true
        // Whether current character is uppercase
        var curreCharIsUpperCase = true
        // Whether next character is uppercase
        var nexteCharIsUpperCase = true
        for (i in str.indices) {
            val c = str[i]
            if (i > 0) {
                preCharIsUpperCase = Character.isUpperCase(str[i - 1])
            } else {
                preCharIsUpperCase = false
            }

            curreCharIsUpperCase = Character.isUpperCase(c)

            if (i < str.length - 1) {
                nexteCharIsUpperCase = Character.isUpperCase(str[i + 1])
            }

            if (preCharIsUpperCase && curreCharIsUpperCase && !nexteCharIsUpperCase) {
                sb.append(SEPARATOR)
            } else if (i != 0 && !preCharIsUpperCase && curreCharIsUpperCase) {
                sb.append(SEPARATOR)
            }
            sb.append(c.lowercaseChar())
        }

        return sb.toString()
    }

    /**
     * Whether it contains a string
     *
     * @param str String to verify
     * @param strs String group
     * @return Returns true if contained
     */
    fun inStringIgnoreCase(str: String?, vararg strs: String?): Boolean {
        if (str != null && strs.isNotEmpty()) {
            for (s in strs) {
                if (str.equals(s?.trim(), ignoreCase = true)) {
                    return true
                }
            }
        }
        return false
    }

    /**
     * Convert underscore uppercase named string to camelCase. Returns empty string if the input string is empty.
     * Example: HELLO_WORLD->HelloWorld
     *
     * @param name Underscore uppercase named string before conversion
     * @return CamelCase named string after conversion
     */
    fun convertToCamelCase(name: String?): String {
        val result = StringBuilder()
        // Quick check
        if (name.isNullOrEmpty()) {
            // No need to convert
            return ""
        } else if (!name.contains("_")) {
            // No underscore, just capitalize first letter
            return name.substring(0, 1).uppercase(Locale.getDefault()) + name.substring(1)
        }
        // Split original string by underscore
        val camels = name.split("_".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        for (camel in camels) {
            // Skip underscores at the beginning, end, or double underscores in the original string
            if (camel.isEmpty()) {
                continue
            }
            // Capitalize first letter
            result.append(camel.substring(0, 1).uppercase(Locale.getDefault()))
            result.append(camel.substring(1).lowercase(Locale.getDefault()))
        }
        return result.toString()
    }

    /**
     * CamelCase naming Example: user_name->userName
     */
    fun toCamelCase(s: String?): String? {
        if (s == null) {
            return null
        }
        val lowerS = s.lowercase(Locale.getDefault())
        val sb = StringBuilder(lowerS.length)
        var upperCase = false
        for (i in lowerS.indices) {
            val c = lowerS[i]

            if (c == SEPARATOR) {
                upperCase = true
            } else if (upperCase) {
                sb.append(c.uppercaseChar())
                upperCase = false
            } else {
                sb.append(c)
            }
        }
        return sb.toString()
    }

    fun <T> cast(obj: Any?): T? {
        @Suppress("UNCHECKED_CAST")
        return obj as T?
    }

    /**
     * Remove specified character from end of string
     */
    @JvmStatic
    fun stripEnd(str: String?, stripChars: String?): String? {
        if (isEmpty(str)) {
            return str
        }
        val end = str!!.length
        if (stripChars.isNullOrEmpty()) {
            var i = end - 1
            while (i >= 0 && Character.isWhitespace(str[i])) {
                i--
            }
            return if (i < end - 1) str.substring(0, i + 1) else str
        }
        var i = end - 1
        while (i >= 0 && stripChars.indexOf(str[i]) >= 0) {
            i--
        }
        return if (i < end - 1) str.substring(0, i + 1) else str
    }

    /**
     * Check if string contains any of the specified characters
     */
    @JvmStatic
    fun containsAny(str: String?, vararg searchStrs: String?): Boolean {
        if (isEmpty(str) || searchStrs.isEmpty()) {
            return false
        }
        for (searchStr in searchStrs) {
            if (str!!.contains(searchStr ?: "")) {
                return true
            }
        }
        return false
    }

    /**
     * Check if string contains any of the specified characters (ignore case)
     */
    @JvmStatic
    fun containsAnyIgnoreCase(str: String?, vararg searchStrs: String?): Boolean {
        if (isEmpty(str) || searchStrs.isEmpty()) {
            return false
        }
        val lowerStr = str!!.lowercase()
        for (searchStr in searchStrs) {
            if (lowerStr.contains((searchStr ?: "").lowercase())) {
                return true
            }
        }
        return false
    }

    /**
     * Compare if string equals any of the specified strings (ignore case)
     */
    @JvmStatic
    fun equalsAnyIgnoreCase(str: String?, vararg searchStrs: String?): Boolean {
        if (str == null && searchStrs.isEmpty()) {
            return true
        }
        if (str == null || searchStrs.isEmpty()) {
            return false
        }
        for (searchStr in searchStrs) {
            if (str.equals(searchStr, ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    /**
     * Check if string is numeric
     */
    @JvmStatic
    fun isNumeric(str: String?): Boolean {
        if (isEmpty(str)) {
            return false
        }
        return str!!.all { it.isDigit() }
    }

    /**
     * Return string, or default value if empty
     */
    @JvmStatic
    fun defaultString(str: String?, defaultStr: String?): String {
        return str ?: (defaultStr ?: "")
    }

    /**
     * Check if string ends with specified suffix
     */
    @JvmStatic
    fun endsWith(str: String?, suffix: String?): Boolean {
        if (str == null || suffix == null) {
            return str == null && suffix == null
        }
        return str.endsWith(suffix)
    }

    /**
     * Get content before specified separator in string
     */
    @JvmStatic
    fun substringBefore(str: String?, separator: String): String {
        if (isEmpty(str)) {
            return ""
        }
        if (separator.isEmpty()) {
            return ""
        }
        val pos = str!!.indexOf(separator)
        return if (pos == -1) str else str.substring(0, pos)
    }

    /**
     * Check if string is blank
     */
    @JvmStatic
    fun isBlank(str: String?): Boolean {
        return str.isNullOrBlank()
    }

    /**
     * Check if string contains specified content
     */
    @JvmStatic
    fun contains(str: String?, searchStr: String?): Boolean {
        if (str == null || searchStr == null) {
            return false
        }
        return str.contains(searchStr)
    }

    /**
     * Check if string is not blank
     */
    @JvmStatic
    fun isNotBlank(str: String?): Boolean {
        return !str.isNullOrBlank()
    }

    /**
     * Check if all strings are not blank
     */
    @JvmStatic
    fun isNoneBlank(vararg strs: String?): Boolean {
        if (strs.isEmpty()) {
            return false
        }
        for (str in strs) {
            if (str.isNullOrBlank()) {
                return false
            }
        }
        return true
    }
}
