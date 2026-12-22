package edu.kcg.m25w7497.common.annotation

/**
 * Common web layer log record annotation
 *
 * @since 1.0, 2019-01-16
 */
@MustBeDocumented
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY_GETTER, AnnotationTarget.PROPERTY_SETTER)
annotation class WebLog(
    /**
     * Custom log method name
     *
     * @return
     */
    val value: String = "",
    /**
     * Whether to ignore printing
     *
     * @return
     */
    val ignore: Boolean = false,
    /**
     * Whether to print return parameters
     *
     * @return
     */
    val logReturn: Boolean = false
)
