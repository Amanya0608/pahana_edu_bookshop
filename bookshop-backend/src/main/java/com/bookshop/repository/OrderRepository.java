package com.bookshop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bookshop.model.Order;
import com.bookshop.model.User;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);
    List<Order> findByUserEmail(String email);
    List<Order> findByStatus(String status);

    // Custom query to find all orders, sorted by createdAt in descending order
    @Query("SELECT o FROM Order o ORDER BY o.createdAt DESC")
    List<Order> findAllOrderByCreatedAtDesc();

    List<Order> findByUserOrderByCreatedAtDesc(User user);
    
    // Custom query with join fetch to ensure order items are loaded
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items ORDER BY o.createdAt DESC")
    List<Order> findAllWithItemsOrderByCreatedAtDesc();
    
    // Custom query with join fetch for user orders
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.user = :user ORDER BY o.createdAt DESC")
    List<Order> findByUserWithItemsOrderByCreatedAtDesc(User user);
}
