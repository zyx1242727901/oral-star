package com.oralstar.dto;

import com.oralstar.entity.Child;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 更新孩子信息响应DTO
 * 继承自ChildResponse，增加gradeChanged标记
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateChildResponse extends ChildResponse {

    /**
     * 是否修改了年级
     */
    private Boolean gradeChanged;

    /**
     * 从实体类转换为响应DTO
     *
     * @param child        孩子实体
     * @param gradeChanged 是否修改了年级
     * @return 更新响应DTO
     */
    public static UpdateChildResponse fromEntity(Child child, boolean gradeChanged) {
        if (child == null) {
            return null;
        }
        UpdateChildResponse response = new UpdateChildResponse();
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
        response.setGradeChanged(gradeChanged);
        return response;
    }
}
