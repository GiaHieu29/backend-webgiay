package webapp.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import webapp.model.Order;
import webapp.model.Order.OrderStatus;
import webapp.service.OrderService;

// 1. ĐÃ THÊM: Bùa mở cổng cho Next.js gọi vào
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
// 2. ĐÃ SỬA: Biến thành RestController để trả về JSON
@RestController
// 3. ĐÃ SỬA: Chuẩn hóa đường dẫn API cho đơn hàng
@RequestMapping("/api/v1/orders")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    // ==========================================
    // PHẦN 1: QUẢN TRỊ VIÊN (ADMIN) & TẠO ĐƠN
    // ==========================================

    // ĐÃ THÊM: API TẠO ĐƠN HÀNG MỚI (Đã gắn máy phát hiện lỗi chi tiết)
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Order order, HttpSession session) {
        try {
            // Nhận cục JSON từ Next.js và lưu thẳng vào SQL Server
            Order savedOrder = orderService.saveOrder(order); 
            
            Map<String, Object> success = new HashMap<>();
            success.put("message", "Đã chốt đơn thành công!");
            success.put("order", savedOrder);
            return ResponseEntity.ok(success);
        } catch (Exception e) {
            // 1. In toàn bộ nguyên nhân sâu xa ra màn hình Console (đen) của Spring Boot
            e.printStackTrace(); 
            
            // 2. Gửi luôn chi tiết lỗi đó sang cho Next.js hiển thị trên F12
            Map<String, String> error = new HashMap<>();
            error.put("message", "Lỗi SQL Server: " + e.getMessage()); 
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Lấy tất cả đơn hàng 
    @GetMapping
    public ResponseEntity<List<Order>> listOrders(HttpSession session) {
        return ResponseEntity.ok(orderService.getAllOrders());
    }
    
    // Xem chi tiết một đơn hàng bất kỳ
    @GetMapping("/{id}")
    public ResponseEntity<?> orderDetail(@PathVariable Long id) {
        Optional<Order> order = orderService.getOrderById(id);
        if (order.isPresent()) {
            return ResponseEntity.ok(order.get());
        }
        Map<String, String> error = new HashMap<>();
        error.put("message", "Không tìm thấy đơn hàng này sếp ơi!");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    // Cập nhật trạng thái đơn hàng (Duyệt đơn, Đang giao...)
    @PostMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        try {
            orderService.updateOrderStatus(id, status);
            Map<String, String> success = new HashMap<>();
            success.put("message", "Đã cập nhật trạng thái đơn hàng thành: " + status);
            return ResponseEntity.ok(success);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Trạng thái không hợp lệ!");
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // Hủy đơn hàng
    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id) {
        orderService.cancelOrder(id);
        Map<String, String> success = new HashMap<>();
        success.put("message", "Đã hủy đơn hàng thành công.");
        return ResponseEntity.ok(success);
    }
    
    // Tìm đơn hàng theo email khách hàng
    @GetMapping("/customer")
    public ResponseEntity<?> customerOrders(@RequestParam String email) {
        return ResponseEntity.ok(orderService.getOrdersByCustomerEmail(email));
    }
    
    // Xóa đơn hàng (Chỉ Admin)
    @DeleteMapping("/admin/delete/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long id, HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Chỉ Admin mới có quyền xóa đơn!");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
        
        orderService.deleteOrder(id);
        Map<String, String> success = new HashMap<>();
        success.put("message", "Đã xóa đơn hàng khỏi hệ thống.");
        return ResponseEntity.ok(success);
    }

    // ==========================================
    // PHẦN 2: NGƯỜI DÙNG (USER) - Gộp từ OrderHistoryController
    // ==========================================
    
    // Lịch sử mua hàng của user đang đăng nhập
    @GetMapping("/order-history")
    public ResponseEntity<?> orderHistory(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Vui lòng đăng nhập để xem lịch sử!");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        
        List<Order> userOrders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(userOrders);
    }
    
    // Xem chi tiết đơn hàng (Chỉ được xem đơn của chính mình)
    @GetMapping("/my-order/{id}")
    public ResponseEntity<?> myOrderDetail(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Vui lòng đăng nhập!");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        
        Optional<Order> orderOpt = orderService.getOrderById(id);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            
            // Kiểm tra bảo mật: Đơn hàng này có đúng là của user đang đăng nhập không?
            if (order.getUserId() != null && order.getUserId().equals(userId)) {
                return ResponseEntity.ok(order);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Bạn không có quyền xem đơn hàng của người khác!");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
        }
        
        Map<String, String> notFound = new HashMap<>();
        notFound.put("message", "Không tìm thấy đơn hàng!");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
    }
}