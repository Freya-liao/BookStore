package com.gdou.service;

import com.gdou.entity.Category;

import java.util.List;

/**
 * 图书分类业务接口
 */
public interface CategoryService {
    /** 查询全部分类（按排序号升序） */
    List<Category> listAll();

    /** 新增分类 */
    void create(Category category);

    /** 编辑分类 */
    void update(Category category);

    /** 删除分类（该分类下还有图书时不允许删除） */
    void delete(Integer id);
}
