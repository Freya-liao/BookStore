package com.gdou.mapper;

import com.gdou.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
@Mapper
/** 分类 Mapper */
public interface CategoryMapper {
    int insert(Category category);
    Category selectById(@Param("id") Integer id);
    int updateById(Category category);
    int deleteById(@Param("id") Integer id);
    List<Category> selectAll();
}
