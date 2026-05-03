package org.example.newsweb.control;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.newsweb.dto.UserDTO;
import org.example.newsweb.entity.User;
import org.example.newsweb.result.Result;
import org.example.newsweb.service.ServeImpl.UserServiceImpl;
import org.example.newsweb.util.MailUtil;
import org.example.newsweb.util.Md5Util;
import org.example.newsweb.util.ThreadLocalUtil;
import org.example.newsweb.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.example.newsweb.util.JwtUtils.getToken;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserControl {

    @Resource
    private UserServiceImpl userService;

    @Resource
    private MailUtil mailUtil;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @PostMapping("/login")
    public Result<String> Login(@RequestParam String email, @RequestParam String password) {
        log.info("登录用户：{}", email);
        User user = userService.getPasswordByEmail(email);
        if (user != null) {
            if (user.getPassword().equals(Md5Util.getMD5String(password))) {
                Map<String, Object> claim = new HashMap<>();
                claim.put("email", user.getEmail());
                claim.put("userId", user.getId());
                claim.put("username", user.getUsername());
                String token = getToken(claim);
                log.info("生成的token:{}", token);
                stringRedisTemplate.opsForValue().set("userToken:" + user.getEmail(), token, 30L, TimeUnit.MINUTES);
                return Result.success(token);
            } else {
                return Result.error("密码错误");
            }
        }
        return Result.error("账号不存在");
    }

    /* 注：路径名registry为历史遗留，实际语义为register */
    @PostMapping("/registry")
    public Result registryUser(@RequestBody UserDTO userDTO) {
        log.info("用户注册：{}", userDTO);
        // 使用邮箱作为key的一部分，避免多用户验证码互相覆盖
        String mailNumber = stringRedisTemplate.opsForValue().get("MailNumber:" + userDTO.getEmail());
        if (mailNumber == null || mailNumber.isEmpty()) {
            return Result.error("验证码过期");
        }
        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        user.setCreateTime(LocalDateTime.now().toString());
        log.info("用户注册：{}", user);
        if (mailNumber.equals(userDTO.getCode())) {
            User u = userService.findByUserEmail(userDTO.getEmail());
            if (u == null) {
                userService.insertUser(user);
                return Result.success();
            }
            return Result.error("该邮箱已注册");
        }
        return Result.error("验证码错误");
    }

    @GetMapping("/{email}")
    public Result<UserVO> getByAccount(@PathVariable String email) {
        User user = userService.getByEmail(email);
        if (user == null) {
            return Result.error("用户不存在");
        }
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        log.info("获取用户中心信息：{}", userVO);
        return Result.success(userVO);
    }

    @GetMapping("/id/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        return Result.success(info);
    }

    /**
     * 修改个人信息，修改目标从JWT获取，不允许修改他人资料
     */
    @PutMapping
    public Result<UserVO> update(@RequestBody UserVO userVO) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        // 覆盖为当前登录用户的email，防止修改他人资料
        userVO.setEmail((String) claims.get("email"));
        log.info("修改个人信息：{}", userVO);
        Boolean flag = userService.update(userVO);
        if (flag) {
            User user = userService.getByEmail(userVO.getEmail());
            BeanUtils.copyProperties(user, userVO);
            log.info("修改个人信息：{}", userVO);
            return Result.success(userVO);
        }
        return Result.error("更新失败");
    }

    /**
     * 获取验证码，Redis key绑定用户邮箱防止互相覆盖
     */
    @GetMapping("/number")
    public Result getMailNumber(@RequestParam String email) {
        log.info("获取验证码:{}", email);
        String mailCode = mailUtil.getMailCode(email);
        stringRedisTemplate.opsForValue().set("MailNumber:" + email, mailCode, 5L, TimeUnit.MINUTES);
        return Result.success();
    }
}
