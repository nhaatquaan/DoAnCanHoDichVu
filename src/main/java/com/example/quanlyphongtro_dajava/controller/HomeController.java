package com.example.quanlyphongtro_dajava.controller;

import com.example.quanlyphongtro_dajava.entity.Room;
import com.example.quanlyphongtro_dajava.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private RoomRepository roomRepository;

    @GetMapping("/")
    public String trangChu(Model model) {
        // Lấy danh sách các phòng có trạng thái là Trống (AVAILABLE)
        List<Room> phongTrong = roomRepository.findByStatus("AVAILABLE");

        // Đưa danh sách này vào Model để gửi sang Thymeleaf
        model.addAttribute("danhSachPhongGoiY", phongTrong);

        return "index";
    }
}