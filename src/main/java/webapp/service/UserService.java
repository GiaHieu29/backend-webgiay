package webapp.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import webapp.model.User;
import webapp.model.User.Role;
import webapp.repository.UserRepository;

@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public List<User> getUsersByRole(Role role) {
        return userRepository.findByRole(role);
    }
    
    public User saveUser(User user) {
        return userRepository.save(user);
    }
    
    public User registerUser(String username, String password, String email, String fullName) {
        User user = new User(username, password, email, fullName, Role.CUSTOMER);
        user.setEnabled(true); 
        return userRepository.save(user);
    }
    
    public User createAdmin(String username, String password, String email, String fullName) {
        User admin = new User(username, password, email, fullName, Role.ADMIN);
        admin.setEnabled(true); 
        return userRepository.save(admin);
    }
    
    public boolean authenticate(String username, String password) {
        // --- BẮT ĐẦU GẮN CAMERA THEO DÕI ---
        System.out.println("=== KIỂM TRA ĐĂNG NHẬP ===");
        System.out.println("1. Next.js gửi Username: [" + username + "]");
        System.out.println("2. Next.js gửi Password: [" + password + "]");

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            System.out.println("3. DB PostgreSQL có Password: [" + user.getPassword() + "]");
            
            boolean isEnabled = (user.getEnabled() != null) ? user.getEnabled() : true; 
            if (!isEnabled) {
                System.out.println("=> KẾT QUẢ: TÀI KHOẢN BỊ KHÓA!");
                return false; 
            }

            // SỬA LỖI: Dùng .trim() để triệt tiêu các khoảng trắng thừa gây sai mật khẩu oan uổng
            if (password != null && user.getPassword() != null && 
                password.trim().equals(user.getPassword().trim())) {
                
                System.out.println("=> KẾT QUẢ: MẬT KHẨU KHỚP 100%! CHO VÀO!");
                user.setLastLogin(LocalDateTime.now());
                userRepository.save(user);
                return true;
            } else {
                System.out.println("=> KẾT QUẢ: SAI MẬT KHẨU! (Kiểm tra lại log ở bước 2 và bước 3 xem có khác nhau không)");
            }
        } else {
            System.out.println("=> KẾT QUẢ: KHÔNG TÌM THẤY USERNAME TRONG DATABASE!");
        }
        System.out.println("=========================");
        return false;
    }
    
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
    
    public boolean isUsernameExists(String username) {
        return userRepository.existsByUsername(username);
    }
    
    public boolean isEmailExists(String email) {
        return userRepository.existsByEmail(email);
    }
    
    public void toggleUserStatus(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            boolean currentStatus = (user.getEnabled() != null) ? user.getEnabled() : false;
            user.setEnabled(!currentStatus);
            userRepository.save(user);
        }
    }
    
    public void updateUserRole(Long id, Role role) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setRole(role);
            userRepository.save(user);
        }
    }
}