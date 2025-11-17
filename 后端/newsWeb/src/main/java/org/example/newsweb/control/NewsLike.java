package org.example.newsweb.control;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.newsweb.entity.News;
import org.example.newsweb.entity.UserLikes;
import org.example.newsweb.result.Result;
import org.example.newsweb.service.ServeImpl.NewsLikeServiceImpl;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/like")
public class NewsLike {

    @Resource
    private NewsLikeServiceImpl newsLikeService;

    /**
     * 根据文章id，用户账号，发布者信息点赞或者取消点赞
     * @param userLikes
     * @return
     */
    @PostMapping
    public Result<Boolean> likeOrNolike(@RequestBody UserLikes userLikes){
      log.info("点赞或者取消点赞:{}",userLikes);
      Boolean flag = newsLikeService.getLikeOrNolike(userLikes);
      return Result.success(flag);
    }
}
