package com.campuswall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuswall.dto.CommentDTO;
import com.campuswall.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("SELECT c.*, u.nickname, u.avatar FROM comment c LEFT JOIN user u ON c.user_id = u.id WHERE c.post_id = #{postId} ORDER BY c.create_time DESC")
    List<CommentDTO> selectByPostIdWithUser(@Param("postId") Long postId);
}
