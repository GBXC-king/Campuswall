package com.campuswall.service;

import com.campuswall.dto.Result;
import com.campuswall.entity.User;
import com.campuswall.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    public Result<User> updateNickname(Long userId, String nickname) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (nickname != null && !nickname.isEmpty()) {
            user.setNickname(nickname);
            userMapper.updateById(user);
        }
        return Result.success(user);
    }

    public Result<User> info(Long userId) {
        return Result.success(userMapper.selectById(userId));
    }
}
