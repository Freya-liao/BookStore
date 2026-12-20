package com.gdou.mapper;

import com.gdou.entity.Book;
import com.gdou.vo.BookVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
@Mapper
public interface BookMapper {
    int insert(Book book);
    Book selectById(@Param("id") Long id);
    int updateById(Book book);
    int deleteById(@Param("id") Long id);
    Long countByCategoryId(@Param("categoryId") Integer categoryId);

    @Select("SELECT id, book_name AS bookName, author, price, stock, sales, cover, " +
            "description, category_id AS categoryId, status, create_time AS createTime " +
            "FROM book WHERE is_deleted = 0 AND status = 1")

    List<BookVO> selectBookPage(@Param("keyword") String keyword,
                                @Param("categoryId") Integer categoryId,
                                @Param("sort") String sort,
                                @Param("minPrice") BigDecimal minPrice,
                                @Param("maxPrice") BigDecimal maxPrice);

    List<BookVO> selectHotBooks();

    List<Book> selectAdminBooks(@Param("keyword") String keyword,
                                @Param("categoryId") Integer categoryId,
                                @Param("status") Integer status);
    Long countAdminBooks(@Param("keyword") String keyword,
                         @Param("categoryId") Integer categoryId,
                         @Param("status") Integer status);

    int decreaseStock(@Param("bookId") Long bookId, @Param("quantity") Integer quantity);
    int increaseStock(@Param("bookId") Long bookId, @Param("quantity") Integer quantity);
}
