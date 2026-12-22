package edu.kcg.m25w7497.common.utils.reflect

import edu.kcg.m25w7497.common.core.text.Convert.toBool
import edu.kcg.m25w7497.common.core.text.Convert.toDouble
import edu.kcg.m25w7497.common.core.text.Convert.toFloat
import edu.kcg.m25w7497.common.core.text.Convert.toInt
import edu.kcg.m25w7497.common.core.text.Convert.toLong
import edu.kcg.m25w7497.common.core.text.Convert.toStr
import edu.kcg.m25w7497.common.utils.DateUtils.parseDate
import org.apache.commons.lang3.StringUtils
import org.apache.commons.lang3.Validate
import org.apache.poi.ss.usermodel.DateUtil
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.lang.reflect.*
import java.util.*

/**
 * Reflection utility class. Provides calling getter/setter methods, accessing private variables,
 * calling private methods, getting generic type Class, utilities for AOP-proxied real classes, etc.
 *
 */
object ReflectUtils {
    private const val SETTER_PREFIX = "set"

    private const val GETTER_PREFIX = "get"

    private const val CGLIB_CLASS_SEPARATOR = "$$"

    private val logger: Logger = LoggerFactory.getLogger(ReflectUtils::class.java)

    /**
     * Call Getter method.
     * Supports multi-level, such as: objectName.objectName.method
     */
    fun <E> invokeGetter(obj: Any?, propertyName: String?): E? {
        var `object` = obj
        for (name in StringUtils.split(propertyName, ".")) {
            val getterMethodName = GETTER_PREFIX + StringUtils.capitalize(name)
            `object` = invokeMethod<Any?>(`object`, getterMethodName, arrayOf<Class<*>?>(), arrayOf<Any?>())
        }
        return `object` as E?
    }

    /**
     * Call Setter method, only matches method name.
     * Supports multi-level, such as: objectName.objectName.method
     */
    fun <E> invokeSetter(obj: Any?, propertyName: String?, value: E?) {
        var `object` = obj
        val names = StringUtils.split(propertyName, ".")
        for (i in names!!.indices) {
            if (i < names.size - 1) {
                val getterMethodName = GETTER_PREFIX + StringUtils.capitalize(names[i])
                `object` = invokeMethod<Any>(`object`, getterMethodName, arrayOf<Class<*>?>(), arrayOf<Any?>())
            } else {
                val setterMethodName = SETTER_PREFIX + StringUtils.capitalize(names[i])
                invokeMethodByName<Any?>(`object`, setterMethodName, arrayOf<Any?>(value))
            }
        }
    }

    /**
     * Directly read object property value, ignoring private/protected modifiers, without getter function.
     */
    fun <E> getFieldValue(obj: Any?, fieldName: String): E? {
        val field = getAccessibleField(obj, fieldName)
        if (field == null) {
            logger.debug("In [" + obj!!.javaClass + "], field [" + fieldName + "] not found")
            return null
        }
        var result: E? = null
        try {
            result = field.get(obj) as E?
        } catch (e: IllegalAccessException) {
            logger.error("Impossible exception{}", e.message)
        }
        return result
    }

    /**
     * Directly set object property value, ignoring private/protected modifiers, without setter function.
     */
    fun <E> setFieldValue(obj: Any?, fieldName: String, value: E?) {
        val field = getAccessibleField(obj, fieldName)
        if (field == null) {
            // throw new IllegalArgumentException("In [" + obj.getClass() + "], field [" + fieldName + "] not found");
            logger.debug("In [" + obj!!.javaClass + "], field [" + fieldName + "] not found")
            return
        }
        try {
            field.set(obj, value)
        } catch (e: IllegalAccessException) {
            logger.error("Impossible exception: {}", e.message)
        }
    }

