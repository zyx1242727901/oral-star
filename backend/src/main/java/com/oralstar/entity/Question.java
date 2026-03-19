package com.oralstar.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 题目实体类
 * 用于内部存储题目信息（包含答案，用于后续校验）
 * 注意：题目是动态生成的，不需要持久化到数据库
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Question {

    /**
     * 题目ID（UUID）
     */
    private String id;

    /**
     * 题目内容
     */
    private String content;

    /**
     * 题目类型
     */
    private String type;

    /**
     * 题目难度
     */
    private String difficulty;

    /**
     * 正确答案
     */
    private String answer;

    /**
     * 题目来源：new-新题, wrong-错题复习, weak-薄弱点强化
     */
    private String source;

    /**
     * 关联的孩子ID
     */
    private Long childId;

    /**
     * 创建时间戳
     */
    private Long createdAt;
}
