package org.example.newsweb.control;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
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

    /**
     * 获取所有文章当未登录的时候
     * @return
     */
    @GetMapping("/noLogin")
    public Result<List<News>> getNewsAll(){
        log.info("获取所有文章");
        List<News> list = newsService.getNewsAll();
        return Result.success(list);
    }

    /**
     * 获取所有文章并且获取点赞数和用户是否点赞
     * @param email
     * @return
     */
    @GetMapping
    public Result<List<NewsVO>> getAllWithLikeStatus(String email){
        log.info("获取所有文章");
        List<NewsVO> list = newsService.getAllWithLikeStatus(email);
        log.info("文章信息：{}",list);
        return Result.success(list);
    }
    /**
     * 根据id获取文章内容
     * @param id
     * @return
     */
//    @GetMapping("/{id}")
//    public Result<News> getById(@PathVariable Long id){
//        log.info("根据id获取文章：{}", id);
//        News news = newsService.getById(id);
//        return Result.success(news);
//    }
    @GetMapping("/{id}")
    public Result<News> getById(@PathVariable Long id){
        log.info("根据id获取文章：{}", id);
        News news = newsService.getById(id);
        return Result.success(news);
    }

    /**
     * 新增文章
     * @param newsDTO
     * @return
     */
    @PostMapping
    public Result InsertNew(@RequestBody NewsDTO newsDTO){
        log.info("插入新文章：{}", newsDTO);
        Boolean flag =  newsService.InsertNew(newsDTO);
        if(flag){
            return Result.success();
        }
        return Result.error("插入失败");
    }

    /**
     * 查看用户自己发布的文章
     * @return
     */
    @GetMapping("/user")
    public Result<List<News>> getNewsByUser(){

        Map<String,Object> claims = ThreadLocalUtil.get();
        String email = (String) claims.get("email");
        log.info("获取用户自己发表的文章；{}", email);
        List<News> list = newsService.getByAccount(email);
        return Result.success(list);
    }

    /**
     * 根据文章id删除文章
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    public Result deleteNewsById(@PathVariable Long id){
        log.info("删除文章id：{}", id);
        Boolean flag = newsService.deleteNewsById(id);
        if(flag){
            return Result.success();
        }
        return Result.error("删除失败");
    }

    /**
     * 根据id修改文章
     * @param id
     * @param newsDTO
     * @return
     */
    @PutMapping("/{id}")
    public Result updateNews(@PathVariable Long id ,@RequestBody NewsDTO newsDTO){
        log.info("修改文章：{}", newsDTO);
        Boolean flag = newsService.updateNews(id,newsDTO);
        if(flag){
            return Result.success();
        }
        return Result.error("更新失败");
    }


    @GetMapping("/{title}")
    public Result<List<NewsVO>> getByTitle(@PathVariable String title){
        log.info("根据文章名称获取文章：{}",title);
         List<NewsVO> list = newsService.getByTitle(title);
         return Result.success(list);
    }
}
