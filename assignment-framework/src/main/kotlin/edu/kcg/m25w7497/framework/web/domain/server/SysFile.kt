package edu.kcg.m25w7497.framework.web.domain.server

/**
 * System file related information
 *
 */
class SysFile {
    /**
     * Disk path
     */
    var dirName: String? = null

    /**
     * Disk type
     */
    var sysTypeName: String? = null

    /**
     * File type
     */
    var typeName: String? = null

    /**
     * Total size
     */
    var total: String? = null

    /**
     * Free size
     */
    var free: String? = null

    /**
     * Used size
     */
    var used: String? = null

    /**
     * Resource usage rate
     */
    var usage: Double = 0.0
}
