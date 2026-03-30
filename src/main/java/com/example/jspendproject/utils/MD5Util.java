package com.example.jspendproject.utils;

import org.springframework.util.DigestUtils;

public class MD5Util {
    // 将明文密码进行 MD5 加密
    public static String encode(String password) {
        return DigestUtils.md5DigestAsHex(password.getBytes());
    }
}