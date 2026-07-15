package com.campuswall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuswall.entity.UserFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {

    @Select("SELECT * FROM user_favorite WHERE user_id = #{userId} AND post_id = #{postId}")
    UserFavorite selectByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId);
}
