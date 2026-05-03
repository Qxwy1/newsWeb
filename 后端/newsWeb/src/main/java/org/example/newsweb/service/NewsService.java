package org.example.newsweb.service;

import org.example.newsweb.dto.NewsDTO;
import org.example.newsweb.entity.News;
import org.example.newsweb.vo.NewsVO;

import java.util.List;
import java.util.Map;

public interface NewsService {

    Map<String, Object> getNewsAll(int page, int pageSize);

    News getById(Long id);

    Boolean InsertNew(NewsDTO newsDTO);

    List<News> getByAccount(String userId);

    Boolean deleteNewsById(Long id, String email);

    Boolean updateNews(Long id, NewsDTO newsDTO, String email);

    Map<String, Object> getAllWithLikeStatus(String email, int page, int pageSize);

    Map<String, Object> getByTitle(String title, String email, int page, int pageSize);
}