    /**
     * Directly call object method, ignoring private/protected modifiers.
     * For one-time calls, otherwise use getAccessibleMethod() to get Method and call repeatedly.
     * Matches method name + parameter type,
     */
    fun <E> invokeMethod(
        obj: Any?, methodName: String?, parameterTypes: Array<Class<*>?>,
        args: Array<Any?>
    ): E? {
        if (obj == null || methodName == null) {
            return null
        }
        val method = getAccessibleMethod(obj, methodName, *parameterTypes)
        if (method == null) {
            logger.debug("In [" + obj.javaClass + "], method [" + methodName + "] not found")
            return null
        }
        try {
            return method.invoke(obj, *args) as E?
        } catch (e: Exception) {
            val msg = "method: " + method + ", obj: " + obj + ", args: " + args + ""
            throw convertReflectionExceptionToUnchecked(msg, e)
        }
    }

    /**
     * Directly call object method, ignoring private/protected modifiers,
     * For one-time calls, otherwise use getAccessibleMethodByName() to get Method and call repeatedly.
     * Only matches function name, if multiple same-name functions exist, call the first one.
     */
    fun <E> invokeMethodByName(obj: Any?, methodName: String, args: Array<Any?>): E? {
        val method = getAccessibleMethodByName(obj, methodName, args.size)
        if (method == null) {
            // If empty, no error, return null directly.
            logger.debug("In [" + obj!!.javaClass + "], method [" + methodName + "] not found")
            return null
        }
        try {
            // Type conversion (convert parameter data type to target method parameter type)
            val cs = method.getParameterTypes()
            for (i in cs.indices) {
                if (args[i] != null && args[i]!!.javaClass != cs[i]) {
                    if (cs[i] == String::class.java) {
                        args[i] = toStr(args[i])
                        if (StringUtils.endsWith(args[i] as String?, ".0")) {
                            args[i] = StringUtils.substringBefore(args[i] as String?, ".0")
                        }
                    } else if (cs[i] == Int::class.java) {
                        args[i] = toInt(args[i])
                    } else if (cs[i] == Long::class.java) {
                        args[i] = toLong(args[i])
                    } else if (cs[i] == Double::class.java) {
                        args[i] = toDouble(args[i])
                    } else if (cs[i] == Float::class.java) {
                        args[i] = toFloat(args[i])
                    } else if (cs[i] == Date::class.java) {
                        if (args[i] is String) {
                            args[i] = parseDate(args[i])
                        } else {
                            args[i] = DateUtil.getJavaDate((args[i] as kotlin.Double?)!!)
                        }
                    } else if (cs[i] == Boolean::class.javaPrimitiveType || cs[i] == Boolean::class.java) {
                        args[i] = toBool(args[i])
                    }
                }
            }
            return method.invoke(obj, *args) as E?
        } catch (e: Exception) {
            val msg = "method: " + method + ", obj: " + obj + ", args: " + args + ""
            throw convertReflectionExceptionToUnchecked(msg, e)
        }
    }

    /**
     * Loop upward transformation, get object's DeclaredField, and force set to accessible.
     * If still not found after upward transformation to Object, return null.
     */
    fun getAccessibleField(obj: Any?, fieldName: String): Field? {
        // If empty, no error. Return null directly
        if (obj == null) {
            return null
        }
        Validate.notBlank<String?>(fieldName, "fieldName can't be blank")
        var superClass: Class<*> = obj.javaClass
        while (superClass != Any::class.java) {
            try {
                val field = superClass.getDeclaredField(fieldName)
                makeAccessible(field)
                return field
            } catch (e: NoSuchFieldException) {
                superClass = superClass.getSuperclass()
                continue
            }
            superClass = superClass.getSuperclass()
        }
        return null
    }

    /**
     * Loop upward transformation, get object's DeclaredMethod, and force set to accessible.
     * If still not found after upward transformation to Object, return null.
     * Matches function name + parameter type.
     * For methods that need to be called multiple times. First use this function to get Method, then call Method.invoke(Object obj, Object... args)
     */
    fun getAccessibleMethod(
        obj: Any?, methodName: String,
        vararg parameterTypes: Class<*>?
    ): Method? {
        // If empty, no error. Return null directly
        if (obj == null) {
            return null
        }
        Validate.notBlank<String?>(methodName, "methodName can't be blank")
        var searchType: Class<*> = obj.javaClass
        while (searchType != Any::class.java) {
            try {
                val method = searchType.getDeclaredMethod(methodName, *parameterTypes)
                makeAccessible(method)
                return method
            } catch (e: NoSuchMethodException) {
                searchType = searchType.getSuperclass()
                continue
            }
            searchType = searchType.getSuperclass()
        }
        return null
    }

