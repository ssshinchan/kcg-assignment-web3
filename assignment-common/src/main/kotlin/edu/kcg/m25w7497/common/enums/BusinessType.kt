package edu.kcg.m25w7497.common.enums

/**
 * Business operation type
 *
 */
enum class BusinessType(val code: Int) {
    /**
     * Other
     */
    OTHER(0),

    /**
     * Insert
     */
    INSERT(1),

    /**
     * Update
     */
    UPDATE(2),

    /**
     * Delete
     */
    DELETE(3),

    /**
     * Grant
     */
    GRANT(4),

    /**
     * Export
     */
    EXPORT(5),

    /**
     * Import
     */
    IMPORT(6),

    /**
     * Force logout
     */
    FORCE(7),

    /**
     * Clean data
     */
    CLEAN(9),
}
