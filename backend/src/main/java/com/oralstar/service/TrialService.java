package com.oralstar.service;

/**
 * 试用期服务接口
 * 处理试用期状态检查和过期处理
 */
public interface TrialService {

    /**
     * 检查并处理所有试用期到期的用户
     * 定时任务调用
     * 
     * @return 处理的用户数量
     */
    int processExpiredTrialUsers();

    /**
     * 检查并冻结超过限制的孩子档案
     * 试用期到期后，超过3个孩子的档案需要冻结
     * 
     * @param userOpenid 用户openid
     * @return 冻结的孩子数量
     */
    int freezeExcessChildren(String userOpenid);

    /**
     * 解冻用户的所有孩子档案
     * 用户升级VIP后调用
     * 
     * @param userOpenid 用户openid
     * @return 解冻的孩子数量
     */
    int unfreezeAllChildren(String userOpenid);

    /**
     * 检查单个用户的试用期状态
     * 
     * @param userOpenid 用户openid
     * @return true表示试用期已过期
     */
    boolean checkTrialExpired(String userOpenid);

    /**
     * 获取用户冻结的孩子数量
     * 
     * @param userOpenid 用户openid
     * @return 冻结的孩子数量
     */
    int getFrozenChildrenCount(String userOpenid);
}
