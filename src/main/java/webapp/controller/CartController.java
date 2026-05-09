package webapp.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import webapp.model.Order;
import webapp.model.OrderItem;
import webapp.model.Product;
import webapp.service.OrderService;
import webapp.service.ProductService;

// 1. ĐÃ THÊM: Bùa chống lỗi mạng cho Next.js
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
// 2. ĐÃ SỬA: Đổi thành RestController để nói chuyện bằng JSON
@RestController
// 3. ĐÃ SỬA: Chuẩn hóa đường dẫn API
@RequestMapping("/api/v1/cart")
public class CartController {

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    // API CHỐT ĐƠN: Nhận 1 cục JSON từ Next.js gửi sang
    @PostMapping("/checkout")
    public ResponseEntity<?> processCheckout(@RequestBody Map<String, Object> payload, HttpSession session) {

        try {
            // 1. Lấy thông tin khách hàng từ JSON
            String customerName = (String) payload.get("customerName");
            String customerEmail = (String) payload.getOrDefault("customerEmail", "khach@hieustore.com");
            String customerPhone = (String) payload.get("customerPhone");
            String shippingAddress = (String) payload.get("shippingAddress");
            String paymentMethod = (String) payload.getOrDefault("paymentMethod", "COD");

            // 2. Tạo hóa đơn trống
            Order order = new Order(customerName, customerEmail, customerPhone, shippingAddress);

            // Gắn mã User nếu sếp đang đăng nhập
            Long userId = (Long) session.getAttribute("userId");
            if (userId != null) {
                order.setUserId(userId);
            }

            // 3. Khui thùng hàng từ Next.js gửi lên (Lấy từ localStorage)
            List<Map<String, Object>> cartItems = (List<Map<String, Object>>) payload.get("cartItems");
            
            if (cartItems == null || cartItems.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Giỏ hàng trống trơn sếp ơi!");
                return ResponseEntity.badRequest().body(error);
            }

            // 4. Soi từng đôi giày, tra giá trị thực trong DB và nhét vào hóa đơn
            for (Map<String, Object> itemReq : cartItems) {
                // Ép kiểu an toàn (đề phòng JSON gửi số dưới dạng String)
                Long productId = Long.valueOf(itemReq.get("id").toString());
                Integer quantity = Integer.valueOf(itemReq.get("quantity").toString());

                Optional<Product> productOpt = productService.getProductById(productId);
                if (productOpt.isPresent()) {
                    Product product = productOpt.get();
                    OrderItem item = new OrderItem(product, quantity, product.getPrice());
                    order.addOrderItem(item);
                }
            }

            // 5. Cất hóa đơn vào két sắt SQL Server
            Order savedOrder = orderService.saveOrder(order);

            // 6. Cầm bộ đàm báo lại cho Next.js biết là "Thành công rồi, bắn pháo hoa đi!"
            Map<String, Object> response = new HashMap<>();
            response.put("message", "🎉 Đặt hàng thành công!");
            response.put("orderId", savedOrder.getId());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("message", "Lỗi rớt mạng hoặc dữ liệu sai: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}