    /**
     * Loop upward transformation, get object's DeclaredMethod, and force set to accessible.
     * If still not found after upward transformation to Object, return null.
     * Only matches function name.
     * For methods that need to be called multiple times. First use this function to get Method, then call Method.invoke(Object obj, Object... args)
     */
    fun getAccessibleMethodByName(obj: Any?, methodName: String, argsNum: Int): Method? {
        // If empty, no error. Return null directly
        if (obj == null) {
            return null
        }
        Validate.notBlank<String?>(methodName, "methodName can't be blank")
        var searchType: Class<*> = obj.javaClass
        while (searchType != Any::class.java) {
            val methods = searchType.getDeclaredMethods()
            for (method in methods) {
                if (method.getName() == methodName && method.getParameterTypes().size == argsNum) {
                    makeAccessible(method)
                    return method
                }
            }
            searchType = searchType.getSuperclass()
        }
        return null
    }

    /**
     * Change private/protected method to public, try not to call actual change statement, avoid JDK SecurityManager complaint.
     */
    fun makeAccessible(method: Method) {
        if ((!Modifier.isPublic(method.getModifiers()) || !Modifier.isPublic(method.getDeclaringClass().getModifiers()))
            && !method.isAccessible()
        ) {
            method.setAccessible(true)
        }
    }

    /**
     * Change private/protected member variable to public, try not to call actual change statement, avoid JDK SecurityManager complaint.
     */
    fun makeAccessible(field: Field) {
        if ((!Modifier.isPublic(field.getModifiers()) || !Modifier.isPublic(
                field.getDeclaringClass().getModifiers()
            ) || Modifier.isFinal(field.getModifiers())) && !field.isAccessible()
        ) {
            field.setAccessible(true)
        }
    }

    /**
     * Through reflection, get the type of generic parameter declared in Class definition, note generic must be defined in parent class
     * If not found, return Object.class.
     */
    @Suppress("UNCHECKED_CAST")
    fun <T> getClassGenricType(clazz: Class<*>): Class<T> {
        return getClassGenricType(clazz, 0) as Class<T>
    }

    /**
     * Through reflection, get the type of generic parameter of parent class declared in Class definition.
     * If not found, return Object.class.
     */
    fun getClassGenricType(clazz: Class<*>, index: Int): Class<*> {
        val genType = clazz.getGenericSuperclass()

        if (genType !is ParameterizedType) {
            logger.debug(clazz.getSimpleName() + "'s superclass not ParameterizedType")
            return Any::class.java
        }

        val params = genType.getActualTypeArguments()

        if (index >= params.size || index < 0) {
            logger.debug(
                ("Index: " + index + ", Size of " + clazz.getSimpleName() + "'s Parameterized Type: "
                        + params.size)
            )
            return Any::class.java
        }
        if (params[index] !is Class<*>) {
            logger.debug(clazz.getSimpleName() + " not set the actual class on superclass generic parameter")
            return Any::class.java
        }

        return (params[index] as java.lang.Class<*>?)!!
    }

    fun getUserClass(instance: Any): Class<*> {
        if (instance == null) {
            throw RuntimeException("Instance must not be null")
        }
        val clazz: Class<*> = instance.javaClass
        if (clazz != null && clazz.getName().contains(CGLIB_CLASS_SEPARATOR)) {
            val superClass: Class<*>? = clazz.getSuperclass()
            if (superClass != null && Any::class.java != superClass) {
                return superClass
            }
        }
        return clazz
    }

    /**
     * Convert checked exception during reflection to unchecked exception.
     */
    fun convertReflectionExceptionToUnchecked(msg: String?, e: Exception?): RuntimeException {
        if (e is IllegalAccessException || e is IllegalArgumentException
            || e is NoSuchMethodException
        ) {
            return IllegalArgumentException(msg, e)
        } else if (e is InvocationTargetException) {
            return RuntimeException(msg, e.getTargetException())
        }
        return RuntimeException(msg, e)
    }
}
