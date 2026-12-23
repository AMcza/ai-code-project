package org.example.cmmaicodebacktend.config;

import dev.langchain4j.community.store.memory.chat.redis.RedisChatMemoryStore;
import lombok.Data;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix="spring.data.redis")
@Data
public class RedisConfig {

    private String host;

    private int port;

    private String password;

    private long ttl;

    private int database;

    @Bean
    public RedisChatMemoryStore redisChatMemoryStore(){
        return RedisChatMemoryStore.builder()
                .host(host)
                .port(port)
                .password(password)
                .ttl(ttl)
                .build();
    }

    @Bean
    public RedissonClient redissonClient(){
        Config config = new Config();
        var singleServer = config.useSingleServer()
                .setAddress("redis://"+host+":"+port)
                .setDatabase(database);
        // 只有当密码不为空时才设置密码
        if (password != null && !password.isEmpty()) {
            singleServer.setPassword(password);
        }
        return Redisson.create(config);
    }
}
