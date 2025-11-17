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
     * 根据用户账号还有文章id点赞或者删除点赞记录,点赞前端和后端逻辑还存在一定问题
     * @param userLikes
     * @return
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
