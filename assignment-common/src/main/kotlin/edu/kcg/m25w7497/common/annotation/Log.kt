package edu.kcg.m25w7497.common.annotation

import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.enums.OperatorType

/**
 * Custom operation log record annotation
 *
 */
@Target(
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER
)
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
annotation class Log(
    /**
     * Module
     */
    val title: String = "",
    /**
     * Function
     */
    val businessType: BusinessType = BusinessType.OTHER,
    /**
     * Operator category
     */
    val operatorType: OperatorType = OperatorType.MANAGE,
    /**
     * Whether to save request parameters
     */
    val isSaveRequestData: Boolean = true
)
