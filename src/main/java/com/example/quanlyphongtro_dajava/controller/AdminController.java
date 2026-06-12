package com.example.quanlyphongtro_dajava.controller;

import com.example.quanlyphongtro_dajava.entity.Room;
import com.example.quanlyphongtro_dajava.repository.AmenityRepository;
import com.example.quanlyphongtro_dajava.repository.CategoryRepository;
import com.example.quanlyphongtro_dajava.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/admin") // Đặt tiền tố chung cho khu vực quản trị
public class AdminController {

    @Autowired
    private RoomRepository roomRepository;

    @GetMapping("/phong")
    public String quanLyDanhSachPhong(Model model) {
        // Lấy TẤT CẢ các phòng trong database (dùng findAll thay vì findByStatus)
        List<Room> tatCaPhong = roomRepository.findAll();

        model.addAttribute("danhSachPhong", tatCaPhong);

        // Trả về file HTML nằm trong thư mục admin
        return "admin/quan-ly-phong";
    }
    // 1. Hiển thị Form thêm phòng
    @GetMapping("/phong/them")
    public String hienThiFormThem(Model model) {
        model.addAttribute("room", new Room());

        // Lấy danh sách thực tế từ database truyền sang Form
        model.addAttribute("danhSachLoaiPhong", categoryRepository.findAll());
        model.addAttribute("danhSachTienIch", amenityRepository.findAll());

        return "admin/them-phong";
    }

    // 2. Xử lý khi người dùng bấm nút "Lưu" trên Form
    @PostMapping("/phong/them")
    public String luuPhongMoi(Room room) {
        // Mặc định phòng mới tạo ra sẽ ở trạng thái Trống
        room.setStatus("AVAILABLE");

        // Lưu thẳng vào cơ sở dữ liệu MySQL
        roomRepository.save(room);

        // Lưu xong thì tự động quay về trang danh sách
        return "redirect:/admin/phong";
    }
    // Lắng nghe yêu cầu XÓA phòng
    @PostMapping("/phong/xoa/{id}")
    public String xoaPhong(@PathVariable Long id) {

        // Nhờ Spring Boot chui vào database xóa dòng có ID tương ứng
        // (Nhờ thiết lập ON DELETE CASCADE lúc tạo bảng, nó sẽ tự động dọn dẹp sạch sẽ
        // cả bảng trung gian room_amenities mà không bị lỗi ràng buộc!)
        roomRepository.deleteById(id);

        // Xóa xong thì quay về trang danh sách
        return "redirect:/admin/phong";
    }

    // 3. Hiển thị Form SỬA phòng (Đọc dữ liệu cũ lên form)
    @GetMapping("/phong/sua/{id}")
    public String hienThiFormSua(@PathVariable Long id, Model model) {
        // Tìm phòng cần sửa theo ID
        Room room = roomRepository.findById(id).orElse(null);
        if (room == null) {
            return "redirect:/admin/phong"; // Nếu ID bậy bạ thì quay về danh sách
        }

        model.addAttribute("room", room); // Gửi đối tượng kèm dữ liệu cũ xuống form
        model.addAttribute("danhSachLoaiPhong", categoryRepository.findAll());
        model.addAttribute("danhSachTienIch", amenityRepository.findAll());

        return "admin/sua-phong";
    }

    // 4. Xử lý lưu kết quả sau khi Admin bấm nút "Cập nhật"
    @PostMapping("/phong/sua/{id}")
    public String luuPhongCapNhat(@PathVariable Long id, Room room) {
        // Bắt buộc phải gán ID của đường dẫn vào đối tượng để Hibernate chạy lệnh UPDATE
        room.setId(id);

        // Tự động cập nhật bảng rooms và bảng trung gian room_amenities
        roomRepository.save(room);

        return "redirect:/admin/phong";
    }
    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private AmenityRepository amenityRepository;


}