package edu.kcg.m25w7497.framework.aspectj

import edu.kcg.m25w7497.common.annotation.DataScope
import edu.kcg.m25w7497.common.core.domain.BaseEntity
import edu.kcg.m25w7497.common.core.domain.entity.SysUser
import edu.kcg.m25w7497.common.core.domain.model.LoginUser
import edu.kcg.m25w7497.common.utils.ServletUtils.request
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.format
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.spring.SpringUtils
import edu.kcg.m25w7497.framework.web.service.TokenService
import org.aspectj.lang.JoinPoint
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Before
import org.aspectj.lang.annotation.Pointcut
import org.aspectj.lang.reflect.MethodSignature
import org.springframework.stereotype.Component

/**
 * Data filtering processing
 *
 */
@Aspect
@Component
class DataScopeAspect {
    // Configure weave point
    @Pointcut("@annotation(edu.kcg.m25w7497.common.annotation.DataScope)")
    fun dataScopePointCut() {
    }

    @Before("dataScopePointCut()")
    @Throws(Throwable::class)
    fun doBefore(point: JoinPoint) {
        handleDataScope(point)
    }

    protected fun handleDataScope(joinPoint: JoinPoint) {
        // Get annotation
        val controllerDataScope = getAnnotationLog(joinPoint)
        if (controllerDataScope == null) {
            return
        }
        // Get current user
        val loginUser: LoginUser? = SpringUtils.getBean(TokenService::class.java).getLoginUser(request)
        if (isNotNull(loginUser)) {
            val currentUser = loginUser?.user
            // If super admin, do not filter data
            if (isNotNull(currentUser) && !currentUser!!.isAdmin) {
                Companion.dataScopeFilter(
                    joinPoint, currentUser, controllerDataScope.deptAlias,
                    controllerDataScope.userAlias
                )
            }
        }
    }

    /**
     * Check if annotation exists, get it if exists
     */
    private fun getAnnotationLog(joinPoint: JoinPoint): DataScope? {
        val signature = joinPoint.getSignature()
        val methodSignature = signature as MethodSignature
        val method = methodSignature.getMethod()

        if (method != null) {
            return method.getAnnotation<DataScope?>(DataScope::class.java)
        }
        return null
    }

    companion object {
        /**
         * All data permission
         */
        const val DATA_SCOPE_ALL: String = "1"

        /**
         * Custom data permission
         */
        const val DATA_SCOPE_CUSTOM: String = "2"

        /**
         * Department data permission
         */
        const val DATA_SCOPE_DEPT: String = "3"

        /**
         * Department and below data permission
         */
        const val DATA_SCOPE_DEPT_AND_CHILD: String = "4"

        /**
         * Self only data permission
         */
        const val DATA_SCOPE_SELF: String = "5"

        /**
         * Data permission filter keyword
         */
        const val DATA_SCOPE: String = "dataScope"

        /**
         * Data scope filter
         *
         * @param joinPoint Join point
         * @param user User
         * @param userAlias Alias
         */
        fun dataScopeFilter(joinPoint: JoinPoint, user: SysUser, deptAlias: String?, userAlias: String?) {
            var sqlString = StringBuilder()

            for (role in user.roles!!) {
                val dataScope = role!!.dataScope
                if (DATA_SCOPE_ALL == dataScope) {
                    sqlString = StringBuilder()
                    break
                } else if (DATA_SCOPE_CUSTOM == dataScope) {
                    sqlString.append(
                        format(
                            " OR {}.dept_id IN ( SELECT dept_id FROM sys_role_dept WHERE role_id = {} ) ", deptAlias,
                            role.roleId
                        )
                    )
                } else if (DATA_SCOPE_DEPT == dataScope) {
                    sqlString.append(format(" OR {}.dept_id = {} ", deptAlias, user.deptId))
                } else if (DATA_SCOPE_DEPT_AND_CHILD == dataScope) {
                    sqlString.append(
                        format(
                            " OR {}.dept_id IN ( SELECT dept_id FROM sys_dept WHERE dept_id = {} or find_in_set( {} , ancestors ) )",
                            deptAlias, user.deptId, user.deptId
                        )
                    )
                } else if (DATA_SCOPE_SELF == dataScope) {
                    if (StringUtils.isNotBlank(userAlias)) {
                        sqlString.append(format(" OR {}.user_id = {} ", userAlias, user.userId))
                    } else {
                        // Data permission is self only and no userAlias alias, do not query any data
                        sqlString.append(" OR 1=0 ")
                    }
                }
            }

            if (StringUtils.isNotBlank(sqlString.toString())) {
                val params = joinPoint.getArgs()[0]
                if (isNotNull(params) && params is BaseEntity) {
                    val baseEntity = params
                    baseEntity.params!!.put(DATA_SCOPE, " AND (" + sqlString.substring(4) + ")")
                }
            }
        }
    }
}
