package com.example.jspendproject.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页统一响应体
 * 用于所有分页查询接口的返回格式
 *
 * 前端接收格式示例：
 * {
 *   "code": 200,
 *   "message": "操作成功",
 *   "data": {
 *     "records": [...],
 *     "total": 100,
 *     "pages": 10,
 *     "current": 1,
 *     "size": 10
 *   }
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    /** 当前页数据列表 */
    private List<T> records;

    /** 总记录数 */
    private Long total;

    /** 总页数 */
    private Long pages;

    /** 当前页码（从1开始） */
    private Long current;

    /** 每页大小 */
    private Long size;

    /**
     * 快速构建分页结果（直接从 MyBatis-Plus 的 Page 对象构建）
     */
    public static <T> PageResult<T> of(com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> page) {
        return new PageResult<>(
                page.getRecords(),
                page.getTotal(),
                page.getPages(),
                page.getCurrent(),
                page.getSize()
        );
    }
}
