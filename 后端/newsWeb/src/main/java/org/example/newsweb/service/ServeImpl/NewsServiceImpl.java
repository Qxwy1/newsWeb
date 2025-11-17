package org.example.newsweb.service.ServeImpl;

import jakarta.annotation.Resource;
import org.example.newsweb.dto.NewsDTO;
import org.example.newsweb.entity.News;
import org.example.newsweb.mapper.NewsMapper;
import org.example.newsweb.service.NewsService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
@Service
public class NewsServiceImpl implements NewsService {

    @Resource
    private NewsMapper newsMapper;

    /**
     * 获取所有文章
     * @return
     */
    @Override
    public List<News> getNewsAll() {

        return newsMapper.getAll();
    }

    /**
     * 根据文章id获取文章
     * @param id
     * @return
     */
    @Override
    public News getById(Long id) {

        return newsMapper.getById(id);
    }

    /**
     * 插入新文章
     * @param newsDTO
     * @return
     */
    @Override
    public Boolean InsertNew(NewsDTO newsDTO) {
        newsDTO.setCreateTime(LocalDateTime.now());
        return newsMapper.InsertNew(newsDTO);
    }

    /**
     * 获取用户自己写的所有文章
     * @param userId
     * @return
     */
    @Override
    public List<News> getByAccount(String userId) {
        return newsMapper.getByAccount(userId);
    }

    /**
     * 删除文章根据文章id
     * @param id
     * @return
     */
    @Override
    public Boolean deleteNewsById(Long id) {
        return newsMapper.deleteNewsById(id);
    }

    /**
     * 修改文章根据id
     * @param id
     * @param newsDTO
     * @return
     */
    @Override
    public Boolean updateNews(Long id, NewsDTO newsDTO) {
        News news = new News();
        BeanUtils.copyProperties(newsDTO,news);
        news.setId(id);
        return newsMapper.updateNews(news);
    }
}
