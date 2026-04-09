package com.toolbox.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SysUser {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private Integer isVip;
    private LocalDateTime vipExpireTime;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
