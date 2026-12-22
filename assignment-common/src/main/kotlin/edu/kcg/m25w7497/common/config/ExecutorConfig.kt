package edu.kcg.m25w7497.common.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Configuration
class ExecutorConfig {
    @Bean(value = ["microSvcExecutor"], destroyMethod = "shutdown")
    fun microSvcExecutor(): ExecutorService {
        return Executors.newCachedThreadPool()
    }
}