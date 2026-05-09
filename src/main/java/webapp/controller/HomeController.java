package webapp.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import webapp.service.ProductService;

// 1. ĐÃ THÊM: Bùa chống lỗi CORS cho Next.js
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
// 2. ĐÃ SỬA: Đổi thành RestController để trả về JSON
@RestController
// 3. ĐÃ SỬA: Gộp vào chuẩn đường dẫn API
@RequestMapping("/api/v1/home")
public class HomeController {
    
    @Autowired
    private ProductService productService;

    // API lấy dữ liệu trang chủ (nếu Next.js cần gọi)
    @GetMapping("/")
    public ResponseEntity<?> index() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Chào mừng đến với API của Hieu Store");
        
        // Trả về danh sách sản phẩm để Next.js hứng
        response.put("products", productService.getAllProducts());
        
        return ResponseEntity.ok(response);
    }
    
    // ========================================================
    // LƯU Ý CHO SẾP: 
    // Các trang dưới đây (About, Contact...) sếp sẽ tự tạo file UI bên Next.js
    // Java chỉ trả về chuỗi JSON thông báo nội dung cơ bản thôi nhé!
    // ========================================================
    
    @GetMapping("/about")
    public ResponseEntity<?> about() {
        Map<String, String> response = new HashMap<>();
        response.put("title", "Về chúng tôi");
        response.put("content", "Hieu Store - Nơi cung cấp giày Sneaker đỉnh nhất hệ mặt trời!");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/contact")
    public ResponseEntity<?> contact() {
        Map<String, String> response = new HashMap<>();
        response.put("hotline", "1900-HIEU");
        response.put("email", "support@hieustore.com");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/chinh-sach-doi-tra")
    public ResponseEntity<?> returnPolicy() {
        Map<String, String> response = new HashMap<>();
        response.put("title", "Chính sách đổi trả");
        response.put("content", "Đổi trả miễn phí trong 7 ngày nếu lỗi do nhà sản xuất.");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/huong-dan-mua-hang")
    public ResponseEntity<?> shoppingGuide() {
        Map<String, String> response = new HashMap<>();
        response.put("title", "Hướng dẫn mua hàng");
        response.put("content", "Bước 1: Chọn giày. Bước 2: Thêm vào giỏ. Bước 3: Chốt đơn!");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/phuong-thuc-thanh-toan")
    public ResponseEntity<?> paymentMethods() {
        Map<String, String> response = new HashMap<>();
        response.put("methods", "Thanh toán khi nhận hàng (COD), Chuyển khoản ngân hàng.");
        return ResponseEntity.ok(response);
    }
}