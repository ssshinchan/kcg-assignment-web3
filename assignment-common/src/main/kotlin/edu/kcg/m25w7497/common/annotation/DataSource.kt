package edu.kcg.m25w7497.common.annotation

import edu.kcg.m25w7497.common.enums.DataSourceType
import java.lang.annotation.Inherited

/**
 * Custom multi-data source switching annotation
 *
 *
 * Priority: Method first, then class. If method overrides the data source type on the class, the method takes precedence, otherwise the class takes precedence
 *
 */
@Target(
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.CLASS
)
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
@Inherited
annotation class DataSource(
    /**
     * Switch data source name
     */
    val value: DataSourceType = DataSourceType.MASTER
)
