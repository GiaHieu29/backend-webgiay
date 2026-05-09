package webapp.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import webapp.model.Product;
import webapp.model.User;
import webapp.model.User.Role;
import webapp.repository.ProductRepository;
import webapp.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public void run(String... args) throws Exception {
        
        // Tạo tài khoản admin mặc định
        if (userRepository.count() == 0) {
            User admin = new User(
                "admin",
                "giahieu",
                "admin@webgiay.com",
                "Administrator",
                Role.ADMIN
            );
            userRepository.save(admin);
            
            // Tạo thêm vài user mẫu
            User customer1 = new User(
                "customer1",
                "123456",
                "customer1@gmail.com",
                "Nguyễn Văn A",
                Role.CUSTOMER
            );
            customer1.setPhoneNumber("0901234567");
            customer1.setAddress("123 Đường Lê Lợi, Quận 1, TP.HCM");
            userRepository.save(customer1);
            
            User customer2 = new User(
                "customer2",
                "123456",
                "customer2@gmail.com",
                "Trần Thị B",
                Role.CUSTOMER
            );
            customer2.setPhoneNumber("0912345678");
            customer2.setAddress("456 Đường Nguyễn Huệ, Quận 1, TP.HCM");
            userRepository.save(customer2);
            
            System.out.println("✅ Đã tạo tài khoản admin: username=admin, password=giahieu");
            System.out.println("✅ Đã tạo 2 tài khoản customer mẫu");
        }
        
        // Chỉ thêm dữ liệu mẫu nếu database trống
        if (productRepository.count() == 0) {
            
            // Nike
            productRepository.save(new Product(
                "Nike Air Max 270",
                "Giày thể thao Nike Air Max 270 với đệm khí thoải mái",
                2500000.0,
                "/images/nike-air-max-270.jpg",
                "Nike",
                "Sneaker",
                50
            ));
            
            productRepository.save(new Product(
                "Nike Air Force 1",
                "Giày Nike Air Force 1 classic trắng",
                2200000.0,
                "/images/nike-air-force-1.jpg",
                "Nike",
                "Sneaker",
                40
            ));
            
            // Adidas
            productRepository.save(new Product(
                "Adidas Ultraboost 22",
                "Giày chạy bộ Adidas Ultraboost với công nghệ Boost",
                3200000.0,
                "/images/adidas-ultraboost.jpg",
                "Adidas",
                "Running",
                30
            ));
            
            productRepository.save(new Product(
                "Adidas Stan Smith",
                "Giày Adidas Stan Smith phong cách tối giản",
                1800000.0,
                "/images/adidas-stan-smith.jpg",
                "Adidas",
                "Sneaker",
                60
            ));
            
            // Puma
            productRepository.save(new Product(
                "Puma RS-X",
                "Giày Puma RS-X phong cách retro",
                1900000.0,
                "/images/puma-rsx.jpg",
                "Puma",
                "Sneaker",
                35
            ));
            
            // Converse
            productRepository.save(new Product(
                "Converse Chuck Taylor All Star",
                "Giày Converse Chuck Taylor classic cao cổ",
                1200000.0,
                "/images/converse-chuck-taylor.jpg",
                "Converse",
                "Casual",
                70
            ));
            
            // Vans
            productRepository.save(new Product(
                "Vans Old Skool",
                "Giày Vans Old Skool với sọc trắng đặc trưng",
                1500000.0,
                "/images/vans-old-skool.jpg",
                "Vans",
                "Casual",
                45
            ));
            
            // New Balance
            productRepository.save(new Product(
                "New Balance 574",
                "Giày New Balance 574 phong cách vintage",
                2100000.0,
                "/images/nb-574.jpg",
                "New Balance",
                "Sneaker",
                40
            ));
            
            System.out.println("✅ Đã khởi tạo 8 sản phẩm mẫu!");
        }
    }
}
