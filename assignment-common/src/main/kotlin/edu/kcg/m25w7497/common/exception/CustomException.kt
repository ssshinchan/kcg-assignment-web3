package edu.kcg.m25w7497.common.exception

/**
 * Custom exception
 *
 */
class CustomException : RuntimeException {
    var code: Int? = null
        private set

    override val message: String?

    constructor(message: String?) : super(message) {
        this.message = message
    }

    constructor(message: String?, code: Int?) : super(message) {
        this.message = message
        this.code = code
    }

    constructor(message: String?, e: Throwable?) : super(message, e) {
        this.message = message
    }

    companion object {
        private const val serialVersionUID = 1L
    }
}
