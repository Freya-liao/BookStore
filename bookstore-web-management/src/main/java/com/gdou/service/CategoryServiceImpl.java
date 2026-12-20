package com.gdou.service;

import com.gdou.common.BusinessException;
import com.gdou.common.ResultCode;
import com.gdou.entity.Category;
import com.gdou.mapper.BookMapper;
import com.gdou.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 分类业务实现 */
@Service
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;

    // 注入图书 Mapper：删除分类前要检查"这个分类下还有没有图书"
    @Autowired
    private BookMapper bookMapper;

    @Override
    public List<Category> listAll() {
        return categoryMapper.selectAll();
    }

     // 新增分类
     // @Transactional：加事务，方法内所有数据库操作要么全成功要么全回滚
    @Override
    @Transactional(rollbackFor = Exception.class)// 遇到任何异常都回滚
    public void create(Category category) {
        // 强制把 id 设为 null：防止前端传了 id，导致 insert 时主键冲突
        // 自增主键应该由数据库生成，不该由前端指定
        category.setId(null);
        // 执行插入：把分类写进 category 表
        categoryMapper.insert(category);
    }

    // 流程：先判断"分类是否存在"→ 存在才更新
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Category category) {
        if (category.getId() == null || categoryMapper.selectById(category.getId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        // 校验通过，执行更新：按 id 修改分类名等字段
        categoryMapper.updateById(category);
    }

    //删除前检查有没有图书挂在它下面，有就不让删
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id) {
        if (bookMapper.countByCategoryId(id) > 0) {
            // >0 = 还有图书用着这个分类 → 抛异常，提示不能删
            throw new BusinessException(ResultCode.ERROR.getCode(), "该分类下还有图书，不能删除");
        }
        // 没有图书关联，安全删除这条分类
        categoryMapper.deleteById(id);
    }
}
