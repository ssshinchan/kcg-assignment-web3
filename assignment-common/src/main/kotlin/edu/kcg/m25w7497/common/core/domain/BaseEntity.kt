package edu.kcg.m25w7497.common.core.domain

import java.io.Serializable

/**
 * Entity base class
 *
 */
open class BaseEntity : Serializable {
    /**
     * Search value
     */
    var searchValue: String? = null


    /**
     * Request parameters
     */
    var params: MutableMap<String?, Any?>? = null
        get() {
            if (field == null) {
                field = HashMap<String?, Any?>()
            }
            return field
        }


    companion object {
        private const val serialVersionUID = 1L
    }
}
