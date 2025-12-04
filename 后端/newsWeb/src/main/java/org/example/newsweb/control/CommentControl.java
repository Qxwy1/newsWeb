package org.example.newsweb.control;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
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
      setChild(list);
      log.info("所有评论：{}",list);
        return Result.success(list);

    }

    @DeleteMapping("/{commentId}")
    public Result deleteByCommentId(@PathVariable Long commentId){
        log.info("删除评论的id：{}",commentId);
        commentService.deleteByCommentId(commentId);
        return Result.success();
    }
    
    private void setChild(List<CommentVO> list){
        for(CommentVO commentVO : list){
            List<CommentVO> child = commentService.getChild(commentVO);
            if(!child.isEmpty()){
                setChild(child);
                commentVO.setReplies(child);
            }
        }
    }
}
