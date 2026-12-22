package edu.kcg.m25w7497.common.constant

/**
 * Return status code
 *
 */
object HttpStatus {
    /**
     * Operation successful
     */
    const val SUCCESS: Int = 200

    /**
     * Object created successfully
     */
    const val CREATED: Int = 201

    /**
     * Request has been accepted
     */
    const val ACCEPTED: Int = 202

    /**
     * Operation executed successfully, but no data returned
     */
    const val NO_CONTENT: Int = 204

    /**
     * Resource has been removed
     */
    const val MOVED_PERM: Int = 301

    /**
     * Redirect
     */
    const val SEE_OTHER: Int = 303

    /**
     * Resource not modified
     */
    const val NOT_MODIFIED: Int = 304

    /**
     * Parameter list error (missing, format mismatch)
     */
    const val BAD_REQUEST: Int = 400

    /**
     * Unauthorized
     */
    const val UNAUTHORIZED: Int = 401

    /**
     * Access restricted, authorization expired
     */
    const val FORBIDDEN: Int = 403

    /**
     * Resource, service not found
     */
    const val NOT_FOUND: Int = 404

    /**
     * HTTP method not allowed
     */
    const val BAD_METHOD: Int = 405

    /**
     * Resource conflict, or resource locked
     */
    const val CONFLICT: Int = 409

    /**
     * Unsupported data, media type
     */
    const val UNSUPPORTED_TYPE: Int = 415

    /**
     * Internal system error
     */
    const val ERROR: Int = 500

    /**
     * Interface not implemented
     */
    const val NOT_IMPLEMENTED: Int = 501
}
