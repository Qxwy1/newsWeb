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

    /**
     * 用户登录功能
     * @param email,password
     * @return
     */
    @PostMapping("/login")
    public Result<String> Login(@RequestParam String email,@RequestParam String password){
        log.info("登录用户：{},{}", email,password);
        User user = userService.getPasswordByEmail(email);
        if(user!=null){
            if(user.getPassword().equals(Md5Util.getMD5String(password))){
                Map<String, Object> claim = new HashMap<>();
                claim.put("email", user.getEmail());
                claim.put("id", user.getId());
                claim.put("username", user.getUsername());
                String token = getToken(claim);
                log.info("生成的token:{}",token);
                stringRedisTemplate.opsForValue().set("userToken:" + user.getEmail(),token,30L,TimeUnit.MINUTES);
                return Result.success(token);
            }
            else {
                return Result.error("密码错误");

            }
        }
        return Result.error("账号不存在");
    }

    /**
     * 用户注册
     * @param userDTO
     * @return
     */
    @PostMapping("/registry")
    public Result registryUser(@RequestBody UserDTO userDTO){
        log.info("用户注册：{}", userDTO);
        String mailNumber = stringRedisTemplate.opsForValue().get("MailNumber");
        if(mailNumber.isEmpty()){
            return Result.error("验证码过期");
        }
        User user = new User();
        BeanUtils.copyProperties(userDTO,user);
        user.setCreateTime(LocalDateTime.now().toString());
        log.info("用户注册：{}", user);
        if(mailNumber.equals(userDTO.getCode())){
            User u = userService.findByUserEmail(userDTO.getEmail());
            if(u == null){
                userService.insertUser(user);
                return Result.success();
            }
            return Result.error("用户名已存在");
        }
       return Result.error("注册失败");
    }

    /**
     * 根据账号查询个人信息
     * @param email
     * @return
     */
    @GetMapping("/{email}")
    public Result<UserVO> getByAccount(@PathVariable String email){
        User user = userService.getByEmail(email);
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user,userVO);
        log.info("获取用户中心信息：{}", userVO);
        return Result.success(userVO);
    }

    /**
     * 修改个人信息
     * @param userVO
     * @return
     */
    @PutMapping
    public Result<UserVO> update(@RequestBody UserVO userVO){
        log.info("修改个人信息：{}",userVO);
        Boolean flag = userService.update(userVO);
        if(flag){
            User user = userService.getByEmail(userVO.getEmail());
            BeanUtils.copyProperties(user,userVO);
            log.info("修改个人信息：{}",userVO);
            return Result.success(userVO);
        }
        return Result.error("更新失败");
    }

    /**
     * 获取验证码
     * @param email
     * @return
     */
    @GetMapping("/number")
    public Result getMailNumber(@RequestParam String email){
        log.info("获取验证码:{}",email);
        String mailCode = mailUtil.getMailCode(email);
        stringRedisTemplate.opsForValue().set("MailNumber",mailCode,5L, TimeUnit.MINUTES);
        return Result.success();
    }
}
