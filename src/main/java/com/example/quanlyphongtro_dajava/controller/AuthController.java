package com.example.quanlyphongtro_dajava.controller;

import com.example.quanlyphongtro_dajava.entity.Role;
import com.example.quanlyphongtro_dajava.entity.User;
import com.example.quanlyphongtro_dajava.repository.RoleRepository;
import com.example.quanlyphongtro_dajava.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // THÊM HÀM NÀY: Mở trang đăng nhập để Spring Security gọi tới
    @GetMapping("/login")
    public String trangDangNhap() {
        return "login"; // Trả về file login.html
    }

    // 1. Mở trang đăng ký
    @GetMapping("/dang-ky")
    public String trangDangKy() {
        return "dang-ky";
    }

    // 2. Xử lý khi khách bấm nút Đăng ký
    @PostMapping("/dang-ky")
    public String xuLyDangKy(
            @RequestParam("fullName") String fullName,
            @RequestParam("username") String username,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("password") String password,
            Model model) {

        // Kiểm tra xem username hoặc email đã bị người khác xài chưa
        if (userRepository.findByUsername(username) != null) {
            model.addAttribute("error", "Tên đăng nhập đã tồn tại!");
            return "dang-ky";
        }
        if (userRepository.findByEmail(email) != null) {
            model.addAttribute("error", "Email này đã được sử dụng!");
            return "dang-ky";
        }

        // Tạo tài khoản mới
        User newUser = new User();
        newUser.setFullName(fullName);
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPhone(phone);
        newUser.setPassword(passwordEncoder.encode(password));
        // Tìm quyền ROLE_TENANT trong DB và gán cho User này
        Role roleTenant = roleRepository.findByName("ROLE_TENANT");
        if (roleTenant != null) {
            newUser.setRole(roleTenant);
        }

        // Lưu xuống DB
        userRepository.save(newUser);

        // SỬA LẠI CHỖ NÀY: Chuyển hướng về /login kèm tham số registered
        return "redirect:/login?registered=true";
    }
}