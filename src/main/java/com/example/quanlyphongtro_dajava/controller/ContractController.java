package com.example.quanlyphongtro_dajava.controller;

import com.example.quanlyphongtro_dajava.entity.Contract;
import com.example.quanlyphongtro_dajava.entity.Role;
import com.example.quanlyphongtro_dajava.entity.Room;
import com.example.quanlyphongtro_dajava.repository.ContractRepository;
import com.example.quanlyphongtro_dajava.repository.RoleRepository;
import com.example.quanlyphongtro_dajava.repository.RoomRepository;
import com.example.quanlyphongtro_dajava.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/admin/hop-dong")
public class ContractController {

    @Autowired
    private ContractRepository contractRepository;

    // 1. Hiển thị danh sách hợp đồng
    @GetMapping
    public String danhSachHopDong(Model model) {
        List<Contract> danhSach = contractRepository.findAll();
        model.addAttribute("danhSachHopDong", danhSach);
        return "admin/quan-ly-hop-dong";
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private RoleRepository roleRepository; // Nhớ Autowired cả RoleRepository

    // 2. Hiển thị Form tạo hợp đồng
    @GetMapping("/them")
    public String hienThiFormThemHopDong(Model model) {
        // Gửi một hợp đồng rỗng để form có chỗ lưu dữ liệu nhập vào
        model.addAttribute("contract", new Contract());

        // Chỉ lấy những User có role là ROLE_TENANT (Id = 2 trong database mẫu)
        // Nếu database của bạn ROLE_TENANT có id khác, hãy sửa số 2 thành số tương ứng
        Role tenantRole = roleRepository.findById(2).orElse(null);
        model.addAttribute("danhSachKhach", userRepository.findByRole(tenantRole));

        // CHỈ lấy danh sách những phòng đang ở trạng thái AVAILABLE (Trống)
        model.addAttribute("danhSachPhongTrong", roomRepository.findByStatus("AVAILABLE"));

        return "admin/them-hop-dong";
    }

    // 3. Xử lý khi Admin bấm nút Lưu
    @PostMapping("/them")
    public String luuHopDongMoi(Contract contract) {
        // Đảm bảo trạng thái mặc định là đang hiệu lực
        contract.setStatus("ACTIVE");

        // Lưu hợp đồng vào database
        contractRepository.save(contract);

        // TỰ ĐỘNG CHUYỂN TRẠNG THÁI PHÒNG THÀNH "ĐÃ THUÊ"
        Room room = roomRepository.findById(contract.getRoom().getId()).orElse(null);
        if (room != null) {
            room.setStatus("RENTED"); // Đổi trạng thái
            roomRepository.save(room); // Lưu lại thông tin phòng
        }

        return "redirect:/admin/hop-dong";
    }



    // 4. Chấm dứt hợp đồng (Thay vì xóa vĩnh viễn)
    @PostMapping("/xoa/{id}")
    public String chamDutHopDong(@PathVariable Long id) {
        Contract contract = contractRepository.findById(id).orElse(null);

        if (contract != null) {
            // Bước 1: Trả căn phòng về trạng thái TRỐNG (AVAILABLE) để đón khách mới
            Room room = contract.getRoom();
            if (room != null) {
                room.setStatus("AVAILABLE");
                roomRepository.save(room);
            }

            // Bước 2: KHÔNG XÓA HỢP ĐỒNG, mà chỉ đổi trạng thái thành ĐÃ CHẤM DỨT
            contract.setStatus("TERMINATED");
            contractRepository.save(contract); // Dùng save() thay vì delete()
        }

        return "redirect:/admin/hop-dong";
    }
}