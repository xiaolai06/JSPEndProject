package com.example.jspendproject.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户角色枚举
 *
 * 对应数据库 t_user.role 字段：
 *   0 = 管理员
 *   1 = 教师
 *   2 = 学生
 *
 * MyBatis-Plus 会自动将数据库中的整数值映射为此枚举。
 * Jackson 序列化时返回 code 值（整数），前端无感知。
 *
 * 使用方式：
 *   // 判断角色
 *   if (user.getRole() == UserRole.ADMIN) { ... }
 *
 *   // 获取角色描述
 *   user.getRole().getDescription()  →  "管理员"
 *
 *   // 获取角色值（写入 JWT 或比较用）
 *   user.getRole().getCode()  →  0
 */
@Getter
@AllArgsConstructor
public enum UserRole {

    ADMIN(0, "管理员"),
    TEACHER(1, "教师"),
    STUDENT(2, "学生");

    /**
     * @EnumValue：告诉 MyBatis-Plus 用此字段的值存入/读出数据库
     * @JsonValue：告诉 Jackson 序列化时输出此字段的值
     */
    @EnumValue
    @JsonValue
    private final Integer code;

    private final String description;

    /**
     * 根据数字 code 反查枚举（手动转换时使用）
     *
     * @param code 数据库存储的角色值
     * @return 对应的 UserRole 枚举，找不到返回 null
     */
    public static UserRole fromCode(Integer code) {
        if (code == null) return null;
        for (UserRole role : values()) {
            if (role.code.equals(code)) return role;
        }
        return null;
    }
}
