package edu.kcg.m25w7497.common.enums

import org.springframework.lang.Nullable

/**
 * HTTP request method
 *
 */
enum class HttpMethod {
    GET, HEAD, POST, PUT, PATCH, DELETE, OPTIONS, TRACE;

    fun matches(method: String?): Boolean {
        return (this == resolve(method))
    }

    companion object {
        private val mappings: MutableMap<String?, HttpMethod?> = HashMap<String?, HttpMethod?>(16)

        init {
            for (httpMethod in HttpMethod.entries) {
                mappings.put(httpMethod.name, httpMethod)
            }
        }

        @Nullable
        fun resolve(@Nullable method: String?): HttpMethod? {
            return (if (method != null) mappings.get(method) else null)
        }
    }
}
