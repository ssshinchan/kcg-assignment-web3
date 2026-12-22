package edu.kcg.m25w7497.common.exception.user

/**
 * Captcha error exception class
 *
 */
class CaptchaException : UserException("user.jcaptcha.error", null) {
    companion object {
        private const val serialVersionUID = 1L
    }
}
