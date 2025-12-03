package org.example.newsweb.control;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.newsweb.dto.CommentDTO;
import org.example.newsweb.result.Result;
import org.example.newsweb.service.ServeImpl.CommentServiceImpl;
import org.example.newsweb.vo.CommentVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comment")
@Slf4j
public class CommentControl {
    @Resource
    private CommentServiceImpl commentService;

    @PostMapping()
    public Result addComment(@RequestBody CommentDTO commentDTO){
        log.info("新增评论信息：{}", commentDTO);
        commentService.addComment(commentDTO);
        return Result.success();
    }

    @GetMapping("/{newsId}")
    public Result<List<CommentVO>> getComment(@PathVariable Long newsId){
      List<CommentVO> list =  commentService.getOneListComments(newsId);
      log.info("一级评论：{}", list);
      for(CommentVO commentVO : list){
          List<CommentVO> list2=commentService.getTwoComments(commentVO);
          commentVO.setReplies(list2);
          log.info("二级评论：{}，{}",commentVO,list2);
      }
        return Result.success(list);

    }
}
