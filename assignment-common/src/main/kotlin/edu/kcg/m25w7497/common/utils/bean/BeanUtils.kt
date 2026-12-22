package edu.kcg.m25w7497.common.utils.bean

import java.lang.reflect.Method
import java.util.regex.Pattern

/**
 * Bean utility class
 *
 */
object BeanUtils {
    /** Index where property name starts in bean method name  */
    private const val BEAN_METHOD_PROP_INDEX = 3

    /** * Regular expression matching getter methods  */
    private val GET_PATTERN: Pattern = Pattern.compile("get(\\p{javaUpperCase}\\w*)")

    /** * Regular expression matching setter methods  */
    private val SET_PATTERN: Pattern = Pattern.compile("set(\\p{javaUpperCase}\\w*)")

    /**
     * Bean property copy utility method.
     *
     * @param dest Target object
     * @param src Source object
     */
    fun copyProperties(src: Any?, dest: Any?) {
        if (src == null || dest == null) {
            return
        }
        try {
            org.springframework.beans.BeanUtils.copyProperties(src, dest)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Bean property copy utility method.
     *
     * @param dest Target object
     * @param src Source object
     */
    fun copyBeanProp(dest: Any, src: Any) {
        try {
            org.springframework.beans.BeanUtils.copyProperties(src, dest)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Get setter methods of an object.
     *
     * @param obj Object
     * @return List of setter methods
     */
    fun getSetterMethods(obj: Any): MutableList<Method?> {
        // Setter method list
        val setterMethods: MutableList<Method?> = ArrayList<Method?>()

        // Get all methods
        val methods = obj.javaClass.methods

        // Find setter methods
        for (method in methods) {
            val m = SET_PATTERN.matcher(method.name)
            if (m.matches() && method.parameterTypes.size == 1) {
                setterMethods.add(method)
            }
        }
        // Return setter method list
        return setterMethods
    }

    /**
     * Get getter methods of an object.
     *
     * @param obj Object
     * @return List of getter methods
     */
    fun getGetterMethods(obj: Any): MutableList<Method?> {
        // Getter method list
        val getterMethods: MutableList<Method?> = ArrayList<Method?>()
        // Get all methods
        val methods = obj.javaClass.methods
        // Find getter methods
        for (method in methods) {
            val m = GET_PATTERN.matcher(method.name)
            if (m.matches() && method.parameterTypes.size == 0) {
                getterMethods.add(method)
            }
        }
        // Return getter method list
        return getterMethods
    }

    /**
     * Check if property names in Bean method names are equal.<br></br>
     * For example, getName() and setName() have the same property name,
     * getName() and setAge() have different property names.
     *
     * @param m1 Method name 1
     * @param m2 Method name 2
     * @return true if property names are the same, false otherwise
     */
    fun isMethodPropEquals(m1: String, m2: String): Boolean {
        return m1.substring(BEAN_METHOD_PROP_INDEX) == m2.substring(BEAN_METHOD_PROP_INDEX)
    }
}
