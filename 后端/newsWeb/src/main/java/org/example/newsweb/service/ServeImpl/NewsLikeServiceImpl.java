package org.example.newsweb.service.ServeImpl;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.newsweb.control.NewsLike;
import org.example.newsweb.entity.UserLikes;
import org.example.newsweb.mapper.NewsLikeMapper;
import org.example.newsweb.mapper.NewsMapper;
import org.example.newsweb.service.NewsLikeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Slf4j
@Service
public class NewsLikeServiceImpl implements NewsLikeService {
    @Resource
    private NewsLikeMapper newsLikeMapper;
    @Resource
    private NewsMapper newsMapper;

    /**
     * 点赞/取消点赞
     * 注意返回值语义：true=已取消点赞(当前未点赞), false=已添加点赞(当前已点赞)
     * 前端需根据返回值更新UI状态
     */
    @Override
    @Transactional
    public Boolean getLikeOrNolike(UserLikes userLikes) {
        UserLikes userLikes1 = newsLikeMapper.getLike(userLikes);
        log.info("点赞信息：{}",userLikes1);
        if (userLikes1 != null){
            newsLikeMapper.delete(userLikes);
            newsMapper.deleteLike(userLikes.getNewsId());
            return true;
        }
        else {
            newsLikeMapper.Insert(userLikes);
            newsMapper.addLike(userLikes.getNewsId());
            return false;
        }

    }
}
