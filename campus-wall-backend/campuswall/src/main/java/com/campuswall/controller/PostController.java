package com.campuswall.controller;

import com.campuswall.dto.Result;
import com.campuswall.entity.Post;
import com.campuswall.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping("/publish")
    public Result<Post> publish(@RequestAttribute("userId") Long userId, @RequestBody Post post) {
        return postService.publish(userId, post);
    }

    @GetMapping("/latest")
    public Result<List<Post>> latest() {
        return postService.listLatest();
    }

    @GetMapping("/hottest")
    public Result<List<Post>> hottest() {
        return postService.listHottest();
    }

    @GetMapping("/{id}")
    public Result<Post> detail(@PathVariable Long id) {
        return postService.detail(id);
    }

    @PostMapping("/{postId}/favorite")
    public Result<Map<String, Object>> toggleFavorite(@RequestAttribute("userId") Long userId, @PathVariable Long postId) {
        return postService.toggleFavorite(userId, postId);
    }

    @GetMapping("/{postId}/favorite")
    public Result<Boolean> isFavorited(@RequestAttribute("userId") Long userId, @PathVariable Long postId) {
        return postService.isFavorited(userId, postId);
    }

    @GetMapping("/my-posts")
    public Result<List<Post>> myPosts(@RequestAttribute("userId") Long userId) {
        return postService.myPosts(userId);
    }

    @GetMapping("/my-favorites")
    public Result<List<Post>> myFavorites(@RequestAttribute("userId") Long userId) {
        return postService.myFavorites(userId);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePost(@RequestAttribute("userId") Long userId, @PathVariable Long id) {
        return postService.deletePost(userId, id);
    }
}
