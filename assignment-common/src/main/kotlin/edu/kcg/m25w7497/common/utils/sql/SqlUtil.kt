package edu.kcg.m25w7497.common.utils.sql

import edu.kcg.m25w7497.common.exception.BaseException
import edu.kcg.m25w7497.common.utils.StringUtils.isNotEmpty

/**
 * SQL operation utility class
 *
 */
object SqlUtil {
    /**
     * Only supports letters, numbers, underscores, spaces, commas, decimal points (supports multiple field sorting)
     */
    var SQL_PATTERN: String = "[a-zA-Z0-9_\\ \\,\\.]+"

    /**
     * Check characters to prevent injection bypass
     */
    @JvmStatic
    fun escapeOrderBySql(value: String): String? {
        if (isNotEmpty(value) && !isValidOrderBySql(value)) {
            throw BaseException("Parameter does not comply with specifications, cannot query")
        }
        return value
    }

    /**
     * Verify that order by syntax complies with specifications
     */
    fun isValidOrderBySql(value: String): Boolean {
        return value.matches(SQL_PATTERN.toRegex())
    }
}
