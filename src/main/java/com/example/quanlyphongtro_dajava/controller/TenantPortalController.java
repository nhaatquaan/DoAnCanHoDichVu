package com.example.quanlyphongtro_dajava.controller;

import com.example.quanlyphongtro_dajava.entity.Invoice;
import com.example.quanlyphongtro_dajava.entity.Room;
import com.example.quanlyphongtro_dajava.entity.User;
import com.example.quanlyphongtro_dajava.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/khach")
public class TenantPortalController {

    @Autowired private UserRepository userRepository;
    @Autowired private ContractRepository contractRepository;
    @Autowired private InvoiceRepository invoiceRepository;

    @GetMapping("/tong-quan")
    public String tongQuanKhachThue(Principal principal, Model model) {
        // 1. Kiểm tra xem có ai đăng nhập chưa?
        if (principal == null) {
            return "redirect:/login";
        }

        // 2. Lấy thông tin người đang đăng nhập (Tenant)
        User tenant = userRepository.findByUsername(principal.getName());
        model.addAttribute("khachHang", tenant);

        // 3. CHỈ lấy Hợp đồng và Hóa đơn của ĐÚNG người này! (Bảo mật dữ liệu)
        model.addAttribute("danhSachHopDong", contractRepository.findByTenant(tenant));
        model.addAttribute("danhSachHoaDon", invoiceRepository.findByContractTenant(tenant));

        return "khach/tong-quan";
    }
    // 1. Hiển thị trang Chi tiết thanh toán (Mô phỏng cổng thanh toán)
    @GetMapping("/thanh-toan/{id}")
    public String trangThanhToan(@PathVariable Long id, Principal principal, Model model) {
        User tenant = userRepository.findByUsername(principal.getName());
        Invoice invoice = invoiceRepository.findById(id).orElse(null);

        // BẢO MẬT KÉP: Kiểm tra hóa đơn có tồn tại không + Có đúng là của người này không?
        if (invoice == null || !invoice.getContract().getTenant().getId().equals(tenant.getId())) {
            return "redirect:/khach/tong-quan"; // Bắt quả tang truy cập trái phép, đuổi về trang chủ
        }

        // Nếu đã thanh toán rồi thì không cho vào trang này nữa
        if ("PAID".equals(invoice.getStatus())) {
            return "redirect:/khach/tong-quan";
        }

        model.addAttribute("hoaDon", invoice);
        model.addAttribute("khachHang", tenant);
        return "khach/thanh-toan";
    }

    // 2. Xử lý khi khách bấm nút "Xác nhận đã thanh toán"
    @PostMapping("/xu-ly-thanh-toan/{id}")
    public String xuLyThanhToan(@PathVariable Long id, Principal principal) {
        User tenant = userRepository.findByUsername(principal.getName());
        Invoice invoice = invoiceRepository.findById(id).orElse(null);

        // Kiểm tra bảo mật một lần nữa trước khi ghi vào Database
        if (invoice != null && invoice.getContract().getTenant().getId().equals(tenant.getId())) {
            // Cập nhật trạng thái thành ĐÃ THANH TOÁN
            invoice.setStatus("PAID");
            invoiceRepository.save(invoice);
        }

        // Trả về trang tổng quan kèm cờ (flag) success để hiện thông báo
        return "redirect:/khach/tong-quan?payment_success=true";
    }
    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping("/tim-phong")
    public String trangTimPhong(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Double minArea,
            @RequestParam(required = false) Double maxArea,
            Model model) {

        // Gọi hàm tìm kiếm động từ DB
        List<Room> danhSachPhong = roomRepository.searchRooms(keyword, categoryId, minPrice, maxPrice, minArea, maxArea);

        model.addAttribute("danhSachPhong", danhSachPhong);
        model.addAttribute("danhSachLoaiPhong", categoryRepository.findAll()); // Để đổ vào nút Lọc

        // Lưu lại các tham số để giữ trạng thái giao diện (Ví dụ: đang chọn nút 1-2 triệu)
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("minArea", minArea);
        model.addAttribute("maxArea", maxArea);

        return "khach/tim-phong";
    }
}