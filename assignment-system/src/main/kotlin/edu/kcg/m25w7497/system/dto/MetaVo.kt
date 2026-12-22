package edu.kcg.m25w7497.system.dto

import com.fasterxml.jackson.annotation.JsonProperty

/**
 * Route display information
 *
 * @since 1.0  2020-12-11
 */
class MetaVo {
    /**
     * Set the name displayed in sidebar and breadcrumb for this route
     */
    var title: String? = null

    /**
     * Set the icon for this route, corresponding to path src/assets/icons/svg
     */
    var icon: String? = null

    /**
     * Set to true, then will not be cached by <keep-alive>
     */
    var noCache = false

    constructor()

    constructor(title: String?, icon: String?) {
        this.title = title
        this.icon = icon
    }

    constructor(title: String?, icon: String?, noCache: Boolean) {
        this.title = title
        this.icon = icon
        this.noCache = noCache
    }
}
