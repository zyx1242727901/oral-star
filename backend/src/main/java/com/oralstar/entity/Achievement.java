package com.oralstar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成就勋章实体类
 * 对应数据库表 achievement
 * 
 * 勋章代码说明：
 * 正确率勋章（4个）：
 *   accuracy_80: 小小数学家（单次练习正确率≥80%）
 *   accuracy_90: 数学小达人（单次练习正确率≥90%）
 *   accuracy_100: 数学小天才（单次练习正确率100%，≥10题）
 *   accuracy_master: 零失误大师（累计10次100%正确率）
 * 
 * 数量勋章（4个）：
 *   count_100: 百题斩（累计完成100题）
 *   count_1000: 千题斩（累计完成1000题）
 *   count_10000: 万题斩（累计完成10000题）
 *   count_50000: 题海无涯（累计完成50000题）
 * 
 * 坚持勋章（4个）：
 *   streak_3: 初露锋芒（连续打卡3天）
 *   streak_7: 小有成就（连续打卡7天）
 *   streak_30: 持之以恒（连续打卡30天）
 *   streak_100: 学霸养成（连续打卡100天）
 */
@Data
@TableName("achievement")
public class Achievement {

    /**
     * 成就ID，自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 孩子ID，关联child表
     */
    @TableField("child_id")
    private Long childId;

    /**
     * 勋章代码，如：accuracy_80、streak_3等
     */
    @TableField("achievement_code")
    private String achievementCode;

    /**
     * 勋章名称，如：小小数学家、初露锋芒等
     */
    @TableField("achievement_name")
    private String achievementName;

    /**
     * 解锁时间
     */
    @TableField("unlocked_at")
    private LocalDateTime unlockedAt;

    /**
     * 是否新获得（0-已查看，1-新获得，用于展示动画）
     */
    @TableField("is_new")
    private Boolean isNew;
}
