package org.example.newsweb.service;

import org.example.newsweb.dto.NewsDTO;
import org.example.newsweb.entity.News;
import org.example.newsweb.vo.NewsVO;

import java.util.List;

public interface NewsService {

    public List<News> getNewsAll();

    News getById(Long id);

    Boolean InsertNew(NewsDTO newsDTO);

    List<News> getByAccount(String userId);

    Boolean deleteNewsById(Long id);

    Boolean updateNews(Long id, NewsDTO newsDTO);

    List<NewsVO> getAllWithLikeStatus(String email);

    List<NewsVO> getByTitle(String title);
}
