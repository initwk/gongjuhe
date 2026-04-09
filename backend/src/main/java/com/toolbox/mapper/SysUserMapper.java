package com.toolbox.mapper;

import com.toolbox.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysUserMapper {
    SysUser selectByUsername(String username);
    SysUser selectById(Long id);
    int insert(SysUser user);
    int updateVipStatus(@Param("id") Long id, @Param("isVip") int isVip, @Param("vipExpireTime") java.time.LocalDateTime vipExpireTime);
}
