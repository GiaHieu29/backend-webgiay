package webapp.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import webapp.model.Order;
import webapp.model.Order.OrderStatus;
import webapp.model.OrderItem;
import webapp.model.Product;
import webapp.repository.OrderRepository;
import webapp.repository.ProductRepository;

@Service
@Transactional
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }
    
    public List<Order> getOrdersByCustomerEmail(String email) {
        return orderRepository.findByCustomerEmail(email);
    }
    
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }
    
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
    
    // ĐÃ SỬA: Đổi tên thành saveOrder cho khớp Controller
    // ĐÃ THÊM: Bọc Null check để chống sập Server khi Frontend chưa gửi OrderItems
    public Order saveOrder(Order order) {
        // Nếu Frontend có gửi kèm chi tiết giỏ hàng (orderItems)
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            double totalAmount = 0;
            for (OrderItem item : order.getOrderItems()) {
                totalAmount += item.getSubtotal();
                
                // Giảm số lượng tồn kho
                Product product = item.getProduct();
                if (product != null) {
                    product.setStock(product.getStock() - item.getQuantity());
                    productRepository.save(product);
                }
            }
            order.setTotalAmount(totalAmount);
        } 
        // Nếu Frontend chỉ gửi tổng tiền (totalAmount) như anh em đang Test
        else {
            if (order.getTotalAmount() == null) {
                order.setTotalAmount(0.0);
            }
        }
        
        return orderRepository.save(order);
    }
    
    public Order updateOrderStatus(Long orderId, OrderStatus status) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(status);
            return orderRepository.save(order);
        }
        return null;
    }
    
    public void cancelOrder(Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            
            // Hoàn lại số lượng tồn kho (Chỉ hoàn nếu có danh sách item)
            if (order.getOrderItems() != null) {
                for (OrderItem item : order.getOrderItems()) {
                    Product product = item.getProduct();
                    if (product != null) {
                        product.setStock(product.getStock() + item.getQuantity());
                        productRepository.save(product);
                    }
                }
            }
            
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
        }
    }
    
    public void deleteOrder(Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            
            // Nếu đơn hàng chưa giao, hoàn lại số lượng tồn kho (Chỉ hoàn nếu có danh sách item)
            if (order.getStatus() != OrderStatus.DELIVERED && order.getStatus() != OrderStatus.CANCELLED) {
                if (order.getOrderItems() != null) {
                    for (OrderItem item : order.getOrderItems()) {
                        Product product = item.getProduct();
                        if (product != null) {
                            product.setStock(product.getStock() + item.getQuantity());
                            productRepository.save(product);
                        }
                    }
                }
            }
            
            // Xóa đơn hàng (cascade sẽ tự động xóa order items)
            orderRepository.deleteById(orderId);
        }
    }
}