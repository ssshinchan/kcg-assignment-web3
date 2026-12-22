package edu.kcg.m25w7497.common.utils.code

/**
 * Common enumeration codes
 *
 * @since 1.0,  2020-12-15
 */
class CommonBizCode {
    /**
     * Delete flag: 1. Deleted 0. Normal
     */
    enum class DelFlag(private val code: String, private val value: String) {
        YES("1", "Deleted"),
        NO("0", "Normal");

        fun getCode(): String = code
        fun getValue(): String = value

        companion object {
            private val ENUM_MAP: MutableMap<String, DelFlag> = HashMap()

            init {
                for (enumInfo in entries) {
                    ENUM_MAP[enumInfo.code] = enumInfo
                }
            }

            fun asEnum(code: String): DelFlag? {
                return ENUM_MAP[code]
            }
        }
    }
}
