package com.toolbox.controller;

import com.toolbox.common.Result;
import com.toolbox.dto.LoginRequest;
import com.toolbox.dto.LoginResponse;
import com.toolbox.dto.RegisterRequest;
import com.toolbox.entity.SysUser;
import com.toolbox.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest req) {
        LoginResponse resp = userService.login(req.getUsername(), req.getPassword());
        return Result.ok(resp);
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody @Validated RegisterRequest req) {
        userService.register(req.getUsername(), req.getPassword(), req.getNickname());
        return Result.ok();
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser user = userService.getUserById(userId);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("isVip", user.getIsVip());
        data.put("vipExpireTime", user.getVipExpireTime());
        return Result.ok(data);
    }
}
