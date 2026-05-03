package org.example.newsweb.control;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.newsweb.dto.NewsDTO;
import org.example.newsweb.entity.News;
import org.example.newsweb.result.Result;
import org.example.newsweb.service.ServeImpl.NewsServiceImpl;
import org.example.newsweb.util.ThreadLocalUtil;
import org.example.newsweb.vo.NewsVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/news")
@Slf4j
public class NewsControl {
    @Resource
    private NewsServiceImpl newsService;

    @GetMapping("/noLogin")
    public Result<Map<String, Object>> getNewsAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        log.info("获取所有文章 page={} size={}", page, pageSize);
        return Result.success(newsService.getNewsAll(page, pageSize));
    }

    @GetMapping
    public Result<Map<String, Object>> getAllWithLikeStatus(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String email = (String) claims.get("email");
        log.info("获取文章及点赞状态 page={} size={}", page, pageSize);
        return Result.success(newsService.getAllWithLikeStatus(email, page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<News> getById(@PathVariable Long id) {
        log.info("根据id获取文章：{}", id);
        News news = newsService.getById(id);
        if (news == null) {
            return Result.error("文章不存在");
        }
        return Result.success(news);
    }

    @PostMapping
    public Result InsertNew(@RequestBody NewsDTO newsDTO) {
        log.info("插入新文章：{}", newsDTO);
        if (newsDTO.getTitle() == null || newsDTO.getTitle().trim().isEmpty()) {
            return Result.error("标题不能为空");
        }
        if (newsDTO.getContent() == null || newsDTO.getContent().trim().isEmpty()) {
            return Result.error("内容不能为空");
        }
        Boolean flag = newsService.InsertNew(newsDTO);
        if (flag) {
            return Result.success();
        }
        return Result.error("插入失败");
    }

    @GetMapping("/user")
    public Result<List<News>> getNewsByUser() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String email = (String) claims.get("email");
        log.info("获取用户自己发表的文章：{}", email);
        List<News> list = newsService.getByAccount(email);
        return Result.success(list);
    }

    @DeleteMapping("/{id}")
    public Result deleteNewsById(@PathVariable Long id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String email = (String) claims.get("email");
        log.info("删除文章id：{}，操作用户：{}", id, email);
        Boolean flag = newsService.deleteNewsById(id, email);
        if (flag) {
            return Result.success();
        }
        return Result.error("删除失败：文章不存在或无权操作");
    }

    @PutMapping("/{id}")
    public Result updateNews(@PathVariable Long id, @RequestBody NewsDTO newsDTO) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String email = (String) claims.get("email");
        log.info("修改文章id：{}，操作用户：{}", id, email);
        Boolean flag = newsService.updateNews(id, newsDTO, email);
        if (flag) {
            return Result.success();
        }
        return Result.error("更新失败：文章不存在或无权操作");
    }

    @GetMapping("/search/{title}")
    public Result<Map<String, Object>> getByTitle(
            @PathVariable String title,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String email = (String) claims.get("email");
        log.info("搜索文章：{} page={} size={}", title, page, pageSize);
        return Result.success(newsService.getByTitle(title, email, page, pageSize));
    }
}
