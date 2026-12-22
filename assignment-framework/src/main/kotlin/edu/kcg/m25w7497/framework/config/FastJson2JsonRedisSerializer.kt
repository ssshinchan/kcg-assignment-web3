package edu.kcg.m25w7497.framework.config

import com.alibaba.fastjson.JSON
import com.alibaba.fastjson.parser.ParserConfig
import com.alibaba.fastjson.serializer.SerializeConfig
import com.alibaba.fastjson.serializer.SerializerFeature
import com.fasterxml.jackson.databind.JavaType
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.type.TypeFactory
import edu.kcg.m25w7497.common.core.domain.model.LoginUser
import org.springframework.data.redis.serializer.RedisSerializer
import org.springframework.data.redis.serializer.SerializationException
import org.springframework.util.Assert
import java.nio.charset.Charset

/**
 * Redis uses FastJson serialization
 *
 */
class FastJson2JsonRedisSerializer<T>(private val clazz: Class<T?>?) : RedisSerializer<T?> {
    @Suppress("unused")
    private var objectMapper = ObjectMapper()

    @Throws(SerializationException::class)
    override fun serialize(t: T?): ByteArray? {
        if (t == null) {
            return ByteArray(0)
        }
        return JSON.toJSONString(t, SerializerFeature.WriteClassName).toByteArray(DEFAULT_CHARSET)
    }

    @Throws(SerializationException::class)
    override fun deserialize(bytes: ByteArray?): T? {
        if (bytes == null || bytes.size <= 0) {
            return null
        }
        val str = String(bytes, DEFAULT_CHARSET)

        return JSON.parseObject<T?>(str, clazz)
    }

    fun setObjectMapper(objectMapper: ObjectMapper?) {
        Assert.notNull(objectMapper, "'objectMapper' must not be null")
        this.objectMapper = objectMapper!!
    }

    protected fun getJavaType(clazz: Class<*>): JavaType? {
        return TypeFactory.defaultInstance().constructType(clazz)
    }

    companion object {
        val DEFAULT_CHARSET: Charset = Charset.forName("UTF-8")

        init {
            ParserConfig.getGlobalInstance().setAutoTypeSupport(true)
            // Explicitly add LoginUser class to allowed types
            ParserConfig.getGlobalInstance().addAccept("edu.kcg.m25w7497.common.core.domain.model.LoginUser")
        }
    }
}
