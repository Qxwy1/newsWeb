package org.example.newsweb.config;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.newsweb.Component.ChatWebSocketHandler;
import org.example.newsweb.util.JwtUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Configuration
@EnableWebSocket
@Slf4j
public class WebSocketConfig implements WebSocketConfigurer {

    @Resource
    private ChatWebSocketHandler chatWebSocketHandler;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(chatWebSocketHandler, "/ws/chat")
                .addInterceptors(new HandshakeInterceptor() {
                    @Override
                    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
                        if (request instanceof ServletServerHttpRequest) {
                            String token = ((ServletServerHttpRequest) request).getServletRequest().getParameter("token");
                            if (token != null && !token.isEmpty()) {
                                try {
                                    Map<String, Object> claims = JwtUtils.parseToken(token);
                                    Object userIdObj = claims.get("userId");
                                    Object emailObj = claims.get("email");
                                    if (userIdObj != null && emailObj != null) {
                                        /* 与LoginInterceptor对齐：验证Redis中token是否仍然有效 */
                                        String sToken = stringRedisTemplate.opsForValue().get("userToken:" + emailObj);
                                        if (sToken == null || !token.equals(sToken)) {
                                            log.info("WebSocket握手token已失效");
                                            return false;
                                        }
                                        attributes.put("userId", ((Number) userIdObj).longValue());
                                        return true;
                                    }
                                } catch (Exception e) {
                                    log.info("WebSocket握手token验证失败: {}", e.getMessage());
                                }
                            }
                        }
                        return false;
                    }

                    @Override
                    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                               WebSocketHandler wsHandler, Exception exception) {
                    }
                })
                .setAllowedOrigins("*");
    }
}
