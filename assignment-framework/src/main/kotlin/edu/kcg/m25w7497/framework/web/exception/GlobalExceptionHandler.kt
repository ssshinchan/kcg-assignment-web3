package edu.kcg.m25w7497.framework.web.exception

import edu.kcg.m25w7497.common.constant.HttpStatus
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.exception.BaseException
import edu.kcg.m25w7497.common.exception.CustomException
import edu.kcg.m25w7497.common.exception.DemoModeException
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.AccountExpiredException
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.validation.BindException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.NoHandlerFoundException

/**
 * Global exception handler
 *
 */
@RestControllerAdvice
class GlobalExceptionHandler {
    /**
     * Base exception
     */
    @ExceptionHandler(BaseException::class)
    fun baseException(e: BaseException): AjaxResult {
        return error(e.message)
    }

    /**
     * Business exception
     */
    @ExceptionHandler(CustomException::class)
    fun businessException(e: CustomException): AjaxResult {
        if (isNull(e.code)) {
            return error(e.message)
        }
        return AjaxResult.error(e.code!!, e.message)
    }

    @ExceptionHandler(NoHandlerFoundException::class)
    fun handlerNoFoundException(e: Exception): AjaxResult {
        log.error(e.message, e)
        return error(HttpStatus.NOT_FOUND, "Path does not exist, please check if the path is correct")
    }

    @ExceptionHandler(AccessDeniedException::class)
    fun handleAuthorizationException(e: AccessDeniedException): AjaxResult {
        log.error(e.message)
        return error(HttpStatus.FORBIDDEN, "No permission, please contact administrator for authorization")
    }

    @ExceptionHandler(AccountExpiredException::class)
    fun handleAccountExpiredException(e: AccountExpiredException): AjaxResult {
        log.error(e.message, e)
        return error(e.message)
    }

    @ExceptionHandler(UsernameNotFoundException::class)
    fun handleUsernameNotFoundException(e: UsernameNotFoundException): AjaxResult {
        log.error(e.message, e)
        return error(e.message)
    }

    @ExceptionHandler(Exception::class)
    fun handleException(e: Exception): AjaxResult {
        log.error(e.message, e)
        return error(e.message)
    }

    /**
     * Custom validation exception
     */
    @ExceptionHandler(BindException::class)
    fun validatedBindException(e: BindException): AjaxResult {
        log.error(e.message, e)
        val message = e.getAllErrors().get(0).getDefaultMessage()
        return error(message)
    }

    /**
     * Custom validation exception
     */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun validExceptionHandler(e: MethodArgumentNotValidException): Any {
        log.error(e.message, e)
        val message = e.getBindingResult().getFieldError().getDefaultMessage()
        return error(message)
    }

    /**
     * Demo mode exception
     */
    @ExceptionHandler(DemoModeException::class)
    fun demoModeException(e: DemoModeException?): AjaxResult {
        return error("Demo mode, operation not allowed")
    }

    companion object {
        private val log: Logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
    }
}
