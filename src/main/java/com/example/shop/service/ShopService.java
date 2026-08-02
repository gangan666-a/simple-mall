package com.example.shop.service;

import com.example.shop.model.Order;
import com.example.shop.model.OrderItem;
import com.example.shop.model.OrderStatus;
import com.example.shop.model.Product;
import com.example.shop.repository.OrderRepository;
import com.example.shop.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ShopService {

    private static final DateTimeFormatter ORDER_NO_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public ShopService(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public List<Product> listProducts() {
        return productRepository.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
    }

    /**
     * 下单：校验库存 → 扣减库存 → 生成订单（含明细快照）。
     * 整个操作在一个事务内完成，任一环节失败则整体回滚。
     */
    @Transactional
    public Order createOrder(Long productId, int quantity,
                             String receiverName, String receiverPhone, String receiverAddress) {
        Product product = findProduct(productId);
        if (quantity <= 0) {
            throw new BusinessException("购买数量必须大于 0");
        }
        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足，当前库存仅 " + product.getStock() + " 件");
        }
        product.setStock(product.getStock() - quantity);

        BigDecimal unitPrice = product.getPrice();
        BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setReceiverName(receiverName);
        order.setReceiverPhone(receiverPhone);
        order.setReceiverAddress(receiverAddress);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedAt(LocalDateTime.now());

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setProductId(product.getId());
        item.setProductName(product.getName());
        item.setUnitPrice(unitPrice);
        item.setQuantity(quantity);
        item.setSubtotal(totalAmount);
        order.getItems().add(item);

        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order findOrderByOrderNo(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        order.getItems().size(); // 提前初始化懒加载集合
        return order;
    }

    @Transactional(readOnly = true)
    public List<Order> listOrders() {
        List<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc();
        orders.forEach(order -> order.getItems().size());
        return orders;
    }

    /**
     * 模拟支付：校验状态后将订单置为已支付。
     * 银行卡支付时可携带发卡银行与卡号（服务端只保存卡号尾号，不保存完整卡号）。
     */
    @Transactional
    public Order payOrder(String orderNo, String payMethod, String payBank, String payCardNo) {
        Order order = findOrderByOrderNo(orderNo);
        if (order.getStatus() == OrderStatus.PAID) {
            throw new BusinessException("订单已支付，请勿重复支付");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("订单已取消，无法支付");
        }
        order.setStatus(OrderStatus.PAID);
        order.setPayMethod(payMethod);
        if (payBank != null && !payBank.isBlank()) {
            order.setPayBank(payBank);
        }
        if (payCardNo != null) {
            String digits = payCardNo.replaceAll("\\D", "");
            if (digits.length() >= 4) {
                order.setPayCardTail(digits.substring(digits.length() - 4));
            }
        }
        order.setPaidAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    /**
     * 取消订单：仅待支付订单可取消，并回补库存。
     */
    @Transactional
    public Order cancelOrder(String orderNo) {
        Order order = findOrderByOrderNo(orderNo);
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new BusinessException(order.getStatus() == OrderStatus.PAID ? "订单已支付，无法取消" : "订单已取消");
        }
        for (OrderItem item : order.getItems()) {
            productRepository.findById(item.getProductId())
                    .ifPresent(product -> product.setStock(product.getStock() + item.getQuantity()));
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    private String generateOrderNo() {
        return "SO" + LocalDateTime.now().format(ORDER_NO_TIME)
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}
