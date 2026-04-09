package com.toolbox.service.impl;

import com.toolbox.config.JwtConfig;
import com.toolbox.dto.LoginResponse;
import com.toolbox.entity.SysUser;
import com.toolbox.mapper.SysUserMapper;
import com.toolbox.service.UserService;
import com.toolbox.util.JwtUtil;
import com.toolbox.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private JwtConfig jwtConfig;

    @Override
    public LoginResponse login(String username, String password) {
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (!PasswordUtil.verify(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), jwtConfig.getSecret(), jwtConfig.getExpiration());
        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setUserId(user.getId());
        resp.setNickname(user.getNickname());
        return resp;
    }

    @Override
    public void register(String username, String password, String nickname) {
        SysUser existing = sysUserMapper.selectByUsername(username);
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(PasswordUtil.hash(password));
        user.setNickname(nickname != null ? nickname : username);
        user.setIsVip(0);
        user.setStatus(1);
        sysUserMapper.insert(user);
    }

    @Override
    public SysUser getUserById(Long id) {
        return sysUserMapper.selectById(id);
    }
}
