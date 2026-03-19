package com.oralstar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oralstar.entity.CheckinRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 打卡记录 Mapper 接口
 */
@Mapper
public interface CheckinRecordMapper extends BaseMapper<CheckinRecord> {

    /**
     * 查询孩子某天的打卡记录
     */
    @Select("SELECT * FROM checkin_record WHERE child_id = #{childId} AND checkin_date = #{date}")
    CheckinRecord selectByChildIdAndDate(@Param("childId") Long childId, @Param("date") LocalDate date);

    /**
     * 查询孩子最近N天的打卡记录（按日期倒序）
     */
    @Select("SELECT * FROM checkin_record WHERE child_id = #{childId} ORDER BY checkin_date DESC LIMIT #{days}")
    List<CheckinRecord> selectRecentByChildId(@Param("childId") Long childId, @Param("days") int days);

    /**
     * 计算孩子的连续打卡天数（从指定日期往前算）
     * 使用递归CTE查询连续打卡天数
     */
    @Select("""
        WITH RECURSIVE streak AS (
            SELECT checkin_date, 1 as day_count
            FROM checkin_record 
            WHERE child_id = #{childId} AND checkin_date = #{date}
            UNION ALL
            SELECT cr.checkin_date, s.day_count + 1
            FROM checkin_record cr
            INNER JOIN streak s ON cr.checkin_date = DATE_SUB(s.checkin_date, INTERVAL 1 DAY)
            WHERE cr.child_id = #{childId}
        )
        SELECT COALESCE(MAX(day_count), 0) FROM streak
        """)
    Integer calculateStreakDays(@Param("childId") Long childId, @Param("date") LocalDate date);

    /**
     * 查询孩子某个日期范围内的打卡记录
     */
    @Select("SELECT * FROM checkin_record WHERE child_id = #{childId} AND checkin_date BETWEEN #{startDate} AND #{endDate} ORDER BY checkin_date")
    List<CheckinRecord> selectByChildIdAndDateRange(@Param("childId") Long childId, 
                                                     @Param("startDate") LocalDate startDate, 
                                                     @Param("endDate") LocalDate endDate);
}
