package com.oralstar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oralstar.entity.Achievement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 成就勋章 Mapper 接口
 */
@Mapper
public interface AchievementMapper extends BaseMapper<Achievement> {

    /**
     * 查询孩子已获得的所有勋章代码
     */
    @Select("SELECT achievement_code FROM achievement WHERE child_id = #{childId}")
    List<String> selectAchievementCodesByChildId(@Param("childId") Long childId);

    /**
     * 查询孩子是否已获得某个勋章
     */
    @Select("SELECT COUNT(*) > 0 FROM achievement WHERE child_id = #{childId} AND achievement_code = #{code}")
    boolean existsByChildIdAndCode(@Param("childId") Long childId, @Param("code") String code);

    /**
     * 查询孩子新获得的勋章（is_new = 1）
     */
    @Select("SELECT * FROM achievement WHERE child_id = #{childId} AND is_new = 1")
    List<Achievement> selectNewAchievementsByChildId(@Param("childId") Long childId);

    /**
     * 查询孩子最新获得的勋章（按解锁时间倒序，限制数量）
     */
    @Select("SELECT * FROM achievement WHERE child_id = #{childId} ORDER BY unlocked_at DESC LIMIT #{limit}")
    List<Achievement> selectLatestAchievementsByChildId(@Param("childId") Long childId, @Param("limit") int limit);
}
