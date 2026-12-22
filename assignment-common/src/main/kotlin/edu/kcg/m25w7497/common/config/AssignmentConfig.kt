package edu.kcg.m25w7497.common.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

/**
 * Read project related configuration
 *
 */
@Component
@ConfigurationProperties(prefix = "assignment")
class AssignmentConfig {
    /**
     * Project name
     */
    var name: String? = null

    /**
     * Version
     */
    var version: String? = null

    /**
     * Copyright year
     */
    var copyrightYear: String? = null

    /**
     * Demo mode switch
     */
    var isDemoEnabled: Boolean = false

    fun setProfile(profile: String?) {
        Companion.profile = profile
    }

    fun setAddressEnabled(addressEnabled: Boolean) {
        isAddressEnabled = addressEnabled
    }

    companion object {
        /**
         * Upload path
         */
        @JvmStatic
        var profile: String? = null
            private set

        /**
         * Get address switch
         */
        var isAddressEnabled: Boolean = false
            private set

        @JvmStatic
        val avatarPath: String
            /**
             * Get avatar upload path
             */
            get() = profile + "/avatar"

        @JvmStatic
        val downloadPath: String
            /**
             * Get download path
             */
            get() = profile + "/download/"

        @JvmStatic
        val uploadPath: String
            /**
             * Get upload path
             */
            get() = profile + "/upload"
    }
}