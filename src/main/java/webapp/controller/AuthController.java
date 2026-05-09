package webapp.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import webapp.model.User;
import webapp.repository.UserRepository;

@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
@RestController 
@RequestMapping("/api/v1/auth") 
public class AuthController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    // API ĐĂNG NHẬP
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload, HttpSession session) {
        String identifier = payload.get("username"); 
        if (identifier == null || identifier.trim().isEmpty()) {
            identifier = payload.get("email");
        }
        String password = payload.get("password");
        
        Optional<User> userOpt = userRepository.findByUsername(identifier);
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmail(identifier);
        }
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String dbPassword = user.getPassword();
            
            if (dbPassword != null) {
                if (password.equals(dbPassword) || passwordEncoder.matches(password, dbPassword)) {
                    
                    session.setAttribute("loggedInUser", user);
                    session.setAttribute("userId", user.getId());
                    session.setAttribute("username", user.getUsername());
                    session.setAttribute("role", user.getRole().name());
                    
                    // ĐÃ SỬA: Đưa "role" ra ngoài cùng để Next.js đọc được quyền Admin
                    Map<String, Object> response = new HashMap<>();
                    response.put("token", "hieu_store_real_token_" + user.getId());
                    response.put("username", user.getUsername());
                    response.put("role", user.getRole().name());
                    
                    return ResponseEntity.ok(response);
                }
            }
        }
        
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("message", "Tên đăng nhập hoặc mật khẩu không đúng!");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }
    
    // API ĐĂNG KÝ
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");
        String fullName = payload.get("fullName");
        
        String email = payload.getOrDefault("email", username + "@hieustore.com");
        
        if (userRepository.existsByUsername(username)) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Tên đăng nhập đã tồn tại sếp ơi!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password)); 
        user.setEmail(email);
        user.setFullName(fullName != null ? fullName : username);
        user.setRole(User.Role.CUSTOMER); 
        user.setEnabled(true);
        
        userRepository.save(user);
        
        Map<String, String> success = new HashMap<>();
        success.put("message", "Đăng ký thành công!");
        return ResponseEntity.ok(success);
    }
    
    // API ĐĂNG XUẤT
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        Map<String, String> success = new HashMap<>();
        success.put("message", "Đã đăng xuất");
        return ResponseEntity.ok(success);
    }
}