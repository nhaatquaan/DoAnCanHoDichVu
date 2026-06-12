package com.example.quanlyphongtro_dajava.controller;

import com.example.quanlyphongtro_dajava.entity.Role;
import com.example.quanlyphongtro_dajava.entity.User;
import com.example.quanlyphongtro_dajava.repository.ContractRepository;
import com.example.quanlyphongtro_dajava.repository.RoleRepository;
import com.example.quanlyphongtro_dajava.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/khach-thue")
public class TenantController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ContractRepository contractRepository;

    // 1. Hiển thị danh sách toàn bộ Khách thuê (Tenant)
    @GetMapping
    public String danhSachKhachThue(Model model) {
        // Lấy Role khách thuê (Id = 2)
        Role tenantRole = roleRepository.findById(2).orElse(null);
        List<User> danhSachKhach = userRepository.findByRole(tenantRole);

        model.addAttribute("danhSachKhachThue", danhSachKhach);
        return "admin/quan-ly-khach-thue";
    }

    // 2. Xem lịch sử thuê phòng chi tiết của 1 khách hàng
    @GetMapping("/lich-su/{id}")
    public String xemLichSuThue(@PathVariable Long id, Model model) {
        User khachHang = userRepository.findById(id).orElse(null);
        if (khachHang == null) {
            return "redirect:/admin/khach-thue";
        }

        model.addAttribute("khachHang", khachHang);
        // Lấy toàn bộ danh sách hợp đồng mà người này từng ký
        model.addAttribute("danhSachHopDong", contractRepository.findByTenant(khachHang));

        return "admin/lich-su-thue";
    }
}