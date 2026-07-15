package com.campuswall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuswall.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface PostMapper extends BaseMapper<Post> {

    @Select("SELECT p.*, u.nickname FROM post p LEFT JOIN user u ON p.user_id = u.id ORDER BY p.create_time DESC")
    List<Post> selectLatestWithUser();

    @Select("SELECT p.*, u.nickname FROM post p LEFT JOIN user u ON p.user_id = u.id ORDER BY p.view_count DESC, p.create_time DESC")
    List<Post> selectHottestWithUser();

    @Select("SELECT p.*, u.nickname FROM post p LEFT JOIN user u ON p.user_id = u.id WHERE p.id = #{id}")
    Post selectByIdWithUser(@Param("id") Long id);

    @Update("UPDATE post SET view_count = view_count + 1 WHERE id = #{id}")
    void incrementViewCount(@Param("id") Long id);
}
