package edu.kcg.m25w7497.common.core.page

import java.io.Serializable

/**
 * Table pagination data object
 *
 */
class TableDataInfo : Serializable {
    /**
     * Total record count
     */
    var total: Long = 0

    /**
     * List data
     */
    var rows: MutableList<*>? = null

    /**
     * Message status code
     */
    var code: Int = 0

    /**
     * Message content
     */
    var msg: String? = null

    /**
     * Table data object
     */
    constructor()

    /**
     * Pagination
     *
     * @param list  List data
     * @param total Total record count
     */
    constructor(list: MutableList<*>?, total: Int) {
        this.rows = list
        this.total = total.toLong()
    }

    companion object {
        private const val serialVersionUID = 1L
    }
}
