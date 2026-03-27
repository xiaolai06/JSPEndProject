package com.example.jspendproject.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.jspendproject.dto.AuthLoginDTO;
import com.example.jspendproject.dto.AuthRegisterDTO;
import com.example.jspendproject.entity.User;
import com.example.jspendproject.vo.LoginVO;

public interface UserService extends IService<User> {

    /** 注册 */
    void register(AuthRegisterDTO dto);

    /** 登录 */
    LoginVO login(AuthLoginDTO dto);
}
