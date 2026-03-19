package com.oralstar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oralstar.entity.MakeupCard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

/**
 * 补签卡Mapper接口
 */
@Mapper
public interface MakeupCardMapper extends BaseMapper<MakeupCard> {

    /**
     * 查询用户有效的补签卡（未使用且未过期）
     * 
     * @param userOpenid 用户openid
     * @param now 当前时间
     * @return 有效的补签卡
     */
    @Select("SELECT * FROM makeup_card WHERE user_openid = #{userOpenid} AND status = 0 AND expire_at > #{now} ORDER BY expire_at ASC LIMIT 1")
    MakeupCard selectValidCard(@Param("userOpenid") String userOpenid, @Param("now") LocalDateTime now);

    /**
     * 统计用户有效的补签卡数量
     * 
     * @param userOpenid 用户openid
     * @param now 当前时间
     * @return 有效补签卡数量
     */
    @Select("SELECT COUNT(*) FROM makeup_card WHERE user_openid = #{userOpenid} AND status = 0 AND expire_at > #{now}")
    int countValidCards(@Param("userOpenid") String userOpenid, @Param("now") LocalDateTime now);

    /**
     * 将过期的补签卡标记为已过期
     * 
     * @param now 当前时间
     * @return 更新的记录数
     */
    @Update("UPDATE makeup_card SET status = 2 WHERE status = 0 AND expire_at <= #{now}")
    int markExpiredCards(@Param("now") LocalDateTime now);
}
