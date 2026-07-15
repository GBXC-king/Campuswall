package com.campuswall.service;

import com.campuswall.dto.LoginReq;
import com.campuswall.dto.RegisterReq;
import com.campuswall.dto.Result;
import com.campuswall.entity.User;
import com.campuswall.mapper.UserMapper;
import com.campuswall.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private UserMapper userMapper;

    public Result<Map<String, Object>> register(RegisterReq req) {
        if (req.getAccount() == null || !req.getAccount().matches("^\\d+$")) {
            return Result.error("账号必须为纯数字");
        }
        if (req.getPassword() == null || !req.getPassword().matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$")) {
            return Result.error("密码必须包含字母和数字，且至少6位");
        }

        User exist = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>().eq("account", req.getAccount())
        );
        if (exist != null) {
            return Result.error("账号已存在");
        }

        User user = new User();
        user.setAccount(req.getAccount());
        user.setPassword(req.getPassword());
        user.setNickname("用户" + req.getAccount());
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);

        Map<String, Object> data = new HashMap<>();
        data.put("token", JwtUtil.generateToken(user.getId(), user.getAccount()));
        data.put("user", user);
        return Result.success(data);
    }

    public Result<Map<String, Object>> login(LoginReq req) {
        User user = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>().eq("account", req.getAccount())
        );
        if (user == null) {
            return Result.error("账号不存在");
        }
        if (!user.getPassword().equals(req.getPassword())) {
            return Result.error("密码错误");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("token", JwtUtil.generateToken(user.getId(), user.getAccount()));
        data.put("user", user);
        return Result.success(data);
    }
}
