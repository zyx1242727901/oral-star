package com.oralstar.service;

import com.oralstar.dto.CreateChildRequest;
import com.oralstar.dto.ChildResponse;
import com.oralstar.dto.UpdateChildRequest;
import com.oralstar.dto.UpdateChildResponse;

import java.util.List;

/**
 * 孩子档案服务接口
 */
public interface ChildService {

    /**
     * 创建孩子档案
     *
     * @param userOpenid 用户openid
     * @param request    创建请求
     * @return 创建的孩子档案信息
     */
    ChildResponse createChild(String userOpenid, CreateChildRequest request);

    /**
     * 获取用户的孩子列表
     *
     * @param userOpenid 用户openid
     * @return 孩子列表
     */
    List<ChildResponse> getChildList(String userOpenid);

    /**
     * 获取用户当前激活的孩子
     *
     * @param userOpenid 用户openid
     * @return 当前激活的孩子，如果没有则返回null
     */
    ChildResponse getActiveChild(String userOpenid);

    /**
     * 切换激活孩子
     *
     * @param userOpenid 用户openid
     * @param childId    要激活的孩子ID
     * @return 切换后的孩子信息
     */
    ChildResponse switchActiveChild(String userOpenid, Long childId);

    /**
     * 更新孩子信息（旧方法，保留兼容）
     *
     * @param userOpenid 用户openid
     * @param childId    孩子ID
     * @param name       新姓名（可选）
     * @param grade      新年级（可选）
     * @param avatarId   新头像（可选）
     * @param dailyTarget 新每日目标（可选）
     * @return 更新后的孩子信息
     */
    ChildResponse updateChild(String userOpenid, Long childId, String name, Integer grade, Integer avatarId, Integer dailyTarget);

    /**
     * 更新孩子信息（新方法，支持返回gradeChanged标记）
     *
     * @param userOpenid 用户openid
     * @param request    更新请求
     * @return 更新后的孩子信息，包含gradeChanged标记
     */
    UpdateChildResponse updateChildWithRequest(String userOpenid, UpdateChildRequest request);

    /**
     * 统计用户的孩子数量
     *
     * @param userOpenid 用户openid
     * @return 孩子数量
     */
    int countChildren(String userOpenid);

    /**
     * 检查用户是否有孩子档案
     *
     * @param userOpenid 用户openid
     * @return 是否有孩子档案
     */
    boolean hasChildren(String userOpenid);

    /**
     * 删除孩子档案
     *
     * @param userOpenid 用户openid
     * @param childId    要删除的孩子ID
     * @return 删除结果，包含切换到的新激活孩子ID（如果删除的是当前激活孩子）
     */
    com.oralstar.dto.DeleteChildResponse deleteChild(String userOpenid, Long childId);
}
