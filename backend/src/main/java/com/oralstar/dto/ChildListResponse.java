package com.oralstar.dto;

import lombok.Data;

import java.util.List;

/**
 * 孩子列表响应DTO
 * 包含孩子列表和最大孩子数量限制
 */
@Data
public class ChildListResponse {

    /**
     * 孩子列表
     */
    private List<ChildResponse> children;

    /**
     * 最大孩子数量限制
     */
    private Integer maxChildren;

    /**
     * 创建响应对象
     *
     * @param children 孩子列表
     * @param maxChildren 最大孩子数量
     * @return 响应对象
     */
    public static ChildListResponse of(List<ChildResponse> children, int maxChildren) {
        ChildListResponse response = new ChildListResponse();
        response.setChildren(children);
        response.setMaxChildren(maxChildren);
        return response;
    }
}
