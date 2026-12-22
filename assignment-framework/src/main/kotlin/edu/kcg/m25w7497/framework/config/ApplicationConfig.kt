package edu.kcg.m25w7497.framework.config

import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.EnableAspectJAutoProxy

/**
 * Application annotation configuration
 *
 */
@Configuration // Expose proxy object through AOP framework, AopContext can access
@EnableAspectJAutoProxy(exposeProxy = true)
class ApplicationConfig
