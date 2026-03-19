package com.oralstar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oralstar.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据openid查询用户
     */
    @Select("SELECT * FROM user WHERE openid = #{openid}")
    User selectByOpenid(@Param("openid") String openid);

    /**
     * 根据邀请码查询用户
     */
    @Select("SELECT * FROM user WHERE invite_code = #{inviteCode}")
    User selectByInviteCode(@Param("inviteCode") String inviteCode);

    /**
     * 检查邀请码是否存在
     */
    @Select("SELECT COUNT(*) FROM user WHERE invite_code = #{inviteCode}")
    int countByInviteCode(@Param("inviteCode") String inviteCode);
}
