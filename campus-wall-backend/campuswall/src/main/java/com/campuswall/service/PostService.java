package com.campuswall.service;

import com.campuswall.dto.Result;
import com.campuswall.entity.Post;
import com.campuswall.entity.UserFavorite;
import com.campuswall.mapper.PostMapper;
import com.campuswall.mapper.UserFavoriteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PostService {

    @Autowired
    private PostMapper postMapper;
    @Autowired
    private UserFavoriteMapper userFavoriteMapper;

    public Result<Post> publish(Long userId, Post post) {
        post.setUserId(userId);
        post.setViewCount(0);
        post.setCollectCount(0);
        post.setCreateTime(LocalDateTime.now());
        postMapper.insert(post);
        return Result.success(post);
    }

    public Result<List<Post>> listLatest() {
        return Result.success(postMapper.selectLatestWithUser());
    }

    public Result<List<Post>> listHottest() {
        return Result.success(postMapper.selectHottestWithUser());
    }

    public Result<Post> detail(Long id) {
        postMapper.incrementViewCount(id);
        Post post = postMapper.selectByIdWithUser(id);
        return Result.success(post);
    }

    public Result<Map<String, Object>> toggleFavorite(Long userId, Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        UserFavorite exist = userFavoriteMapper.selectByUserAndPost(userId, postId);
        Map<String, Object> result = new HashMap<>();
        if (exist != null) {
            userFavoriteMapper.deleteById(exist.getId());
            post.setCollectCount(Math.max(0, post.getCollectCount() - 1));
            postMapper.updateById(post);
            result.put("favorited", false);
        } else {
            UserFavorite favorite = new UserFavorite();
            favorite.setUserId(userId);
            favorite.setPostId(postId);
            favorite.setCreateTime(LocalDateTime.now());
            userFavoriteMapper.insert(favorite);
            post.setCollectCount(post.getCollectCount() + 1);
            postMapper.updateById(post);
            result.put("favorited", true);
        }
        return Result.success(result);
    }

    public Result<Boolean> isFavorited(Long userId, Long postId) {
        UserFavorite exist = userFavoriteMapper.selectByUserAndPost(userId, postId);
        return Result.success(exist != null);
    }

    public Result<List<Post>> myPosts(Long userId) {
        return Result.success(
                postMapper.selectList(
                        new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Post>().eq("user_id", userId).orderByDesc("create_time")
                )
        );
    }

    public Result<List<Post>> myFavorites(Long userId) {
        List<Long> postIds = userFavoriteMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UserFavorite>().eq("user_id", userId)
        ).stream().map(UserFavorite::getPostId).toList();
        if (postIds.isEmpty()) {
            return Result.success(List.of());
        }
        return Result.success(postMapper.selectBatchIds(postIds));
    }

    public Result<Void> deletePost(Long userId, Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        if (!post.getUserId().equals(userId)) {
            return Result.error("只能删除自己发布的帖子");
        }
        postMapper.deleteById(postId);
        return Result.success(null);
    }
}
