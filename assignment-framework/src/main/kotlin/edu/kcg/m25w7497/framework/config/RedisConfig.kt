package edu.kcg.m25w7497.framework.config

import com.fasterxml.jackson.annotation.JsonAutoDetect
import com.fasterxml.jackson.annotation.PropertyAccessor
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.cache.annotation.CachingConfigurerSupport
import org.springframework.cache.annotation.EnableCaching
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.serializer.StringRedisSerializer

/**
 * Redis configuration
 *
 */
@Configuration
@EnableCaching
class RedisConfig : CachingConfigurerSupport() {
    @Bean
    fun redisTemplate(connectionFactory: RedisConnectionFactory): RedisTemplate<String, Any> {
        val template = RedisTemplate<String, Any>()
        template.setConnectionFactory(connectionFactory)

        @Suppress("UNCHECKED_CAST")
        val serializer: FastJson2JsonRedisSerializer<*> = FastJson2JsonRedisSerializer<Any?>(Any::class.java as Class<Any?>)

        val mapper = ObjectMapper()
        mapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY)
        mapper.enableDefaultTyping(ObjectMapper.DefaultTyping.NON_FINAL)
        serializer.setObjectMapper(mapper)

        template.setValueSerializer(serializer)
        // Use StringRedisSerializer to serialize and deserialize redis key values
        template.setKeySerializer(StringRedisSerializer())
        template.afterPropertiesSet()
        return template
    }
}
