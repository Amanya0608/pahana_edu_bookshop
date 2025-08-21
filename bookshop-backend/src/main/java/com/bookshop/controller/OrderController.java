package com.bookshop.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bookshop.model.Book;
import com.bookshop.model.Order;
import com.bookshop.model.User;
import com.bookshop.payload.request.OrderRequest;
import com.bookshop.payload.response.MessageResponse;
import com.bookshop.payload.response.OrderResponse;
import com.bookshop.repository.BookRepository;
import com.bookshop.repository.OrderRepository;
import com.bookshop.repository.UserRepository;
import com.bookshop.security.services.UserPrincipal;

import jakarta.validation.Valid;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> createOrder(@Valid @RequestBody OrderRequest orderRequest, Authentication authentication) {
        logger.debug("Received order request: {}", orderRequest);
        try {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            logger.debug("Authenticated user: {}", userPrincipal.getEmail());

            User user = userRepository.findByEmail(userPrincipal.getEmail()).orElse(null);
            if (user == null) {
                logger.warn("User not found for email: {}", userPrincipal.getEmail());
                return ResponseEntity.badRequest().body(new MessageResponse("User not found"));
            }

            // Validate stock for all items before any database changes
            for (OrderRequest.OrderItem requestItem : orderRequest.getItems()) {
                Optional<Book> bookOpt = bookRepository.findById(requestItem.getBookId());
                if (bookOpt.isEmpty()) {
                    logger.warn("Book not found: ID {}", requestItem.getBookId());
                    return ResponseEntity.badRequest()
                            .body(new MessageResponse("Book not found: ID " + requestItem.getBookId()));
                }

                Book book = bookOpt.get();
                logger.debug("Checking stock for book: {} (ID: {}), Stock: {}, Requested: {}",
                        book.getTitle(), book.getId(), book.getStock(), requestItem.getQuantity());
                if (book.getStock() < requestItem.getQuantity()) {
                    logger.warn("Insufficient stock for book: {} (ID: {}), Stock: {}, Requested: {}",
                            book.getTitle(), book.getId(), book.getStock(), requestItem.getQuantity());
                    return ResponseEntity.badRequest()
                            .body(new MessageResponse("Insufficient stock for book: " + book.getTitle()));
                }
            }

            Order order = new Order();
            order.setUser(user);
            order.setUserEmail(user.getEmail());

            String orderNumber = "ORD-" + System.currentTimeMillis();
            order.setOrderNumber(orderNumber);

            String customerName = user.getName();
            order.setCustomerName(customerName);

            List<Order.OrderItem> orderItems = new ArrayList<>();
            BigDecimal subtotal = BigDecimal.ZERO;

            for (OrderRequest.OrderItem requestItem : orderRequest.getItems()) {
                Optional<Book> bookOpt = bookRepository.findById(requestItem.getBookId());
                Book book = bookOpt.get(); // Already validated

                Order.OrderItem orderItem = new Order.OrderItem(
                        book.getId(),
                        book.getTitle(),
                        book.getAuthor(),
                        book.getPrice(),
                        requestItem.getQuantity(),
                        book.getImage()
                );

                orderItem.setOrder(order);
                orderItems.add(orderItem);
                subtotal = subtotal.add(book.getPrice().multiply(BigDecimal.valueOf(requestItem.getQuantity())));

                book.setStock(book.getStock() - requestItem.getQuantity());
                book.setTotalSold(book.getTotalSold() + requestItem.getQuantity());
                bookRepository.save(book);
            }

            order.setItems(orderItems);

            // Calculate total with tax and shipping (aligned with frontend)
            BigDecimal tax = subtotal.multiply(new BigDecimal("0.08"));
            BigDecimal shipping = subtotal.compareTo(new BigDecimal("50")) > 0 ? BigDecimal.ZERO : new BigDecimal("9.99");
            BigDecimal total = subtotal.add(tax).add(shipping);
            order.setTotal(total);

            Order.ShippingInfo shippingInfo = new Order.ShippingInfo();
            shippingInfo.setFirstName(orderRequest.getShippingInfo().getFirstName());
            shippingInfo.setLastName(orderRequest.getShippingInfo().getLastName());
            shippingInfo.setEmail(orderRequest.getShippingInfo().getEmail());
            shippingInfo.setPhone(orderRequest.getShippingInfo().getPhone());
            shippingInfo.setAddress(orderRequest.getShippingInfo().getAddress());
            shippingInfo.setCity(orderRequest.getShippingInfo().getCity());
            shippingInfo.setState(orderRequest.getShippingInfo().getState());
            shippingInfo.setZipCode(orderRequest.getShippingInfo().getZipCode());
            shippingInfo.setCountry(orderRequest.getShippingInfo().getCountry());
            order.setShippingInfo(shippingInfo);

            Order.PaymentInfo paymentInfo = new Order.PaymentInfo();
            paymentInfo.setCardNumber("---" + orderRequest.getPaymentInfo().getCardNumber().substring(Math.max(0, orderRequest.getPaymentInfo().getCardNumber().length() - 4)));
            paymentInfo.setNameOnCard(orderRequest.getPaymentInfo().getNameOnCard());
            order.setPaymentInfo(paymentInfo);

            order.setStatus("processing");

            Order savedOrder = orderRepository.save(order);
            logger.info("Order created successfully: ID={}, OrderNumber={}", savedOrder.getId(), savedOrder.getOrderNumber());
            
            // Return the order response DTO
            OrderResponse orderResponse = new OrderResponse(savedOrder);
            return ResponseEntity.ok(orderResponse);

        } catch (Exception e) {
            logger.error("Error creating order", e);
            return ResponseEntity.badRequest().body(new MessageResponse("Error creating order: " + e.getMessage()));
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public ResponseEntity<List<OrderResponse>> getUserOrders(Authentication authentication) {
        try {
            System.out.println("DEBUG: Getting user orders");
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            User user = userRepository.findByEmail(userPrincipal.getEmail()).orElse(null);

            if (user == null) {
                logger.warn("User not found for email: {}", userPrincipal.getEmail());
                return ResponseEntity.badRequest().build();
            }

            // First, try to get total count to see if basic repository works
            long totalOrders = orderRepository.count();
            System.out.println("DEBUG: Total orders in database: " + totalOrders);

            // Use the custom query with join fetch to ensure order items are loaded
            List<Order> orders = orderRepository.findByUserWithItemsOrderByCreatedAtDesc(user);
            System.out.println("DEBUG: Found " + orders.size() + " orders for user: " + user.getEmail());
            logger.debug("Fetched {} orders for user: {}", orders.size(), user.getEmail());
            
            // Convert to response DTOs
            List<OrderResponse> orderResponses = orders.stream()
                    .map(OrderResponse::new)
                    .collect(Collectors.toList());
            
            System.out.println("DEBUG: Converted " + orderResponses.size() + " orders to response DTOs");
            if (!orderResponses.isEmpty()) {
                OrderResponse firstOrder = orderResponses.get(0);
                System.out.println("DEBUG: First order details:");
                System.out.println("  - ID: " + firstOrder.getId());
                System.out.println("  - Order Number: " + firstOrder.getOrderNumber());
                System.out.println("  - Items count: " + (firstOrder.getItems() != null ? firstOrder.getItems().size() : "null"));
                if (firstOrder.getItems() != null && !firstOrder.getItems().isEmpty()) {
                    System.out.println("  - First item: " + firstOrder.getItems().get(0).getTitle());
                }
            }
            
            return ResponseEntity.ok(orderResponses);
        } catch (Exception e) {
            System.err.println("DEBUG: Error getting user orders: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findByEmail(userPrincipal.getEmail()).orElse(null);

        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            logger.warn("Order not found: ID {}", id);
            return ResponseEntity.notFound().build();
        }

        Order order = orderOpt.get();

        if (!order.getUser().getId().equals(user.getId()) && !user.getRoles().contains(com.bookshop.model.Role.ROLE_ADMIN)) {
            logger.warn("Access denied for order ID {} by user {}", id, user.getEmail());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        logger.debug("Fetched order: ID {}", id);
        
        // Return the order response DTO
        OrderResponse orderResponse = new OrderResponse(order);
        return ResponseEntity.ok(orderResponse);
    }
}