package edu.kcg.m25w7497.common.annotation

import java.math.BigDecimal

/**
 * Custom export Excel data annotation
 *
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FIELD)
annotation class Excel(
    /**
     * Sort order in Excel when exporting
     */
    val sort: Int = Int.MAX_VALUE,
    /**
     * Name exported to Excel
     */
    val name: String = "",
    /**
     * Date format, such as: yyyy-MM-dd
     */
    val dateFormat: String = "",
    /**
     * If it is a dictionary type, please set the dictionary type value (such as: sys_user_sex)
     */
    val dictType: String = "",
    /**
     * Read content to expression (such as: 0=Male,1=Female,2=Unknown)
     */
    val readConverterExp: String = "",
    /**
     * Separator, read string group content
     */
    val separator: String = ",",
    /**
     * BigDecimal precision Default: -1 (BigDecimal formatting not enabled by default)
     */
    val scale: Int = -1,
    /**
     * BigDecimal rounding rule Default: BigDecimal.ROUND_HALF_EVEN
     */
    val roundingMode: Int = BigDecimal.ROUND_HALF_EVEN,
    /**
     * Export type (0 numeric, 1 string)
     */
    val cellType: ColumnType = ColumnType.STRING,
    /**
     * Height of each column in Excel when exporting, unit is characters
     */
    val height: Double = 14.0,
    /**
     * Width of each column in Excel when exporting, unit is characters
     */
    val width: Double = 16.0,
    /**
     * Text suffix, such as % making 90 become 90%
     */
    val suffix: String = "",
    /**
     * Default value when value is empty
     */
    val defaultValue: String = "",
    /**
     * Prompt message
     */
    val prompt: String = "",
    /**
     * Set column content that can only be selected but not entered
     */
    val combo: Array<String> = [],
    /**
     * Whether to export data, for requirement: sometimes we need to export a template, the title is needed but the content needs to be filled in by the user
     */
    val isExport: Boolean = true,
    /**
     * Property name in another class, supports multi-level retrieval, separated by dots
     */
    val targetAttr: String = "",
    /**
     * Whether to automatically count data, append a row of total statistics at the end
     */
    val isStatistics: Boolean = false,
    /**
     * Export field alignment (0: default; 1: left; 2: center; 3: right)
     */
    val align: Align = Align.AUTO,
    /**
     * Field type (0: export and import; 1: export only; 2: import only)
     */
    val type: Type = Type.ALL
) {
    enum class Align(private val value: Int) {
        AUTO(0), LEFT(1), CENTER(2), RIGHT(3);

        fun value(): Int {
            return this.value
        }
    }

    enum class Type(private val value: Int) {
        ALL(0), EXPORT(1), IMPORT(2);

        fun value(): Int {
            return this.value
        }
    }

    enum class ColumnType(private val value: Int) {
        NUMERIC(0), STRING(1);

        fun value(): Int {
            return this.value
        }
    }
}