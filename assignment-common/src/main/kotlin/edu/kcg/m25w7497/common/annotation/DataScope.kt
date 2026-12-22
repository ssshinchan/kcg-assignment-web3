package edu.kcg.m25w7497.common.annotation

/**
 * Data permission filter annotation
 *
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY_GETTER, AnnotationTarget.PROPERTY_SETTER)
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
annotation class DataScope(
    /**
     * Department table alias
     */
    val deptAlias: String = "",
    /**
     * User table alias
     */
    val userAlias: String = ""
)
