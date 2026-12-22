package edu.kcg.m25w7497.framework.aspectj

import edu.kcg.m25w7497.common.annotation.DataSource
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.framework.datasource.DynamicDataSourceContextHolder
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Pointcut
import org.aspectj.lang.reflect.MethodSignature
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.core.annotation.AnnotationUtils
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import java.util.*

/**
 * Multi-datasource processing
 *
 */
@Aspect
@Order(1)
@Component
class DataSourceAspect {
    protected var logger: Logger? = LoggerFactory.getLogger(javaClass)

    @Pointcut(
        ("@annotation(edu.kcg.m25w7497.common.annotation.DataSource)"
                + "|| @within(edu.kcg.m25w7497.common.annotation.DataSource)")
    )
    fun dsPointCut() {
    }

    @Around("dsPointCut()")
    @Throws(Throwable::class)
    fun around(point: ProceedingJoinPoint): Any? {
        val dataSource = getDataSource(point)

        if (isNotNull(dataSource)) {
            DynamicDataSourceContextHolder.dataSourceType = dataSource!!.value.name
        }

        try {
            return point.proceed()
        } finally {
            // Destroy datasource after method execution
            DynamicDataSourceContextHolder.clearDataSourceType()
        }
    }

    /**
     * Get the datasource to switch to
     */
    fun getDataSource(point: ProceedingJoinPoint): DataSource? {
        val signature = point.getSignature() as MethodSignature
        val dataSource = AnnotationUtils.findAnnotation<DataSource>(signature.getMethod(), DataSource::class.java)
        if (Objects.nonNull(dataSource)) {
            return dataSource
        }

        return AnnotationUtils.findAnnotation<DataSource>(signature.getDeclaringType(), DataSource::class.java)
    }
}
