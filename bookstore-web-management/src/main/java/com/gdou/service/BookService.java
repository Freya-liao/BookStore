package com.gdou.service;

import com.gdou.common.PageResult;
import com.gdou.dto.BookDTO;
import com.gdou.dto.BookQueryDTO;
import com.gdou.vo.BookVO;

import java.util.List;

/**图书业务接口*/

public interface BookService {
    /** 前台分页查询（搜索 / 分类 / 排序 / 价格区间） */
    PageResult<BookVO> queryPage(BookQueryDTO dto);

    /** 前台：图书详情（含收藏数、评论数） */
    BookVO getDetail(Long id);

    /** 首页热门图书 */
    List<BookVO> hotBooks(Integer limit);

    /** 管理员：新增图书 */
    void create(BookDTO dto);

    /** 管理员：编辑图书 */
    void update(Long id, BookDTO dto);

    /** 管理员：上架 / 下架切换 */
    void toggleStatus(Long id);

    /** 管理员：逻辑删除图书 */
    void delete(Long id);

    /** 管理员：分页查询（含下架图书） */
    PageResult<BookVO> adminList(BookQueryDTO dto);
}
