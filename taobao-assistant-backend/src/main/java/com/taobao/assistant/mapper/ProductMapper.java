package com.taobao.assistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taobao.assistant.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;
import java.util.List;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    @Select("SELECT status, COUNT(*) as count FROM t_product WHERE user_id = #{userId} AND deleted = 0 GROUP BY status")
    List<Map<String, Object>> countByStatus(@Param("userId") Long userId);
}
