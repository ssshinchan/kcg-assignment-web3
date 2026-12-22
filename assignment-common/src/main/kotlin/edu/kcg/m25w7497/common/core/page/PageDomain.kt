package edu.kcg.m25w7497.common.core.page

import edu.kcg.m25w7497.common.utils.StringUtils

/**
 * Pagination data
 *
 */
class PageDomain {
    /**
     * Current record start index
     */
    var pageNum: Int? = DEFAULT_PAGE_NO

    /**
     * Number of records per page
     */
    var pageSize: Int? = DEFAULT_PAGE_SIZE

    /**
     * Sort column
     */
    var orderByColumn: String? = null

    /**
     * Sort direction desc or asc
     */
    var isAsc: String? = "asc"

    val orderBy: String
        get() {
            if (StringUtils.isEmpty(orderByColumn)) {
                return ""
            }
            return StringUtils.toUnderScoreCase(orderByColumn) + " " + isAsc
        }

    val pageNo: Int
        get() = if (this.pageNum == null || this.pageNum!! <= 0) DEFAULT_PAGE_NO else this.pageNum!! - 1

    companion object {
        const val DEFAULT_PAGE_NO: Int = 0
        const val DEFAULT_PAGE_SIZE: Int = 10
    }
}
