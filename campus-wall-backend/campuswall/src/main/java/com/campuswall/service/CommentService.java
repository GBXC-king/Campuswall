package com.campuswall.service;

import com.campuswall.dto.CommentDTO;
import com.campuswall.dto.Result;
import com.campuswall.entity.Comment;
import com.campuswall.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentMapper commentMapper;

    public Result<Comment> addComment(Long userId, Long postId, String content) {
        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setPostId(postId);
        comment.setContent(content);
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);
        return Result.success(comment);
    }

    public Result<List<CommentDTO>> listByPostId(Long postId) {
        return Result.success(commentMapper.selectByPostIdWithUser(postId));
    }
}
