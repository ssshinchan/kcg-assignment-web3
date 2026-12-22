package edu.kcg.m25w7497.common.utils.spring

import edu.kcg.m25w7497.common.utils.StringUtils
import org.springframework.aop.framework.AopContext
import org.springframework.beans.BeansException
import org.springframework.beans.factory.NoSuchBeanDefinitionException
import org.springframework.beans.factory.config.BeanFactoryPostProcessor
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.stereotype.Component

/**
 * Spring utility class for getting beans in non-spring managed environments
 *
 */
@Component
class SpringUtils : BeanFactoryPostProcessor, ApplicationContextAware {
    @Throws(BeansException::class)
    override fun postProcessBeanFactory(beanFactory: ConfigurableListableBeanFactory) {
        Companion.beanFactory = beanFactory
    }

    @Throws(BeansException::class)
    override fun setApplicationContext(applicationContext: ApplicationContext) {
        Companion.applicationContext = applicationContext
    }

    companion object {
        /** Spring application context environment  */
        private var beanFactory: ConfigurableListableBeanFactory? = null

        private var applicationContext: ApplicationContext? = null

        /**
         * Get object
         *
         * @param name
         * @return Object An instance of the bean registered with the given name
         * @throws BeansException
         */
        @JvmStatic
        @Throws(BeansException::class)
        fun <T> getBean(name: String): T? {
            return beanFactory!!.getBean(name) as T
        }

        /**
         * Get object of type requiredType
         *
         * @param clz
         * @return
         * @throws BeansException
         */
        @Throws(BeansException::class)
        fun <T : Any> getBean(clz: Class<T>): T {
            return beanFactory!!.getBean(clz)
        }

        /**
         * Returns true if BeanFactory contains a bean definition matching the given name
         *
         * @param name
         * @return boolean
         */
        fun containsBean(name: String): Boolean {
            return beanFactory!!.containsBean(name)
        }

        /**
         * Determine whether the bean definition registered with the given name is a singleton or a prototype.
         * Throws an exception (NoSuchBeanDefinitionException) if no bean definition with the given name is found
         *
         * @param name
         * @return boolean
         * @throws NoSuchBeanDefinitionException
         */
        @Throws(NoSuchBeanDefinitionException::class)
        fun isSingleton(name: String): Boolean {
            return beanFactory!!.isSingleton(name)
        }

        /**
         * @param name
         * @return Class Type of the registered object
         * @throws NoSuchBeanDefinitionException
         */
        @Throws(NoSuchBeanDefinitionException::class)
        fun getType(name: String): Class<*>? {
            return beanFactory!!.getType(name)
        }

        /**
         * Returns aliases if the given bean name has aliases in the bean definition
         *
         * @param name
         * @return
         * @throws NoSuchBeanDefinitionException
         */
        @Throws(NoSuchBeanDefinitionException::class)
        fun getAliases(name: String): Array<String?> {
            return beanFactory!!.getAliases(name)
        }

        /**
         * Get AOP proxy object
         *
         * @param invoker
         * @return
         */
        fun <T> getAopProxy(invoker: T?): T? {
            return AopContext.currentProxy() as T
        }

        val activeProfiles: Array<String?>
            /**
             * Get current environment configuration, returns null if not configured
             *
             * @return Current environment configuration
             */
            get() = applicationContext!!.getEnvironment().getActiveProfiles()

        val activeProfile: String?
            /**
             * Get current environment configuration, returns only the first one when multiple configurations exist
             *
             * @return Current environment configuration
             */
            get() {
                val activeProfiles = activeProfiles
                return if (activeProfiles.isNotEmpty()) activeProfiles[0] else null
            }
    }
}
