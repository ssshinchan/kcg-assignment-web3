package edu.kcg.m25w7497.system.dto

import com.fasterxml.jackson.annotation.JsonInclude

/**
 * Route configuration information
 *
 * @since 1.0  2020-12-11
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
class RouterVo {
    /**
     * Route name
     */
    var name: String? = null

    /**
     * Route path
     */
    var path: String? = null

    /**
     * Whether to hide route, when set to true the route will not appear in sidebar
     */
    var hidden: Boolean = false

    /**
     * Redirect address, when set to noRedirect the route cannot be clicked in breadcrumb navigation
     */
    var redirect: String? = null

    /**
     * Component address
     */
    var component: String? = null

    /**
     * When a route has more than one children declared, it automatically becomes nested mode--like component page
     */
    var alwaysShow: Boolean? = null

    /**
     * Other elements
     */
    var meta: MetaVo? = null

    /**
     * Child routes
     */
    var children: MutableList<RouterVo?>? = null
}
