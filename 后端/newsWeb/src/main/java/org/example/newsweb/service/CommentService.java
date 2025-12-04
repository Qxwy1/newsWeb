package org.example.newsweb.service;

import org.example.newsweb.dto.CommentDTO;
import org.example.newsweb.vo.CommentVO;

import java.util.List;

public interface CommentService {
    void addComment(CommentDTO commentDTO);

    List<CommentVO> getOneListComments(Long newsId);

    List<CommentVO> getTwoComments(CommentVO commentVO);

    List<CommentVO> getChild(CommentVO commentVO);

    void deleteByCommentId(Long commentId);
}
