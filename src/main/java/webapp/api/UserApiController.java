package webapp.api;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import webapp.model.User;
import webapp.repository.UserRepository;

@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserApiController {

    @Autowired
    private UserRepository userRepository;

    // 1. API nhả danh sách User ra cho Next.js
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // 2. API để Khóa / Mở khóa tài khoản
    @PutMapping("/{id}/toggle-status")
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy User"));
        
        // Đảo ngược trạng thái (Đang khóa -> Mở, Đang mở -> Khóa)
        user.setEnabled(!user.getEnabled()); 
        userRepository.save(user);
        
        return ResponseEntity.ok().body("Cập nhật trạng thái thành công");
    }
}