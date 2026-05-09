package webapp.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import webapp.model.Product;
import webapp.repository.ProductRepository;

@Service
@Transactional
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }
    
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }
    
    public List<Product> getProductsByBrand(String brand) {
        return productRepository.findByBrand(brand);
    }
    
    public List<Product> searchProducts(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }
    
    public List<Product> getProductsByPriceRange(Double minPrice, Double maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }
    
    public List<Product> getAvailableProducts() {
        return productRepository.findByStockGreaterThan(0);
    }
    
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }
    
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
    
    public boolean isProductAvailable(Long id, Integer quantity) {
        Optional<Product> product = productRepository.findById(id);
        return product.isPresent() && product.get().getStock() >= quantity;
    }

    // ĐÃ FIX LỖI Ở ĐÂY: Xóa hàm trùng lặp và viết logic cập nhật thực tế
    public Product updateProduct(Long id, Product productDetails) {
        // 1. Tìm đôi giày hiện tại trong DB
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        // 2. Ghi đè thông tin mới vào (Lưu ý: Nếu tên hàm set/get trong Product.java của bạn khác thì nhớ sửa lại cho khớp)
        existingProduct.setName(productDetails.getName());
        existingProduct.setPrice(productDetails.getPrice());
        existingProduct.setCategory(productDetails.getCategory());
        existingProduct.setBrand(productDetails.getBrand());
        existingProduct.setStock(productDetails.getStock());
        
        // Nếu file Product.java của bạn có trường ảnh thì bỏ dấu // ở dòng dưới đi:
        // existingProduct.setImage_url(productDetails.getImage_url()); 

        // 3. Lưu lại vào DB
        return productRepository.save(existingProduct);
    }
}