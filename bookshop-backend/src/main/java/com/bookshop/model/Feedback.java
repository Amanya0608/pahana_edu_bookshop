package com.bookshop.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

// Represents feedback from users about books or services in the bookshop application
@Entity
@Table(name = "feedbacks")
public class Feedback extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @NotBlank
    @Size(min = 2, max = 100)
    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @NotBlank
    @Size(min = 10, max = 1000)
    @Column(name = "comment", nullable = false, columnDefinition = "TEXT")
    private String comment;

    @Min(1)
    @Max(5)
    @Column(name = "rating", nullable = false)
    private int rating;

    @Column(name = "feedback_type", length = 20)
    private String feedbackType; // "book" or "service"
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book; // Optional: for book-specific feedback

    @Column(name = "is_approved")
    private boolean approved = false; // Admin approval for display
    
    @Column(name = "is_visible")
    private boolean visible = true; // For soft delete

    // Constructors
    public Feedback() {}

    public Feedback(User user, String customerName, String comment, int rating, String feedbackType) {
        this.user = user;
        this.customerName = customerName;
        this.comment = comment;
        this.rating = rating;
        this.feedbackType = feedbackType;
    }

    public Feedback(User user, String customerName, String comment, int rating, String feedbackType, Book book) {
        this.user = user;
        this.customerName = customerName;
        this.comment = comment;
        this.rating = rating;
        this.feedbackType = feedbackType;
        this.book = book;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getFeedbackType() {
        return feedbackType;
    }

    public void setFeedbackType(String feedbackType) {
        this.feedbackType = feedbackType;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }
}
