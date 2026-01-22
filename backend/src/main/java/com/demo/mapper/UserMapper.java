package com.demo.mapper;

import com.demo.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    User selectById(Long userId);
    User selectByUsername(String username);
    int insert(User user);
    int update(User user);
    int delete(Long userId);
}
