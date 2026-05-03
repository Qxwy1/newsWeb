package org.example.newsweb.service.ServeImpl;

import jakarta.annotation.Resource;
import org.example.newsweb.dto.NewsDTO;
import org.example.newsweb.entity.News;
import org.example.newsweb.mapper.NewsMapper;
import org.example.newsweb.service.NewsService;
import org.example.newsweb.util.ThreadLocalUtil;
import org.example.newsweb.vo.NewsVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NewsServiceImpl implements NewsService {

    @Resource
    private NewsMapper newsMapper;

    @Override
    public Map<String, Object> getNewsAll(int page, int pageSize) {
        int total = newsMapper.countAll();
        int offset = (page - 1) * pageSize;
        List<News> list = newsMapper.getAll(offset, pageSize);
        /* SQL已按created_time desc排序，此处兜底 */
        list.sort(Comparator.comparing(News::getCreatedTime, Comparator.nullsLast(Comparator.reverseOrder())));
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", list);
        return result;
    }

    @Override
    public News getById(Long id) {
        return newsMapper.getById(id);
    }

    @Override
    public Boolean InsertNew(NewsDTO newsDTO) {
        newsDTO.setCreateTime(LocalDateTime.now());
        Map<String, Object> claim = ThreadLocalUtil.get();
        newsDTO.setEmail((String) claim.get("email"));
        newsDTO.setUsername((String) claim.get("username"));
        return newsMapper.InsertNew(newsDTO);
    }

    @Override
    public List<News> getByAccount(String email) {
        List<News> list = newsMapper.getByAccount(email);
        list.sort(Comparator.comparing(News::getCreatedTime, Comparator.nullsLast(Comparator.reverseOrder())));
        return list;
    }

    @Override
    public Boolean deleteNewsById(Long id, String email) {
        return newsMapper.deleteNewsById(id, email);
    }

    @Override
    public Boolean updateNews(Long id, NewsDTO newsDTO, String email) {
        News news = new News();
        BeanUtils.copyProperties(newsDTO, news);
        news.setId(id);
        news.setEmail(email);
        return newsMapper.updateNews(news);
    }

    @Override
    public Map<String, Object> getAllWithLikeStatus(String email, int page, int pageSize) {
        int total = newsMapper.countAll();
        int offset = (page - 1) * pageSize;
        List<NewsVO> list = newsMapper.getAllWithLikeStatus(email, offset, pageSize);
        list.sort(Comparator.comparing(NewsVO::getCreatedTime, Comparator.nullsLast(Comparator.reverseOrder())));
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", list);
        return result;
    }

    @Override
    public Map<String, Object> getByTitle(String title, String email, int page, int pageSize) {
        int total = newsMapper.countByTitle(title);
        int offset = (page - 1) * pageSize;
        List<NewsVO> list = newsMapper.getByTitle(title, email, offset, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", list);
        return result;
    }
}
