package webapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import webapp.model.User;
import webapp.model.User.Role;
import webapp.service.OrderService;
import webapp.service.ProductService;
import webapp.service.UserService;

@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private OrderService orderService;
    
    // Kiểm tra quyền admin
    private boolean isAdmin(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return "ADMIN".equals(role);
    }
    
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        // Thống kê
        model.addAttribute("totalProducts", productService.getAllProducts().size());
        model.addAttribute("totalOrders", orderService.getAllOrders().size());
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("totalCustomers", userService.getUsersByRole(Role.CUSTOMER).size());
        
        // Thống kê đơn hàng theo trạng thái
        model.addAttribute("pendingOrders", orderService.getOrdersByStatus(webapp.model.Order.OrderStatus.PENDING).size());
        model.addAttribute("shippingOrders", orderService.getOrdersByStatus(webapp.model.Order.OrderStatus.SHIPPING).size());
        model.addAttribute("deliveredOrders", orderService.getOrdersByStatus(webapp.model.Order.OrderStatus.DELIVERED).size());
        
        // Tính tổng doanh thu
        double totalRevenue = orderService.getAllOrders().stream()
            .filter(o -> o.getStatus() == webapp.model.Order.OrderStatus.DELIVERED)
            .mapToDouble(webapp.model.Order::getTotalAmount)
            .sum();
        model.addAttribute("totalRevenue", totalRevenue);
        
        // Thông tin user
        model.addAttribute("username", session.getAttribute("username"));
        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("activePage", "dashboard");
        
        return "admin/dashboard-new";
    }
    
    @GetMapping("/users")
    public String listUsers(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        model.addAttribute("users", userService.getAllUsers());
        return "admin/user-list";
    }
    
    @GetMapping("/users/new")
    public String showCreateUserForm(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", new User());
        return "admin/user-form";
    }
    
    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute User user, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        userService.saveUser(user);
        return "redirect:/admin/users";
    }
    
    @GetMapping("/users/edit/{id}")
    public String showEditUserForm(@PathVariable Long id, HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        userService.getUserById(id).ifPresent(user -> model.addAttribute("user", user));
        return "admin/user-form";
    }
    
    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }
    
    @PostMapping("/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        userService.toggleUserStatus(id);
        return "redirect:/admin/users";
    }
    
    @PostMapping("/users/{id}/change-role")
    public String changeUserRole(@PathVariable Long id, 
                                @RequestParam Role role,
                                HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        userService.updateUserRole(id, role);
        return "redirect:/admin/users";
    }
    
    @GetMapping("/products")
    public String listProducts(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        model.addAttribute("products", productService.getAllProducts());
        return "admin/product-list";
    }
    
    @GetMapping("/orders")
    public String listOrders(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        model.addAttribute("orders", orderService.getAllOrders());
        return "admin/order-list";
    }
}