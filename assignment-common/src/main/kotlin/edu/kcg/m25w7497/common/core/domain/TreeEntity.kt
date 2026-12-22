package edu.kcg.m25w7497.common.core.domain

/**
 * Tree base class
 *
 */
open class TreeEntity : BaseEntity() {
    /**
     * Parent menu name
     */
    var parentName: String? = null

    /**
     * Parent menu ID
     */
    var parentId: Long? = null

    /**
     * Display order
     */
    var orderNum: Int? = null

    /**
     * Ancestor list
     */
    var ancestors: String? = null

    /**
     * Child departments
     */
    var children: MutableList<*>? = ArrayList<Any?>()

    companion object {
        private const val serialVersionUID = 1L
    }
}
