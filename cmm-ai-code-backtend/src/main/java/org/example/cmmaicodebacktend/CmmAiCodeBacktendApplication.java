package org.example.cmmaicodebacktend;

import dev.langchain4j.community.store.embedding.redis.spring.RedisEmbeddingStoreAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication(exclude = {RedisEmbeddingStoreAutoConfiguration.class, RedisAutoConfiguration.class})
@EnableAspectJAutoProxy(exposeProxy = true)
@MapperScan("org.example.cmmaicodebacktend.mapper")
public class CmmAiCodeBacktendApplication {

    public static void main(String[] args) {
        SpringApplication.run(CmmAiCodeBacktendApplication.class, args);
    }

}
