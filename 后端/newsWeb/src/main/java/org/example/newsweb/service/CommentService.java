package org.example.newsweb.service;

import org.example.newsweb.dto.CommentDTO;
import org.example.newsweb.entity.Comment;
import org.example.newsweb.vo.CommentVO;

import java.util.List;

public interface CommentService {
    void addComment(CommentDTO commentDTO);

    List<CommentVO> getOneListComments(Long newsId);

    /* 预留：按根评论+新闻ID查询二级回复，当前前端未使用 */
    List<CommentVO> getTwoComments(CommentVO commentVO);

    List<CommentVO> getChild(CommentVO commentVO);

    Comment getById(Long id);

    void deleteByCommentId(Long commentId);
}
