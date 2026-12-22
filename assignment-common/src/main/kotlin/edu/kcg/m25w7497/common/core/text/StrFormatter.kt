package edu.kcg.m25w7497.common.core.text

import edu.kcg.m25w7497.common.utils.StringUtils

/**
 * String formatter
 *
 */
object StrFormatter {
    const val EMPTY_JSON: String = "{}"
    const val C_BACKSLASH: Char = '\\'
    const val C_DELIM_START: Char = '{'
    const val C_DELIM_END: Char = '}'

    /**
     * Format string<br></br>
     * This method simply replaces placeholder {} with arguments in order<br></br>
     * To output {}, use \\ to escape {, to output \ before {}, use double escape \\\\<br></br>
     * Example:<br></br>
     * Normal use: format("this is {} for {}", "a", "b") -> this is a for b<br></br>
     * Escape{}: format("this is \\{} for {}", "a", "b") -> this is \{} for a<br></br>
     * Escape\\: format("this is \\\\{} for {}", "a", "b") -> this is \a for b<br></br>
     *
     * @param strPattern String template
     * @param argArray Argument list
     * @return Result
     */
    @JvmStatic
    fun format(strPattern: String, vararg argArray: Any?): String {
        if (StringUtils.isEmpty(strPattern) || argArray.isEmpty()) {
            return strPattern
        }
        val strPatternLength = strPattern.length

        // Initialize defined length for better performance
        val sbuf = StringBuilder(strPatternLength + 50)

        var handledPosition = 0
        var delimIndex: Int // Placeholder position
        var argIndex = 0
        while (argIndex < argArray.size) {
            delimIndex = strPattern.indexOf(EMPTY_JSON, handledPosition)
            if (delimIndex == -1) {
                if (handledPosition == 0) {
                    return strPattern
                } else { // String template remaining part no longer contains placeholder, append remaining part and return result
                    sbuf.append(strPattern, handledPosition, strPatternLength)
                    return sbuf.toString()
                }
            } else {
                if (delimIndex > 0 && strPattern.get(delimIndex - 1) == C_BACKSLASH) {
                    if (delimIndex > 1 && strPattern.get(delimIndex - 2) == C_BACKSLASH) {
                        // There's another escape character before the escape character, placeholder is still valid
                        sbuf.append(strPattern, handledPosition, delimIndex - 1)
                        sbuf.append(Convert.utf8Str(argArray[argIndex]))
                        handledPosition = delimIndex + 2
                    } else {
                        // Placeholder is escaped
                        argIndex--
                        sbuf.append(strPattern, handledPosition, delimIndex - 1)
                        sbuf.append(C_DELIM_START)
                        handledPosition = delimIndex + 1
                    }
                } else {
                    // Normal placeholder
                    sbuf.append(strPattern, handledPosition, delimIndex)
                    sbuf.append(Convert.utf8Str(argArray[argIndex]))
                    handledPosition = delimIndex + 2
                }
            }
            argIndex++
        }
        // Append all characters after the last placeholder
        sbuf.append(strPattern, handledPosition, strPattern.length)

        return sbuf.toString()
    }
}
