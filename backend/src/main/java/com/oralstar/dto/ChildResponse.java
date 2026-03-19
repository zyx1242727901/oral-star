package com.oralstar.dto;

import com.oralstar.entity.Child;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 孩子档案响应DTO
 */
@Data
public class ChildResponse {

    /**
     * 孩子ID
     */
    private Long childId;

    /**
     * 孩子姓名
     */
    private String name;

    /**
     * 年级
     */
    private Integer grade;

    /**
     * 头像编号
     */
    private Integer avatarId;

    /**
     * 当前难度
     */
    private String difficulty;

    /**
     * 是否为当前激活孩子
     */
    private Boolean isActive;

    /**
     * 是否被冻结
     */
    private Boolean isFrozen;

    /**
     * 每日目标题数
     */
    private Integer dailyTarget;

    /**
     * 主题色
     */
    private String themeColor;

    /**
     * 当前等级
     */
    private Integer level;

    /**
     * 当前经验值
     */
    private Integer exp;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 从实体类转换为响应DTO
     */
    public static ChildResponse fromEntity(Child child) {
        if (child == null) {
            return null;
        }
        ChildResponse response = new ChildResponse();
        response.setChildId(child.getId());
        response.setName(child.getName());
        response.setGrade(child.getGrade());
        response.setAvatarId(child.getAvatarId());
        response.setDifficulty(child.getDifficulty());
        response.setIsActive(child.getIsActive());
        response.setIsFrozen(child.getIsFrozen());
        response.setDailyTarget(child.getDailyTarget());
        response.setThemeColor(child.getThemeColor());
        response.setLevel(child.getLevel());
        response.setExp(child.getExp());
        response.setCreatedAt(child.getCreatedAt());
        return response;
    }
}
