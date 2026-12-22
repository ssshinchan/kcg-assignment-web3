package edu.kcg.m25w7497.common.annotation

/**
 * Excel annotation collection
 *
 */
@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class Excels(vararg val value: Excel)
