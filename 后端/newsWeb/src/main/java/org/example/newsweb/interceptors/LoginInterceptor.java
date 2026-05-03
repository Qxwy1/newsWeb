package org.example.newsweb.interceptors;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.newsweb.util.ThreadLocalUtil;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.example.newsweb.util.JwtUtils.parseToken;

@Component
@Slf4j
public class LoginInterceptor implements HandlerInterceptor {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("Authorization");
        log.info("token:{}", token);

        if (token == null || token.isEmpty()) {
            log.info("请求缺少Authorization头");
            response.setStatus(401);
            return false;
        }

        Map<String, Object> claims;
        try {
            claims = parseToken(token);
        } catch (Exception e) {
            log.info("token解析失败：{}", e.getMessage());
            response.setStatus(401);
            return false;
        }

        if (claims == null || claims.get("email") == null) {
            log.info("token中缺少用户信息");
            response.setStatus(401);
            return false;
        }

        String sToken = stringRedisTemplate.opsForValue().get("userToken:" + claims.get("email"));
        if (sToken == null || sToken.isEmpty() || !token.equals(sToken)) {
            log.info("token验证失败或已过期");
            response.setStatus(401);
            return false;
        }

        ThreadLocalUtil.set(claims);
        stringRedisTemplate.opsForValue().set("userToken:" + claims.get("email"), token, 30L, TimeUnit.MINUTES);
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        ThreadLocalUtil.remove();
    }
}
