package com.example.jspendproject.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 字段自动填充处理器
 *
 * 作用：让 Entity 中 @TableField(fill = FieldFill.INSERT) 和
 *       @TableField(fill = FieldFill.INSERT_UPDATE) 注解真正生效。
 *
 * 无需手动设置 createTime / updateTime，框架会在插入或更新时自动填充。
 *
 * 使用方式：在 Entity 字段上添加注解即可，例如：
 *   @TableField(fill = FieldFill.INSERT)
 *   private LocalDateTime createTime;
 *
 *   @TableField(fill = FieldFill.INSERT_UPDATE)
 *   private LocalDateTime updateTime;
 */
@Slf4j
@Component
public class MyBatisPlusMetaHandler implements MetaObjectHandler {

    /**
     * 插入时自动填充
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        log.debug("[MyBatis-Plus] 执行插入自动填充");
        // 填充 createTime（如果字段存在且为 null）
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        // 填充 updateTime（有些表在插入时也初始化 updateTime）
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }

    /**
     * 更新时自动填充
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        log.debug("[MyBatis-Plus] 执行更新自动填充");
        // 填充 updateTime
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}
