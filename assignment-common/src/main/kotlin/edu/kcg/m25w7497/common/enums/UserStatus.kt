package edu.kcg.m25w7497.common.enums

/**
 * User status
 *
 */
enum class UserStatus(@JvmField val code: String, val info: String) {
    OK("0", "Normal"), DISABLE("1", "Disabled"), DELETED("2", "Deleted")
}
