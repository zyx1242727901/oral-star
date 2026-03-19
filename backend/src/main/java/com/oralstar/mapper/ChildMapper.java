package com.oralstar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oralstar.entity.Child;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 孩子档案Mapper接口
 */
@Mapper
public interface ChildMapper extends BaseMapper<Child> {

    /**
     * 根据用户openid查询孩子列表
     */
    @Select("SELECT * FROM child WHERE user_openid = #{userOpenid} ORDER BY created_at ASC")
    List<Child> selectByUserOpenid(@Param("userOpenid") String userOpenid);

    /**
     * 统计用户的孩子数量
     */
    @Select("SELECT COUNT(*) FROM child WHERE user_openid = #{userOpenid}")
    int countByUserOpenid(@Param("userOpenid") String userOpenid);

    /**
     * 查询用户是否有孩子档案
     */
    @Select("SELECT COUNT(*) > 0 FROM child WHERE user_openid = #{userOpenid}")
    boolean existsByUserOpenid(@Param("userOpenid") String userOpenid);
}
