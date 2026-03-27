-- ==========================================
-- 智考宝 (JSPEndProject) 数据库初始化脚本
-- 包含 13 张核心数据表及初始数据
-- ==========================================

-- 1. 科目表
CREATE TABLE IF NOT EXISTS `t_subject` (
                                           `id` bigint NOT NULL AUTO_INCREMENT COMMENT '科目ID',
                                           `name` varchar(50) NOT NULL COMMENT '科目名称',
    `sort_order` int DEFAULT '0' COMMENT '排序权重',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科目表';

-- 2. 用户表
CREATE TABLE IF NOT EXISTS `t_user` (
                                        `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
                                        `username` varchar(50) NOT NULL COMMENT '登录账号',
    `password` varchar(100) NOT NULL COMMENT '加密密码',
    `nickname` varchar(50) NOT NULL COMMENT '显示昵称',
    `role` tinyint NOT NULL COMMENT '角色: 0管理员 1教师 2学生',
    `status` tinyint DEFAULT '1' COMMENT '状态: 0禁用 1正常',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 3. 班级表
CREATE TABLE IF NOT EXISTS `t_class` (
                                         `id` bigint NOT NULL AUTO_INCREMENT COMMENT '班级ID',
                                         `name` varchar(100) NOT NULL COMMENT '班级名称',
    `teacher_id` bigint NOT NULL COMMENT '创建教师ID',
    `invite_code` varchar(20) NOT NULL COMMENT '邀请码',
    `notice` varchar(500) DEFAULT NULL COMMENT '班级公告',
    `is_deleted` tinyint DEFAULT '0' COMMENT '软删除标记',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_invite_code` (`invite_code`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

-- 4. 班级学生关联表 (加了唯一索引防重复入班)
CREATE TABLE IF NOT EXISTS `t_class_student` (
                                                 `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关系ID',
                                                 `class_id` bigint NOT NULL COMMENT '班级ID',
                                                 `student_id` bigint NOT NULL COMMENT '学生ID',
                                                 `join_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
                                                 PRIMARY KEY (`id`),
    UNIQUE KEY `uk_class_student` (`class_id`,`student_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级学生关联表';

-- 5. 题库表
CREATE TABLE IF NOT EXISTS `t_question_bank` (
                                                 `id` bigint NOT NULL AUTO_INCREMENT COMMENT '题库ID',
                                                 `title` varchar(100) NOT NULL COMMENT '题库名称',
    `subject_id` bigint NOT NULL COMMENT '科目ID',
    `owner_id` bigint NOT NULL COMMENT '创建者ID',
    `scope` tinyint DEFAULT '0' COMMENT '可见范围: 0私有 1班级共享 2公共',
    `description` varchar(500) DEFAULT NULL COMMENT '题库简介',
    `is_deleted` tinyint DEFAULT '0' COMMENT '软删除标记',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库表';

-- 6. 题库班级共享表 (加了唯一索引防重复共享)
CREATE TABLE IF NOT EXISTS `t_bank_class` (
                                              `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关系ID',
                                              `bank_id` bigint NOT NULL COMMENT '题库ID',
                                              `class_id` bigint NOT NULL COMMENT '班级ID',
                                              `share_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '共享时间',
                                              PRIMARY KEY (`id`),
    UNIQUE KEY `uk_bank_class` (`bank_id`,`class_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库班级共享表';

-- 7. 题目表
CREATE TABLE IF NOT EXISTS `t_question` (
                                            `id` bigint NOT NULL AUTO_INCREMENT COMMENT '题目ID',
                                            `bank_id` bigint NOT NULL COMMENT '题库ID',
                                            `type` tinyint NOT NULL COMMENT '题型: 1单选 2多选 3判断',
                                            `content` text NOT NULL COMMENT '题干',
                                            `option_a` varchar(500) DEFAULT NULL COMMENT '选项A',
    `option_b` varchar(500) DEFAULT NULL COMMENT '选项B',
    `option_c` varchar(500) DEFAULT NULL COMMENT '选项C',
    `option_d` varchar(500) DEFAULT NULL COMMENT '选项D',
    `answer` varchar(50) NOT NULL COMMENT '正确答案',
    `analysis` text COMMENT '解析',
    `score` decimal(5,1) DEFAULT '2.0' COMMENT '分值',
    `sort_order` int DEFAULT '0' COMMENT '排序',
    `is_deleted` tinyint DEFAULT '0' COMMENT '软删除标记',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- 8. 考试表
CREATE TABLE IF NOT EXISTS `t_exam` (
                                        `id` bigint NOT NULL AUTO_INCREMENT COMMENT '考试ID',
                                        `title` varchar(100) NOT NULL COMMENT '考试名称',
    `bank_id` bigint NOT NULL COMMENT '题库ID',
    `teacher_id` bigint NOT NULL COMMENT '教师ID',
    `exam_type` tinyint DEFAULT '1' COMMENT '1正式 2模拟',
    `duration` int DEFAULT NULL COMMENT '时长(分钟)',
    `total_score` decimal(5,1) NOT NULL COMMENT '满分',
    `pass_score` decimal(5,1) NOT NULL COMMENT '及格分',
    `is_publish` tinyint DEFAULT '0' COMMENT '是否发布: 0否 1是',
    `start_time` datetime DEFAULT NULL COMMENT '开始时间',
    `end_time` datetime DEFAULT NULL COMMENT '结束时间',
    `is_deleted` tinyint DEFAULT '0' COMMENT '软删除标记',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试表';

-- 9. 考试班级发布表
CREATE TABLE IF NOT EXISTS `t_exam_class` (
                                              `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关系ID',
                                              `exam_id` bigint NOT NULL COMMENT '考试ID',
                                              `class_id` bigint NOT NULL COMMENT '班级ID',
                                              PRIMARY KEY (`id`),
    UNIQUE KEY `uk_exam_class` (`exam_id`,`class_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试班级发布表';

-- 10. 考试记录表 (加了唯一索引防重复交卷)
CREATE TABLE IF NOT EXISTS `t_exam_record` (
                                               `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
                                               `user_id` bigint NOT NULL COMMENT '学生ID',
                                               `exam_id` bigint NOT NULL COMMENT '考试ID',
                                               `score` decimal(5,1) NOT NULL COMMENT '得分',
    `total_count` int NOT NULL COMMENT '总题数',
    `right_count` int NOT NULL COMMENT '对题数',
    `half_count` int NOT NULL COMMENT '漏选题数',
    `wrong_count` int NOT NULL COMMENT '错题数',
    `is_pass` tinyint NOT NULL COMMENT '是否及格: 0否 1是',
    `use_time` int NOT NULL COMMENT '用时(秒)',
    `submit_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '交卷时间',
    `submit_type` varchar(20) DEFAULT 'manual' COMMENT '交卷方式(manual/auto/absent)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_exam` (`user_id`,`exam_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试记录表';

-- 11. 答题详情表
CREATE TABLE IF NOT EXISTS `t_answer_detail` (
                                                 `id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
                                                 `record_id` bigint NOT NULL COMMENT '记录ID',
                                                 `question_id` bigint NOT NULL COMMENT '题目ID',
                                                 `user_answer` varchar(50) DEFAULT NULL COMMENT '用户答案',
    `score_get` decimal(5,1) NOT NULL COMMENT '该题得分',
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题详情表';

-- 12. 错题本表 (加了唯一索引防同一题重复加入)
CREATE TABLE IF NOT EXISTS `t_user_mistake` (
                                                `id` bigint NOT NULL AUTO_INCREMENT COMMENT '错题ID',
                                                `user_id` bigint NOT NULL COMMENT '用户ID',
                                                `question_id` bigint NOT NULL COMMENT '题目ID',
                                                `user_answer` varchar(50) DEFAULT NULL COMMENT '最后一次错误答案',
    `error_count` int DEFAULT '1' COMMENT '错误次数',
    `status` tinyint DEFAULT '0' COMMENT '掌握状态: 0未掌握 1已掌握',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_question` (`user_id`,`question_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='错题本表';

-- 13. 练习记录表
CREATE TABLE IF NOT EXISTS `t_practice_record` (
                                                   `id` bigint NOT NULL AUTO_INCREMENT COMMENT '练习记录ID',
                                                   `user_id` bigint NOT NULL COMMENT '用户ID',
                                                   `bank_id` bigint NOT NULL COMMENT '题库ID',
                                                   `total_count` int NOT NULL COMMENT '总题数',
                                                   `right_count` int NOT NULL COMMENT '答对数',
                                                   `use_time` int NOT NULL COMMENT '用时(秒)',
                                                   `finish_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '完成时间',
                                                   PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='练习记录表';

-- ==========================================
-- 初始核心数据导入 (开箱即用)
-- ==========================================

-- 插入默认管理员账号 (密码为 123456 的 MD5 值，因为你后续规划用 MD5 加密)
-- 123456 的 32位小写 MD5 是 e10adc3949ba59abbe56e057f20f883e
INSERT INTO `t_user` (`username`, `password`, `nickname`, `role`, `status`)
VALUES ('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 0, 1)
    ON DUPLICATE KEY UPDATE `username`='admin';

-- 插入基础科目字典
INSERT INTO `t_subject` (`name`, `sort_order`) VALUES
                                                   ('计算机基础', 1),
                                                   ('Java程序设计', 2),
                                                   ('高等数学', 3),
                                                   ('大学英语', 4)
    ON DUPLICATE KEY UPDATE `name`=VALUES(`name`);