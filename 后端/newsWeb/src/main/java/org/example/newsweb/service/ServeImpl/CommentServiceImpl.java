package org.example.newsweb.service.ServeImpl;

import jakarta.annotation.Resource;
import org.example.newsweb.dto.CommentDTO;
import org.example.newsweb.entity.Comment;
import org.example.newsweb.mapper.CommentMapper;
import org.example.newsweb.service.CommentService;
import org.example.newsweb.vo.CommentVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {
    @Resource
    private CommentMapper commentMapper;

    @Override
    public void addComment(CommentDTO commentDTO) {
        Comment comment = new Comment();
        BeanUtils.copyProperties(commentDTO, comment);
        comment.setCreatedTime(LocalDateTime.now());
        commentMapper.addComment(comment);
    }

    @Override
    public List<CommentVO> getOneListComments(Long newsId) {
        return commentMapper.getOneListComments(newsId);
    }

    @Override
    public List<CommentVO> getTwoComments(CommentVO commentVO) {
        return commentMapper.getTwoComments(commentVO);
    }

    @Override
    public List<CommentVO> getChild(CommentVO commentVO) {
        return commentMapper.getChild(commentVO);
    }

    @Override
    public Comment getById(Long id) {
        return commentMapper.getById(id);
    }

    @Override
    public void deleteByCommentId(Long commentId) {
        commentMapper.deleteByCommentId(commentId);
    }
}
