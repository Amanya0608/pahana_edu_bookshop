package com.bookshop.payload.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.bookshop.model.Order;
import com.fasterxml.jackson.annotation.JsonFormat;

public class OrderResponse {
    private Long id;
    private String orderNumber;
    private String customerName;
    private String userEmail;
    private BigDecimal total;
    private String status;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    private List<OrderItemResponse> items;
    private ShippingInfoResponse shippingInfo;
    private PaymentInfoResponse paymentInfo;

    // Constructors
    public OrderResponse() {}

    public OrderResponse(Order order) {
        this.id = order.getId();
        this.orderNumber = order.getOrderNumber();
        this.customerName = order.getCustomerName();
        this.userEmail = order.getUserEmail();
        this.total = order.getTotal();
        this.status = order.getStatus();
        this.createdAt = order.getCreatedAt();
        this.updatedAt = order.getUpdatedAt();
        
        // Convert order items
        if (order.getItems() != null) {
            this.items = order.getItems().stream()
                    .map(OrderItemResponse::new)
                    .collect(Collectors.toList());
        }
        
        // Convert shipping info
        if (order.getShippingInfo() != null) {
            this.shippingInfo = new ShippingInfoResponse(order.getShippingInfo());
        }
        
        // Convert payment info
        if (order.getPaymentInfo() != null) {
            this.paymentInfo = new PaymentInfoResponse(order.getPaymentInfo());
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<OrderItemResponse> getItems() { return items; }
    public void setItems(List<OrderItemResponse> items) { this.items = items; }

    public ShippingInfoResponse getShippingInfo() { return shippingInfo; }
    public void setShippingInfo(ShippingInfoResponse shippingInfo) { this.shippingInfo = shippingInfo; }

    public PaymentInfoResponse getPaymentInfo() { return paymentInfo; }
    public void setPaymentInfo(PaymentInfoResponse paymentInfo) { this.paymentInfo = paymentInfo; }

    // Inner Classes
    public static class OrderItemResponse {
        private Long id;
        private Long bookId;
        private String title;
        private String author;
        private BigDecimal price;
        private Integer quantity;
        private String image;

        public OrderItemResponse() {}

        public OrderItemResponse(Order.OrderItem item) {
            this.id = item.getId();
            this.bookId = item.getBookId();
            this.title = item.getTitle();
            this.author = item.getAuthor();
            this.price = item.getPrice();
            this.quantity = item.getQuantity();
            this.image = item.getImage();
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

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

    public static class ShippingInfoResponse {
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String address;
        private String city;
        private String state;
        private String zipCode;
        private String country;

        public ShippingInfoResponse() {}

        public ShippingInfoResponse(Order.ShippingInfo shippingInfo) {
            this.firstName = shippingInfo.getFirstName();
            this.lastName = shippingInfo.getLastName();
            this.email = shippingInfo.getEmail();
            this.phone = shippingInfo.getPhone();
            this.address = shippingInfo.getAddress();
            this.city = shippingInfo.getCity();
            this.state = shippingInfo.getState();
            this.zipCode = shippingInfo.getZipCode();
            this.country = shippingInfo.getCountry();
        }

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

    public static class PaymentInfoResponse {
        private String cardNumber;
        private String nameOnCard;

        public PaymentInfoResponse() {}

        public PaymentInfoResponse(Order.PaymentInfo paymentInfo) {
            this.cardNumber = paymentInfo.getCardNumber();
            this.nameOnCard = paymentInfo.getNameOnCard();
        }

        // Getters and Setters
        public String getCardNumber() { return cardNumber; }
        public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

        public String getNameOnCard() { return nameOnCard; }
        public void setNameOnCard(String nameOnCard) { this.nameOnCard = nameOnCard; }
    }
}
