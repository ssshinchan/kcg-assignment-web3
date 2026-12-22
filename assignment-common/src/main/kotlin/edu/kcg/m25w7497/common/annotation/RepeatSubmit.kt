package edu.kcg.m25w7497.common.annotation

import java.lang.annotation.Inherited

/**
 * Custom annotation to prevent form repeat submission
 *
 */
@Inherited
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY_GETTER, AnnotationTarget.PROPERTY_SETTER)
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
annotation class RepeatSubmit
