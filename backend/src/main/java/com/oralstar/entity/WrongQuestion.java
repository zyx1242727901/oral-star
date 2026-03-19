package com.oralstar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 错题实体类
 * 对应数据库表 wrong_question
 */
@Data
@TableName("wrong_question")
public class WrongQuestion {

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 孩子ID
     */
    private Long childId;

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
    private String correctAnswer;

    /**
     * 用户错误答案
     */
    private String userAnswer;

    /**
     * 错误次数
     */
    private Integer wrongCount;

    /**
     * 最后错误时间
     */
    @TableField("last_wrong_at")
    private LocalDateTime lastWrongAt;

    /**
     * 最后答对时间
     */
    @TableField("last_correct_time")
    private LocalDateTime lastCorrectTime;

    /**
     * 连续答对次数（用于判断是否移出错题库，连续2次答对则移出）
     */
    @TableField("consecutive_correct_count")
    private Integer consecutiveCorrectCount;

    /**
     * 是否已掌握：0-否，1-是
     */
    @TableField("is_mastered")
    private Boolean isMastered;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}