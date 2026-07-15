package com.campuswall.controller;

import com.campuswall.dto.CommentDTO;
import com.campuswall.dto.Result;
import com.campuswall.entity.Comment;
import com.campuswall.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/add")
    public Result<Comment> addComment(@RequestAttribute("userId") Long userId, @RequestBody Map<String, Object> params) {
        Long postId = Long.valueOf(params.get("postId").toString());
        String content = (String) params.get("content");
        return commentService.addComment(userId, postId, content);
    }

    @GetMapping("/post/{postId}")
    public Result<List<CommentDTO>> listByPostId(@PathVariable Long postId) {
        return commentService.listByPostId(postId);
    }
}
