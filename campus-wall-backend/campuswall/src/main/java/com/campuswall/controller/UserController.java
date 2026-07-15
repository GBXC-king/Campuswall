package com.campuswall.controller;

import com.campuswall.dto.Result;
import com.campuswall.entity.User;
import com.campuswall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/info")
    public Result<User> info(@RequestAttribute("userId") Long userId) {
        return userService.info(userId);
    }

    @PostMapping("/update")
    public Result<User> updateNickname(@RequestAttribute("userId") Long userId,
                                       @RequestParam("nickname") String nickname) {
        return userService.updateNickname(userId, nickname);
    }
}
