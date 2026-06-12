package com.example.quanlyphongtro_dajava.controller;

import com.example.quanlyphongtro_dajava.entity.Appointment;
import com.example.quanlyphongtro_dajava.entity.Room;
import com.example.quanlyphongtro_dajava.repository.AppointmentRepository;
import com.example.quanlyphongtro_dajava.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import java.time.LocalDateTime;

@Controller
public class AppointmentController {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private RoomRepository roomRepository;

    // Hàm nhận dữ liệu từ Form gửi lên
    @PostMapping("/dat-lich")
    public String datLichXemPhong(
            @RequestParam("roomId") Long roomId,
            @RequestParam("guestName") String guestName,
            @RequestParam("guestPhone") String guestPhone,
            @RequestParam("appointmentDate") LocalDateTime appointmentDate,
            @RequestParam(value = "notes", required = false) String notes) {

        // Tìm phòng theo ID
        Room room = roomRepository.findById(roomId).orElse(null);

        if (room != null) {
            // Khởi tạo và lưu lịch hẹn
            Appointment appointment = new Appointment();
            appointment.setRoom(room);
            appointment.setGuestName(guestName);
            appointment.setGuestPhone(guestPhone);
            appointment.setAppointmentDate(appointmentDate);
            appointment.setNotes(notes);
            appointment.setStatus("PENDING"); // Chờ duyệt

            appointmentRepository.save(appointment);

            // Đặt thành công -> Quay lại trang chi tiết phòng kèm tham số success
            return "redirect:/phong/" + roomId + "?success=true";
        }

        // Nếu lỗi, quay về trang chủ
        return "redirect:/";
    }

    // --- BẮT ĐẦU CODE THÊM CHO PHÍA ADMIN ---

    // 1. Trang hiển thị danh sách lịch hẹn dành cho Admin
    @GetMapping("/admin/lich-hen")
    public String danhSachLichHenAdmin(Model model) {
        // Lấy tất cả lịch hẹn từ DB sắp xếp mới nhất lên đầu
        List<Appointment> danhSachLichHen = appointmentRepository.findAllByOrderByCreatedAtDesc();

        // Đóng gói gửi sang giao diện admin
        model.addAttribute("danhSachLichHen", danhSachLichHen);

        return "admin-lich-hen"; // Trả về file admin-lich-hen.html
    }

    // 2. Hàm xử lý khi Admin bấm nút "Xác nhận" hoặc "Hủy"
    @PostMapping("/admin/lich-hen/{id}/cap-nhat")
    public String capNhatTrangThaiLichHen(
            @PathVariable("id") Long id,
            @RequestParam("status") String status) {

        // Tìm lịch hẹn theo ID
        Appointment appointment = appointmentRepository.findById(id).orElse(null);

        if (appointment != null) {
            // Cập nhật trạng thái mới (CONFIRMED hoặc CANCELLED)
            appointment.setStatus(status);
            appointmentRepository.save(appointment);
        }

        // Cập nhật xong quay lại trang danh sách lịch hẹn
        return "redirect:/admin/lich-hen";
    }
}