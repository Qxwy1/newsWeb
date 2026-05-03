package org.example.newsweb.control;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.newsweb.dto.CommentDTO;
import org.example.newsweb.entity.Comment;
import org.example.newsweb.result.Result;
import org.example.newsweb.service.ServeImpl.CommentServiceImpl;
import org.example.newsweb.service.ServeImpl.NewsServiceImpl;
import org.example.newsweb.util.ThreadLocalUtil;
import org.example.newsweb.vo.CommentVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/comment")
@Slf4j
public class CommentControl {
    @Resource
    private CommentServiceImpl commentService;

    @Resource
    private NewsServiceImpl newsService;

    @PostMapping
    public Result addComment(@RequestBody CommentDTO commentDTO) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        /* 校验新闻是否存在，防止对不存在的文章产生孤儿评论 */
        if (newsService.getById(commentDTO.getNewsId()) == null) {
            return Result.error("文章不存在");
        }
        commentDTO.setUserId(((Number) claims.get("userId")).longValue());
        log.info("新增评论信息：{}", commentDTO);
        commentService.addComment(commentDTO);
        return Result.success();
    }

    @GetMapping("/{newsId}")
    public Result<List<CommentVO>> getComment(@PathVariable Long newsId) {
        List<CommentVO> list = commentService.getOneListComments(newsId);
        log.info("一级评论：{}", list);
        /* 限制递归深度为3层，超过的子评论在前端显示"查看更多" */
        setChild(list, 1);
        log.info("所有评论：{}", list);
        return Result.success(list);
    }

    /**
     * 删除评论，校验是否为评论作者本人
     */
    @DeleteMapping("/{commentId}")
    public Result deleteByCommentId(@PathVariable Long commentId) {
        log.info("删除评论的id：{}", commentId);
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long currentUserId = ((Number) claims.get("userId")).longValue();

        Comment comment = commentService.getById(commentId);
        if (comment == null) {
            return Result.error("评论不存在");
        }
        if (!currentUserId.equals(comment.getUserId())) {
            return Result.error("无权删除他人评论");
        }
        commentService.deleteByCommentId(commentId);
        return Result.success();
    }

    /* 递归加载子评论，限制最大深度防止恶意嵌套拖垮性能 */
    private void setChild(List<CommentVO> list, int depth) {
        final int MAX_DEPTH = 3;
        for (CommentVO commentVO : list) {
            List<CommentVO> child = commentService.getChild(commentVO);
            if (!child.isEmpty()) {
                if (depth >= MAX_DEPTH) {
                    /* 超过最大深度：不继续递归，插入占位提示 */
                    CommentVO more = new CommentVO();
                    more.setId(-1L);
                    more.setContent("查看更多回复...");
                    more.setUsername("");
                    child.add(more);
                } else {
                    setChild(child, depth + 1);
                }
                commentVO.setReplies(child);
            }
        }
    }
}
