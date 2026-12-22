package edu.kcg.m25w7497.common.exception.user

/**
 * Captcha expired exception class
 *
 */
class CaptchaExpireException : UserException("user.jcaptcha.expire", null) {
    companion object {
        private const val serialVersionUID = 1L
    }
}
