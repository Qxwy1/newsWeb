package org.example.newsweb.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {

    /* 预留：RedissonClient用于分布式锁等高级Redis操作，当前业务使用StringRedisTemplate即够用 */
    @Bean
    public RedissonClient redissonClient(){
        //配置
        Config config = new Config();
        config.useSingleServer()
                .setAddress("redis://127.0.0.1:6379"); // 本地Windows Redis的地址和端口
        //创建redissonClient对象
        return Redisson.create(config);
    }
}
