package com.example.jspendproject.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.example.jspendproject.common.enums.UserRole;
import com.example.jspendproject.common.enums.UserStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体
 * 对应数据库表：t_user
 *
 * 字段说明：
 *   role   → UserRole 枚举（0管理员 1教师 2学生），MyBatis-Plus 自动映射
 *   status → UserStatus 枚举（0禁用 1正常），MyBatis-Plus 自动映射
 *
 * 注意：此类仅作为数据库映射模型使用。
 *   接收前端请求 → 使用 DTO（如 UserRegisterDTO）
 *   返回给前端   → 使用 VO（如 UserVO），避免密码等敏感字段泄露
 */
@Data
@TableName("t_user")
public class User {

    /** 用户ID，自增主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录账号，唯一 */
    private String username;

    /** 加密后的密码（MD5），不得返回给前端 */
    private String password;

    /** 显示昵称 */
    private String nickname;

    /**
     * 用户角色
     * 数据库存储整数（0/1/2），MyBatis-Plus 通过 @EnumValue 自动与枚举互转
     *   UserRole.ADMIN   = 0 管理员
     *   UserRole.TEACHER = 1 教师
     *   UserRole.STUDENT = 2 学生
     */
    private UserRole role;

    /**
     * 账号状态
     * 数据库存储整数（0/1），MyBatis-Plus 通过 @EnumValue 自动与枚举互转
     *   UserStatus.DISABLED = 0 禁用
     *   UserStatus.ACTIVE   = 1 正常
     */
    private UserStatus status;

    /**
     * 注册时间，插入时由 MyBatisPlusMetaHandler 自动填充
     * 无需手动赋值
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
