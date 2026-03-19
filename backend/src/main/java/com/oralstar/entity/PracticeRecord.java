package com.oralstar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 练习记录实体类
 * 对应数据库表 practice_record
 */
@Data
@TableName("practice_record")
public class PracticeRecord {

    /**
     * 练习记录ID，自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 孩子ID，关联child表
     */
    @TableField("child_id")
    private Long childId;

    /**
     * 练习日期，用于打卡统计
     */
    @TableField("practice_date")
    private LocalDate practiceDate;

    /**
     * 本次练习总题数
     */
    @TableField("total_questions")
    private Integer totalQuestions;

    /**
     * 正确题数
     */
    @TableField("correct_count")
    private Integer correctCount;

    /**
     * 错误题数
     */
    @TableField("wrong_count")
    private Integer wrongCount;

    /**
     * 正确率，百分比（如85.50表示85.50%）
     */
    private BigDecimal accuracy;

    /**
     * 用时秒数
     */
    @TableField("duration_seconds")
    private Integer durationSeconds;

    /**
     * 获得经验值
     */
    @TableField("exp_earned")
    private Integer expEarned;

    /**
     * 练习难度
     */
    private String difficulty;

    /**
     * 题型JSON数组
     */
    @TableField("question_types")
    private String questionTypes;

    /**
     * 是否完成（0-未完成/中途退出，1-已完成）
     */
    @TableField("is_completed")
    private Boolean isCompleted;

    /**
     * 来源：online-在线练习，paper-纸质录入
     */
    private String source;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
