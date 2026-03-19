package com.oralstar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oralstar.entity.InviteRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 邀请记录Mapper接口
 */
@Mapper
public interface InviteRecordMapper extends BaseMapper<InviteRecord> {

    /**
     * 根据被邀请人openid查询邀请记录
     * 
     * @param inviteeOpenid 被邀请人openid
     * @return 邀请记录
     */
    @Select("SELECT * FROM invite_record WHERE invitee_openid = #{inviteeOpenid}")
    InviteRecord selectByInviteeOpenid(@Param("inviteeOpenid") String inviteeOpenid);

    /**
     * 根据邀请人openid统计邀请人数
     * 
     * @param inviterOpenid 邀请人openid
     * @return 邀请人数
     */
    @Select("SELECT COUNT(*) FROM invite_record WHERE inviter_openid = #{inviterOpenid}")
    int countByInviterOpenid(@Param("inviterOpenid") String inviterOpenid);

    /**
     * 根据邀请人openid统计已发放奖励的邀请人数
     * 
     * @param inviterOpenid 邀请人openid
     * @return 已发放奖励的邀请人数
     */
    @Select("SELECT COUNT(*) FROM invite_record WHERE inviter_openid = #{inviterOpenid} AND reward_issued = 1")
    int countRewardIssuedByInviterOpenid(@Param("inviterOpenid") String inviterOpenid);

    /**
     * 根据设备ID查询邀请记录
     * 
     * @param deviceId 设备ID
     * @return 邀请记录
     */
    @Select("SELECT * FROM invite_record WHERE invitee_device_id = #{deviceId} LIMIT 1")
    InviteRecord selectByDeviceId(@Param("deviceId") String deviceId);
}
