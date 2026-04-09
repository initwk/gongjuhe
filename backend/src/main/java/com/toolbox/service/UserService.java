package com.toolbox.service;

import com.toolbox.dto.LoginResponse;
import com.toolbox.entity.SysUser;

public interface UserService {
    LoginResponse login(String username, String password);
    void register(String username, String password, String nickname);
    SysUser getUserById(Long id);
}
