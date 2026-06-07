package com.sparkdb.api.config;

import com.mongodb.MongoClientSettings;
import com.mongodb.connection.SocketSettings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.mongo.MongoClientSettingsBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.ReactiveMongoDatabaseFactory;
import org.springframework.data.mongodb.ReactiveMongoTransactionManager;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;

import java.util.concurrent.TimeUnit;

@Configuration
public class MongoConfig {

    @Value("${sparkdb.mongodb.max-connection-pool-size:300}")
    private int maxPoolSize;

    @Value("${sparkdb.mongodb.min-connection-pool-size:50}")
    private int minPoolSize;

    @Value("${sparkdb.mongodb.max-wait-time-ms:3000}")
    private long maxWaitTimeMs;

    @Value("${sparkdb.mongodb.connect-timeout-ms:5000}")
    private int connectTimeoutMs;

    @Value("${sparkdb.mongodb.socket-timeout-ms:10000}")
    private int socketTimeoutMs;

    @Value("${sparkdb.mongodb.max-connection-idle-time-ms:60000}")
    private long maxIdleTimeMs;

    @Value("${sparkdb.mongodb.max-connection-life-time-ms:300000}")
    private long maxLifeTimeMs;

    @Bean
    MongoClientSettingsBuilderCustomizer mongoPoolCustomizer() {
        return builder -> builder
                .applyToConnectionPoolSettings(b -> b
                        .maxSize(maxPoolSize)
                        .minSize(minPoolSize)
                        .maxWaitTime(maxWaitTimeMs, TimeUnit.MILLISECONDS)
                        .maxConnectionIdleTime(maxIdleTimeMs, TimeUnit.MILLISECONDS)
                        .maxConnectionLifeTime(maxLifeTimeMs, TimeUnit.MILLISECONDS))
                .applyToSocketSettings(b -> b
                        .connectTimeout(connectTimeoutMs, TimeUnit.MILLISECONDS)
                        .readTimeout(socketTimeoutMs, TimeUnit.MILLISECONDS));
    }

    @Bean
    public ReactiveMongoTemplate reactiveMongoTemplate(ReactiveMongoDatabaseFactory factory,
                                                       MappingMongoConverter converter) {
        converter.setTypeMapper(new DefaultMongoTypeMapper(null));
        return new ReactiveMongoTemplate(factory, converter);
    }

    @Bean
    public ReactiveMongoTransactionManager transactionManager(ReactiveMongoDatabaseFactory factory) {
        return new ReactiveMongoTransactionManager(factory);
    }
}
