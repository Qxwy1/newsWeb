package org.example.newsweb.control;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.newsweb.entity.UserLikes;
import org.example.newsweb.result.Result;
import org.example.newsweb.service.ServeImpl.NewsLikeServiceImpl;
import org.example.newsweb.util.ThreadLocalUtil;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/like")
public class NewsLike {

    @Resource
    private NewsLikeServiceImpl newsLikeService;

    /**
     * 点赞或取消点赞，用户身份从JWT获取，不允许伪造
     */
    @PostMapping
    public Result<Boolean> likeOrNolike(@RequestBody UserLikes userLikes) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        userLikes.setEmail((String) claims.get("email"));
        log.info("点赞或取消点赞：{}", userLikes);
        Boolean flag = newsLikeService.getLikeOrNolike(userLikes);
        return Result.success(flag);
    }
}
