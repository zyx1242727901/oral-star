package com.oralstar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oralstar.entity.PracticeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 练习记录 Mapper 接口
 */
@Mapper
public interface PracticeRecordMapper extends BaseMapper<PracticeRecord> {

    /**
     * 查询孩子某天的练习记录
     */
    @Select("SELECT * FROM practice_record WHERE child_id = #{childId} AND practice_date = #{date}")
    List<PracticeRecord> selectByChildIdAndDate(@Param("childId") Long childId, @Param("date") LocalDate date);

    /**
     * 统计孩子某天完成的总题数
     */
    @Select("SELECT COALESCE(SUM(total_questions), 0) FROM practice_record WHERE child_id = #{childId} AND practice_date = #{date} AND is_completed = 1")
    Integer sumTotalQuestionsByChildIdAndDate(@Param("childId") Long childId, @Param("date") LocalDate date);

    /**
     * 统计孩子累计完成的总题数
     */
    @Select("SELECT COALESCE(SUM(total_questions), 0) FROM practice_record WHERE child_id = #{childId} AND is_completed = 1")
    Integer sumTotalQuestionsByChildId(@Param("childId") Long childId);

    /**
     * 统计孩子100%正确率的练习次数
     */
    @Select("SELECT COUNT(*) FROM practice_record WHERE child_id = #{childId} AND accuracy = 100.00 AND total_questions >= 10 AND is_completed = 1")
    Integer countPerfectPractices(@Param("childId") Long childId);

    /**
     * 检查孩子某天是否有练习记录
     */
    @Select("SELECT COUNT(*) > 0 FROM practice_record WHERE child_id = #{childId} AND practice_date = #{date}")
    boolean existsByChildIdAndDate(@Param("childId") Long childId, @Param("date") LocalDate date);

    /**
     * 查询孩子某个日期范围内的练习记录
     */
    @Select("SELECT * FROM practice_record WHERE child_id = #{childId} AND practice_date BETWEEN #{startDate} AND #{endDate} ORDER BY practice_date")
    List<PracticeRecord> selectByChildIdAndDateRange(@Param("childId") Long childId, 
                                                      @Param("startDate") LocalDate startDate, 
                                                      @Param("endDate") LocalDate endDate);

    /**
     * 统计孩子累计答对的总题数
     */
    @Select("SELECT COALESCE(SUM(correct_count), 0) FROM practice_record WHERE child_id = #{childId} AND is_completed = 1")
    Integer sumCorrectCountByChildId(@Param("childId") Long childId);

    /**
     * 检查孩子某天是否已录入纸质练习
     */
    @Select("SELECT COUNT(*) > 0 FROM practice_record WHERE child_id = #{childId} AND practice_date = #{date} AND source = 'paper'")
    boolean existsPaperPracticeByChildIdAndDate(@Param("childId") Long childId, @Param("date") LocalDate date);
}
