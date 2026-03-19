package com.oralstar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 删除孩子响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeleteChildResponse {

    /**
     * 是否删除成功
     */
    private Boolean success;

    /**
     * 切换到的新激活孩子ID（如果删除的是当前激活孩子）
     * 如果删除的不是激活孩子，则为null
     */
    private Long switchedChildId;

    /**
     * 切换到的新激活孩子姓名
     */
    private String switchedChildName;

    /**
     * 创建成功响应
     */
    public static DeleteChildResponse success(Long switchedChildId, String switchedChildName) {
        return DeleteChildResponse.builder()
                .success(true)
                .switchedChildId(switchedChildId)
                .switchedChildName(switchedChildName)
                .build();
    }

    /**
     * 创建成功响应（无需切换）
     */
    public static DeleteChildResponse success() {
        return DeleteChildResponse.builder()
                .success(true)
                .build();
    }
}
