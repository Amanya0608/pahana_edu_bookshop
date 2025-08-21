package com.bookshop.repository;

import com.bookshop.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// This interface extends JpaRepository to provide CRUD operations for Book entities.
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByCategory(String category);
    List<Book> findByTitleContainingIgnoreCase(String title);
    List<Book> findByAuthorContainingIgnoreCase(String author);

    // Custom query to search for books by title, author, or category using JPQL.
    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(b.author) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(b.category) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Book> findBySearchTerm(@Param("searchTerm") String searchTerm);
    
    List<Book> findByStockGreaterThan(Integer stock);

    // Custom query to find the top-selling books, sorted by totalSold in descending order.
    @Query("SELECT b FROM Book b ORDER BY b.totalSold DESC")
    List<Book> findTopSellingBooks();

    // Custom query to find distinct categories of books.
    @Query("SELECT DISTINCT b.category FROM Book b")
    List<String> findDistinctCategories();
}
