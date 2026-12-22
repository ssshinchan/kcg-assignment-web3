package edu.kcg.m25w7497.common.core.page

import edu.kcg.m25w7497.common.utils.ServletUtils

/**
 * Table data processing
 *
 */
object TableSupport {
    /**
     * Current record start index
     */
    const val PAGE_NUM: String = "pageNum"

    /**
     * Number of records per page
     */
    const val PAGE_SIZE: String = "pageSize"

    /**
     * Sort column
     */
    const val ORDER_BY_COLUMN: String = "orderByColumn"

    /**
     * Sort direction "desc" or "asc"
     */
    const val IS_ASC: String = "isAsc"

    val pageDomain: PageDomain
        /**
         * Wrap pagination object
         */
        get() {
            val pageDomain = PageDomain()
            pageDomain.pageNum = ServletUtils.getParameterToInt(PAGE_NUM)
            pageDomain.pageSize = ServletUtils.getParameterToInt(PAGE_SIZE)
            pageDomain.orderByColumn = ServletUtils.getParameter(ORDER_BY_COLUMN)
            pageDomain.isAsc = ServletUtils.getParameter(IS_ASC)
            return pageDomain
        }

    @JvmStatic
    fun buildPageRequest(): PageDomain {
        return pageDomain
    }
}
