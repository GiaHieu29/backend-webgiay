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
import webapp.model.Product;
import webapp.service.ProductService;

@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    
    @Autowired
    private ProductService productService;

    @GetMapping
    public ResponseEntity<List<Product>> listProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String search) {
        
        List<Product> products;

        if (search != null && !search.isEmpty()) {
            products = productService.searchProducts(search);
        } else if (category != null && !category.isEmpty()) {
            products = productService.getProductsByCategory(category);
        } else if (brand != null && !brand.isEmpty()) {
            products = productService.getProductsByBrand(brand);
        } else {
            products = productService.getAllProducts();
        }
        
        return ResponseEntity.ok(products);
    }

    // API: XEM CHI TIẾT 1 SẢN PHẨM
    @GetMapping("/{id}")
    public ResponseEntity<?> productDetail(@PathVariable Long id) {
        Optional<Product> product = productService.getProductById(id);
        if (product.isPresent()) {
            return ResponseEntity.ok(product.get());
        }
        
        Map<String, String> error = new HashMap<>();
        error.put("message", "Không tìm thấy đôi giày này!");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    // ==========================================
    // PHẦN QUẢN TRỊ VIÊN (ADMIN)
    // ==========================================

    // ĐÃ SỬA: Bỏ "/admin/save", chỉ để @PostMapping để Next.js gọi trúng đích
    @PostMapping
    public ResponseEntity<?> saveProduct(@RequestBody Product product, HttpSession session) {
        // TẠM ẨN: Check quyền Admin (Để test tính năng lưu qua Next.js trước)
        /*
        String role = (String) session.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Cảnh báo: Chỉ Admin mới có quyền thêm/sửa giày!");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
        */
        
        // Java nhận cục JSON từ Next.js và lưu thẳng vào SQL
        productService.saveProduct(product);
        
        Map<String, String> success = new HashMap<>();
        success.put("message", "Đã lưu sản phẩm thành công vào kho!");
        return ResponseEntity.ok(success);
    }
    
    // API: XÓA SẢN PHẨM
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id, HttpSession session) {
        // TẠM ẨN: Check quyền Admin (Để Next.js không bị chặn khi bấm xóa)
        /*
        String role = (String) session.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Cảnh báo: Chỉ Admin mới có quyền xóa giày!");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
        */
        
        productService.deleteProduct(id);
        
        Map<String, String> success = new HashMap<>();
        success.put("message", "Đã xóa đôi giày này khỏi hệ thống!");
        return ResponseEntity.ok(success);
    }
}