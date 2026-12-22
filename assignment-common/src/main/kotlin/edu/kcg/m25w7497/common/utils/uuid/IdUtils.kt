package edu.kcg.m25w7497.common.utils.uuid

/**
 * ID generator utility class
 *
 */
object IdUtils {
    /**
     * Get random UUID
     *
     * @return Random UUID
     */
    @JvmStatic
    fun randomUUID(): String {
        return UUID.randomUUID().toString()
    }

    /**
     * Simplified UUID, removes hyphens
     *
     * @return Simplified UUID, removes hyphens
     */
    @JvmStatic
    fun simpleUUID(): String {
        return UUID.randomUUID().toString(true)
    }

    /**
     * Get random UUID, uses ThreadLocalRandom with better performance to generate UUID
     *
     * @return Random UUID
     */
    @JvmStatic
    fun fastUUID(): String {
        return UUID.fastUUID().toString()
    }

    /**
     * Simplified UUID, removes hyphens, uses ThreadLocalRandom with better performance to generate UUID
     *
     * @return Simplified UUID, removes hyphens
     */
    @JvmStatic
    fun fastSimpleUUID(): String {
        return UUID.fastUUID().toString(true)
    }
}
