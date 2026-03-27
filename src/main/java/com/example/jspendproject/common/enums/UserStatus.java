package com.example.jspendproject.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户状态枚举
 *
 * 对应数据库 t_user.status 字段：
 *   0 = 禁用
 *   1 = 正常
 *
 * 使用方式：
 *   // 设置状态
 *   user.setStatus(UserStatus.ACTIVE);
 *
 *   // 判断状态
 *   if (user.getStatus() == UserStatus.DISABLED) {
 *       throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
 *   }
 *
 *   // 获取描述
 *   user.getStatus().getDescription()  →  "正常"
 */
@Getter
@AllArgsConstructor
public enum UserStatus {

    DISABLED(0, "禁用"),
    ACTIVE(1, "正常");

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
     * @param code 数据库存储的状态值
     * @return 对应的 UserStatus 枚举，找不到返回 null
     */
    public static UserStatus fromCode(Integer code) {
        if (code == null) return null;
        for (UserStatus status : values()) {
            if (status.code.equals(code)) return status;
        }
        return null;
    }
}
