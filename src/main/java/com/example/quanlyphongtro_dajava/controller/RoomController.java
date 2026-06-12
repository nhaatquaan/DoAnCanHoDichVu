package com.example.quanlyphongtro_dajava.controller;

import com.example.quanlyphongtro_dajava.entity.Room;
import com.example.quanlyphongtro_dajava.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class RoomController {

    @Autowired
    private RoomRepository roomRepository;

    // Lắng nghe đường dẫn có chứa ID (Ví dụ: /phong/1, /phong/2)
    @GetMapping("/phong/{id}")
    public String xemChiTietPhong(@PathVariable Long id, Model model) {

        // Tìm phòng trong Database theo ID
        // Nếu không tìm thấy (orElse), trả về null
        Room room = roomRepository.findById(id).orElse(null);

        // Nếu gõ ID bậy bạ không có thực, đá về trang chủ
        if (room == null) {
            return "redirect:/";
        }

        // Đóng gói dữ liệu phòng gửi sang giao diện
        model.addAttribute("room", room);

        return "chi-tiet-phong";
    }
}