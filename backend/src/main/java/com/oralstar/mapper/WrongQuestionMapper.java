package com.oralstar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oralstar.entity.WrongQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 错题Mapper接口
 */
@Mapper
public interface WrongQuestionMapper extends BaseMapper<WrongQuestion> {

    /**
     * 统计孩子的错题数量
     */
    @Select("SELECT COUNT(*) FROM wrong_question WHERE child_id = #{childId}")
    Integer countByChildId(@Param("childId") Long childId);
}
