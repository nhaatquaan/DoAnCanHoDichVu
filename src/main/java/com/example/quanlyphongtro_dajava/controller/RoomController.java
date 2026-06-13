package com.example.quanlyphongtro_dajava.controller;

import com.example.quanlyphongtro_dajava.entity.Room;
import com.example.quanlyphongtro_dajava.entity.User;
import com.example.quanlyphongtro_dajava.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.example.quanlyphongtro_dajava.repository.UserRepository;
import java.security.Principal;

@Controller
public class RoomController {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private UserRepository userRepository;

    // Lắng nghe đường dẫn có chứa ID (Ví dụ: /phong/1, /phong/2)
    @GetMapping("/phong/{id}")
    public String xemChiTietPhong(@PathVariable Long id, Model model, Principal principal) {

        Room room = roomRepository.findById(id).orElse(null);

        if (room == null) {
            return "redirect:/";
        }

        model.addAttribute("room", room);

        // NẾU KHÁCH ĐÃ ĐĂNG NHẬP (principal != null)
        if (principal != null) {
            // Lấy username của người đang đăng nhập
            String currentUsername = principal.getName();

            // Tìm thông tin đầy đủ của User từ Database
            User currentUser = userRepository.findByUsername(currentUsername);

            // Gửi dữ liệu user này sang giao diện
            model.addAttribute("currentUser", currentUser);
        }

        return "chi-tiet-phong";
    }
}