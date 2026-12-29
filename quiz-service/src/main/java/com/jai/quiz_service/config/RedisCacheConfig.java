package com.jai.quiz_service.config;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.ApplicationRunner;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import com.jai.quiz_service.model.QuestionWrapper;

import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

@Configuration
@EnableCaching
public class RedisCacheConfig implements CachingConfigurer {

    @Override
    public CacheErrorHandler errorHandler() {
        return new LoggingCacheErrorHandler();
    }

    @Bean
    public RedisCacheConfiguration cacheConfiguration() {
        JsonMapper mapper = JsonMapper.builder().build();
        JavaType listOfQuestions = mapper.getTypeFactory()
                .constructCollectionType(List.class, QuestionWrapper.class);

        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .serializeValuesWith(SerializationPair.fromSerializer(
                        new JacksonJsonRedisSerializer<>(mapper, listOfQuestions)));
    }
   @Bean
    public ApplicationRunner connectToRedis(RedisConnectionFactory factory) {
        return args -> {
            try (RedisConnection connection = factory.getConnection()) {
                connection.ping();
            } catch (Exception e) {
                System.out.println("Redis is not available at startup, using MySQL: " + e.getMessage());
            }
        };
    }
}