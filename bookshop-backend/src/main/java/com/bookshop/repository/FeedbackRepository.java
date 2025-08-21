package com.bookshop.repository;

import com.bookshop.model.Feedback;
import com.bookshop.model.User;
import com.bookshop.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    
    // Find all approved and visible feedbacks for home page display
    List<Feedback> findByApprovedTrueAndVisibleTrueOrderByCreatedAtDesc();
    
    // Find approved feedbacks with pagination for home page
    Page<Feedback> findByApprovedTrueAndVisibleTrueOrderByCreatedAtDesc(Pageable pageable);
    
    // Find feedbacks by user
    List<Feedback> findByUserAndVisibleTrueOrderByCreatedAtDesc(User user);
    
    // Find feedbacks by book
    List<Feedback> findByBookAndApprovedTrueAndVisibleTrueOrderByCreatedAtDesc(Book book);
    
    // Find feedbacks by type (book or service)
    List<Feedback> findByFeedbackTypeAndApprovedTrueAndVisibleTrueOrderByCreatedAtDesc(String feedbackType);
    
    // Admin: Find all feedbacks for management
    Page<Feedback> findByVisibleTrueOrderByCreatedAtDesc(Pageable pageable);
    
    // Admin: Find pending approval feedbacks
    List<Feedback> findByApprovedFalseAndVisibleTrueOrderByCreatedAtDesc();
    
    // Count approved feedbacks
    long countByApprovedTrueAndVisibleTrue();
    
    // Find recent feedbacks (last 10)
    @Query("SELECT f FROM Feedback f WHERE f.approved = true AND f.visible = true ORDER BY f.createdAt DESC")
    List<Feedback> findTop10ByApprovedTrueAndVisibleTrueOrderByCreatedAtDesc();
}
