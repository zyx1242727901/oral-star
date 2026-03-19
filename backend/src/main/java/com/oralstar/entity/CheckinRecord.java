package com.oralstar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 打卡记录实体类
 * 对应数据库表 checkin_record
 */
@Data
@TableName("checkin_record")
public class CheckinRecord {

    /**
     * 打卡记录ID，自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 孩子ID，关联child表
     */
    @TableField("child_id")
    private Long childId;

    /**
     * 打卡日期
     */
    @TableField("checkin_date")
    private LocalDate checkinDate;

    /**
     * 当日完成题数
     */
    @TableField("questions_completed")
    private Integer questionsCompleted;

    /**
     * 是否达成目标（0-未达成，1-已达成）
     */
    @TableField("is_target_reached")
    private Boolean isTargetReached;

    /**
     * 是否为补签（0-正常打卡，1-补签）
     */
    @TableField("is_makeup")
    private Boolean isMakeup;

    /**
     * 记录创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
