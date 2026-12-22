package edu.kcg.m25w7497.common.exception.user

/**
 * User password incorrect or non-compliant exception class
 *
 */
class UserPasswordNotMatchException : UserException("user.password.not.match", null) {
    companion object {
        private const val serialVersionUID = 1L
    }
}
