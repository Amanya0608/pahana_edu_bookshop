package com.bookshop.model;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

// Represents an order in the bookshop application
@Entity
@Table(name = "orders")
public class Order extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "user_email", length = 100)
    private String userEmail;

    @Column(name = "order_number", length = 50, unique = true)
    private String orderNumber;

    @Column(name = "customer_name", length = 100)
    private String customerName;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<OrderItem> items;

    @NotNull
    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    // For compatibility with frontend
    public BigDecimal getTotalAmount() {
        return this.total;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.total = totalAmount;
    }

    @Column(name = "status", length = 20)
    private String status = "pending"; // pending, processing, shipped, delivered, cancelled

    // Shipping Information
    @Embedded
    private ShippingInfo shippingInfo;

    // Payment Information
    @Embedded
    private PaymentInfo paymentInfo;

    // Inner Classes
    @Entity
    @Table(name = "order_items")
    public static class OrderItem {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "order_id")
        private Order order;

        @Column(name = "book_id")
        private Long bookId;

        @Column(name = "title", length = 255)
        private String title;

        @Column(name = "author", length = 100)
        private String author;

        @Column(name = "price", precision = 10, scale = 2)
        private BigDecimal price;

        @Column(name = "quantity")
        private Integer quantity;

        @Column(name = "image", length = 500)
        private String image;

        // Constructors
        public OrderItem() {}

        public OrderItem(Long bookId, String title, String author, BigDecimal price, Integer quantity, String image) {
            this.bookId = bookId;
            this.title = title;
            this.author = author;
            this.price = price;
            this.quantity = quantity;
            this.image = image;
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Order getOrder() { return order; }
        public void setOrder(Order order) { this.order = order; }

        public Long getBookId() { return bookId; }
        public void setBookId(Long bookId) { this.bookId = bookId; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }

        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }

        public String getImage() { return image; }
        public void setImage(String image) { this.image = image; }
    }

    @Embeddable
    public static class ShippingInfo {
        @Column(name = "shipping_first_name", length = 50)
        private String firstName;

        @Column(name = "shipping_last_name", length = 50)
        private String lastName;

        @Column(name = "shipping_email", length = 100)
        private String email;

        @Column(name = "shipping_phone", length = 20)
        private String phone;

        @Column(name = "shipping_address", length = 255)
        private String address;

        @Column(name = "shipping_city", length = 50)
        private String city;

        @Column(name = "shipping_state", length = 50)
        private String state;

        @Column(name = "shipping_zip_code", length = 20)
        private String zipCode;

        @Column(name = "shipping_country", length = 50)
        private String country;

        // Constructors
        public ShippingInfo() {}

        // Getters and Setters
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }

        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        public String getState() { return state; }
        public void setState(String state) { this.state = state; }

        public String getZipCode() { return zipCode; }
        public void setZipCode(String zipCode) { this.zipCode = zipCode; }

        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
    }

    @Embeddable
    public static class PaymentInfo {
        @Column(name = "payment_card_number", length = 20)
        private String cardNumber; // This should be encrypted/tokenized in real app

        @Column(name = "payment_name_on_card", length = 100)
        private String nameOnCard;

        // Constructors
        public PaymentInfo() {}

        // Getters and Setters
        public String getCardNumber() { return cardNumber; }
        public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

        public String getNameOnCard() { return nameOnCard; }
        public void setNameOnCard(String nameOnCard) { this.nameOnCard = nameOnCard; }
    }

    // Main class Getters and Setters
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

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    // For compatibility with frontend
    public List<OrderItem> getOrderItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ShippingInfo getShippingInfo() {
        return shippingInfo;
    }

    public void setShippingInfo(ShippingInfo shippingInfo) {
        this.shippingInfo = shippingInfo;
    }

    public PaymentInfo getPaymentInfo() {
        return paymentInfo;
    }

    public void setPaymentInfo(PaymentInfo paymentInfo) {
        this.paymentInfo = paymentInfo;
    }
}