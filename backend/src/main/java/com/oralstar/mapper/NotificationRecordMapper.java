package com.oralstar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oralstar.entity.NotificationRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * 通知记录Mapper接口
 */
@Mapper
public interface NotificationRecordMapper extends BaseMapper<NotificationRecord> {

    /**
     * 统计用户在指定时间范围内某类型通知的发送次数
     *
     * @param userOpenid 用户openid
     * @param notificationType 通知类型
     * @param startTime 开始时间
     * @return 发送次数
     */
    @Select("SELECT COUNT(*) FROM notification_record " +
            "WHERE user_openid = #{userOpenid} " +
            "AND notification_type = #{notificationType} " +
            "AND created_at >= #{startTime} " +
            "AND status = 'sent'")
    int countSentNotifications(@Param("userOpenid") String userOpenid,
                               @Param("notificationType") String notificationType,
                               @Param("startTime") LocalDateTime startTime);
}
