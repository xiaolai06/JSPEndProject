package com.example.jspendproject.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.jspendproject.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表数据库操作接口
 * 继承 BaseMapper 后，你就自动拥有了增删改查的所有能力！
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 这里暂时不需要写任何代码，BaseMapper 已经帮你写好了最常用的功能
}